import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class LinkedInSearchScraper implements SiteScraper {
    private static final int PAGE_SIZE = 25;
    private static final int MAX_PAGES_FIRST_RUN = Env.getInt("LINKEDIN_MAX_PAGES_FIRST_RUN", 6);
    private static final int MAX_PAGES_NORMAL = Env.getInt("LINKEDIN_MAX_PAGES_NORMAL", 3);
    private static final int CONSECUTIVE_SEEN_THRESHOLD = Env.getInt("LINKEDIN_CONSECUTIVE_SEEN_THRESHOLD", 12);

    private final String siteId;
    private final String displayName;
    private final String keywordsQuery;
    private final String location;

    public LinkedInSearchScraper(String siteId, String displayName, String keywordsQuery, String location) {
        this.siteId = siteId;
        this.displayName = displayName;
        this.keywordsQuery = keywordsQuery;
        this.location = location;
    }

    @Override
    public String siteId() {
        return siteId;
    }

    @Override
    public String displayName() {
        return displayName;
    }

    @Override
    public List<JobPosting> crawl(CrawlContext context) throws Exception {
        List<JobPosting> jobs = new ArrayList<>();
        Set<String> acceptedUrls = new HashSet<>();
        int maxPages = context.firstRun() ? MAX_PAGES_FIRST_RUN : MAX_PAGES_NORMAL;
        int consecutiveSeen = 0;

        for (int page = 0; page < maxPages; page++) {
            int start = page * PAGE_SIZE;
            String endpoint = endpointUrl(start);
            Document doc = context.http().get(endpoint);

            Elements cards = doc.select("li");
            if (cards.isEmpty()) break;

            int matchesOnPage = 0;
            for (Element card : cards) {
                Element jobLink = card.selectFirst("a.base-card__full-link[href], a[href*='/jobs/view/']");
                if (jobLink == null) continue;

                String href = LinkUtils.extractNavigableUrl(jobLink, "https://www.linkedin.com");
                if (href.isEmpty()) continue;
                href = LinkUtils.normalizeJobUrl(href);
                if (href.isEmpty()) continue;
                if (!href.contains("/jobs/view/")) continue;
                if (!acceptedUrls.add(href)) continue;

                String rawTitle = textOrEmpty(card.selectFirst("h3.base-search-card__title"));
                if (rawTitle.isEmpty()) rawTitle = textOrEmpty(jobLink);
                String title = JobFilters.cleanJobTitle(rawTitle);
                if (title.isEmpty() || title.length() < 5) continue;

                String company = textOrEmpty(card.selectFirst("h4.base-search-card__subtitle a"));
                if (company.isEmpty()) company = textOrEmpty(card.selectFirst("h4.base-search-card__subtitle"));
                if (company.isEmpty()) company = displayName;

                String roleLocation = textOrEmpty(card.selectFirst("span.job-search-card__location"));
                if (roleLocation.isEmpty()) roleLocation = location;

                if (!JobFilters.matches(context.keywords(), context.excludeKeywords(), title, "")) continue;

                matchesOnPage++;
                String id = JobFilters.legacyIdForDedup(title, href);
                if (!context.firstRun()) {
                    if (context.seenJobIds().contains(id)) {
                        consecutiveSeen++;
                        if (consecutiveSeen >= CONSECUTIVE_SEEN_THRESHOLD) {
                            return jobs;
                        }
                    } else {
                        consecutiveSeen = 0;
                    }
                }

                if (context.seenJobIds().contains(id)) continue;
                jobs.add(new JobPosting(id, title, company, roleLocation, href, "", LocalDateTime.now()));
            }

            if (matchesOnPage == 0) break;
            Thread.sleep(500);
        }

        return jobs;
    }

    private String endpointUrl(int start) {
        return "https://www.linkedin.com/jobs-guest/jobs/api/seeMoreJobPostings/search"
                + "?keywords=" + encode(keywordsQuery)
                + "&location=" + encode(location)
                + "&start=" + start;
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String textOrEmpty(Element element) {
        return element == null ? "" : element.text().trim();
    }
}
