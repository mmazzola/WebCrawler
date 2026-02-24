import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ArtsJobsUkScraper implements SiteScraper {
    private static final int MAX_AGE_MONTHS = 8;
    private static final int CONSECUTIVE_SEEN_THRESHOLD = 10;
    private static final int MAX_PAGES_FIRST_RUN = 50;
    private static final int MAX_PAGES_NORMAL = 10;
    private static final boolean VERBOSE_LOGS = Booleans.parseBoolean(Env.get("VERBOSE_LOGS", "false"));

    private final String baseUrl;

    public ArtsJobsUkScraper(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    @Override
    public String siteId() {
        return "artsjobs";
    }

    @Override
    public String displayName() {
        return "Arts Jobs UK";
    }

    @Override
    public List<JobPosting> crawl(CrawlContext context) throws Exception {
        List<JobPosting> jobs = new ArrayList<>();
        int consecutiveSeen = 0;
        int page = 0;
        Set<String> pageSignatures = new java.util.HashSet<>();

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
            String url = baseUrl + (page > 1 ? "&page=" + (page - 1) : "");

            Document doc = context.http().get(url);
            Elements headings = doc.select("h2:has(a), h3");
            if (headings.isEmpty()) break;

            String signature = pageSignature(doc);
            if (!signature.isBlank() && !pageSignatures.add(signature)) {
                if (VERBOSE_LOGS) System.out.println("  Page " + page + ": repeated content, stopping");
                break;
            }

            int matchesOnPage = 0;
            boolean tooOld = false;

            for (int i = 0; i < headings.size() - 1; i += 2) {
                Element titleEl = headings.get(i);
                Element companyEl = headings.get(i + 1);

                Element link = titleEl.selectFirst("a");
                if (link == null) continue;

                String jobUrl = link.attr("abs:href");
                if (jobUrl.isEmpty()) {
                    jobUrl = "https://www.artsjobs.org.uk" + link.attr("href");
                }

                String title = JobFilters.cleanJobTitle(titleEl.text());
                if (title.isEmpty()) continue;
                if (!JobFilters.isAllowedMuseumRoleTitle(title)) continue;

                String company = companyEl == null ? "" : companyEl.text();
                LocalDate postDate = findPostingDate(titleEl.parent());

                if (context.firstRun() && postDate != null && postDate.isBefore(LocalDate.now().minusMonths(MAX_AGE_MONTHS))) {
                    tooOld = true;
                    break;
                }

                boolean matches = JobFilters.matches(context.keywords(), context.excludeKeywords(), title, "");
                if (!matches) continue;

                String id = JobFilters.legacyIdForDedup(title, company);
                matchesOnPage++;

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
                    jobs.add(new JobPosting(id, title, company, "London", jobUrl, "", LocalDateTime.now()));
                }
            }

            if (VERBOSE_LOGS) System.out.println("  Page " + page + ": " + jobs.size() + " matching jobs so far");
            if (tooOld) {
                if (VERBOSE_LOGS) System.out.println("  Reached jobs older than " + MAX_AGE_MONTHS + " months, stopping");
                break;
            }
            if (!context.firstRun() && matchesOnPage == 0) break;
            // For first run, keep paging even if a page has 0 keyword matches (matches may appear on later pages).
            if (!context.firstRun() && doc.select("a[rel=next], .pager-next a, a:contains(Next), a:contains(››)").isEmpty()) break;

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

