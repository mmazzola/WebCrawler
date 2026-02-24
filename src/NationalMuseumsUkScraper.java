import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class NationalMuseumsUkScraper implements SiteScraper {
    private static final int MAX_AGE_MONTHS = 8;
    private static final int CONSECUTIVE_SEEN_THRESHOLD = 10;
    private static final int MAX_PAGES_FIRST_RUN = 50;
    private static final int MAX_PAGES_NORMAL = 10;
    private static final boolean VERBOSE_LOGS = Booleans.parseBoolean(Env.get("VERBOSE_LOGS", "false"));

    private final String baseUrl;

    public NationalMuseumsUkScraper(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    @Override
    public String siteId() {
        return "nationalmuseums";
    }

    @Override
    public String displayName() {
        return "National Museums UK";
    }

    @Override
    public List<JobPosting> crawl(CrawlContext context) throws Exception {
        List<JobPosting> jobs = new ArrayList<>();
        int consecutiveSeen = 0;
        int page = 0;
        java.util.Set<String> pageSignatures = new java.util.HashSet<>();

        while (true) {
            page++;
            if (context.firstRun() && page > MAX_PAGES_FIRST_RUN) {
                if (VERBOSE_LOGS) System.out.println("  Reached max pages (" + MAX_PAGES_FIRST_RUN + ") for first run, stopping");
                break;
            }
            if (!context.firstRun() && page > MAX_PAGES_NORMAL) {
                if (VERBOSE_LOGS) System.out.println("  Reached max pages (" + MAX_PAGES_NORMAL + "), stopping");
                break;
            }
            String url = baseUrl + (page > 1 ? "&page=" + page : "");

            Document doc = context.http().get(url);

            String signature = pageSignature(doc);
            if (!signature.isBlank() && !pageSignatures.add(signature)) {
                if (VERBOSE_LOGS) System.out.println("  Page " + page + ": repeated content, stopping");
                break;
            }

            Elements headingsInOrder = doc.select("h2, h3");
            Map<Element, Element> h2ToH3 = pairH2ToNextH3(headingsInOrder);

            Elements jobH2s = doc.select("h2:has(a[href*=job]), h2:has(a[href*=/jobs/])");
            if (jobH2s.isEmpty()) {
                jobH2s = doc.select("h2:has(a)");
            }
            if (jobH2s.isEmpty()) break;

            boolean tooOld = false;

            for (Element h2 : jobH2s) {
                Element link = h2.selectFirst("a");
                if (link == null) continue;

                String rawTitle = link.text().trim();
                if (rawTitle.isEmpty()) rawTitle = h2.text().trim();
                String title = JobFilters.cleanJobTitle(rawTitle);
                if (title.isEmpty()) continue;
                if (!JobFilters.isAllowedMuseumRoleTitle(title)) continue;

                String jobUrl = link.attr("abs:href");
                if (jobUrl.isEmpty()) {
                    jobUrl = "https://www.nationalmuseums.org.uk" + link.attr("href");
                }
                if (!jobUrl.contains("/job")) continue;

                String company = "";
                Element h3 = h2ToH3.get(h2);
                if (h3 != null) company = h3.text().trim();

                String description = "";
                if (h3 != null) {
                    Element next = h3.nextElementSibling();
                    if (next != null && next.tagName().equals("p")) {
                        description = next.text().trim();
                    }
                }

                Element parent = h2.parent();
                LocalDate postDate = findPostingDate(parent);
                if (context.firstRun() && postDate != null && postDate.isBefore(LocalDate.now().minusMonths(MAX_AGE_MONTHS))) {
                    tooOld = true;
                    break;
                }

                String location = "London";
                if (parent != null) {
                    Element locationEl = parent.selectFirst("dd:contains(London), dd:contains(Kew)");
                    if (locationEl != null) location = locationEl.text().trim();
                }

                boolean matches = JobFilters.matches(context.keywords(), context.excludeKeywords(), title, description);
                if (!matches) continue;

                String id = JobFilters.legacyIdForDedup(title, company);

                if (!context.firstRun()) {
                    if (context.seenJobIds().contains(id)) {
                        consecutiveSeen++;
                        if (consecutiveSeen >= CONSECUTIVE_SEEN_THRESHOLD) {
                            if (VERBOSE_LOGS) System.out.println("  Page " + page + ": reached " + CONSECUTIVE_SEEN_THRESHOLD + " consecutive seen jobs, stopping");
                            return jobs;
                        }
                    } else {
                        consecutiveSeen = 0;
                    }
                }

                if (!context.seenJobIds().contains(id)) {
                    jobs.add(new JobPosting(id, title, company, location, jobUrl, description, LocalDateTime.now()));
                }
            }

            if (VERBOSE_LOGS) System.out.println("  Page " + page + ": " + jobs.size() + " matching jobs so far");
            if (tooOld) {
                if (VERBOSE_LOGS) System.out.println("  Reached jobs older than " + MAX_AGE_MONTHS + " months, stopping");
                break;
            }
            // Don't rely on "next" link detection for first run; some pages omit it or it changes.
            if (!context.firstRun() && doc.select("a:contains(next), a.next, a:contains(››)").isEmpty()) break;

            Thread.sleep(1000);
        }

        return jobs;
    }

    private static String pageSignature(Document doc) {
        var links = doc.select("h2 a[href]").eachAttr("abs:href");
        if (links.isEmpty()) return "";
        int limit = Math.min(10, links.size());
        return String.join("|", links.subList(0, limit));
    }

    private static Map<Element, Element> pairH2ToNextH3(Elements headingsInOrder) {
        Map<Element, Element> h2ToH3 = new LinkedHashMap<>();
        Element lastH2 = null;
        for (Element heading : headingsInOrder) {
            if (heading.tagName().equals("h2")) {
                lastH2 = heading;
            } else if (heading.tagName().equals("h3") && lastH2 != null) {
                h2ToH3.put(lastH2, heading);
                lastH2 = null;
            }
        }
        return h2ToH3;
    }

    private static LocalDate findPostingDate(Element container) {
        if (container == null) return null;
        String text = container.text();

        Pattern datePattern = Pattern.compile("(\\d{1,2})[/-](\\d{1,2})[/-](\\d{4})");
        Matcher matcher = datePattern.matcher(text);
        if (matcher.find()) {
            try {
                int day = Integer.parseInt(matcher.group(1));
                int month = Integer.parseInt(matcher.group(2));
                int year = Integer.parseInt(matcher.group(3));
                return LocalDate.of(year, month, day);
            } catch (Exception ignored) {}
        }

        Pattern textDatePattern = Pattern.compile("\\w+,\\s+(\\d{1,2})\\s+(\\w+)\\s+(\\d{4})");
        Matcher textMatcher = textDatePattern.matcher(text);
        if (textMatcher.find()) {
            try {
                String dateStr = textMatcher.group(1) + " " + textMatcher.group(2) + " " + textMatcher.group(3);
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
                return LocalDate.parse(dateStr, formatter);
            } catch (DateTimeParseException ignored) {}
        }

        return null;
    }
}

