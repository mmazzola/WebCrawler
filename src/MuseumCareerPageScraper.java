import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class MuseumCareerPageScraper implements SiteScraper {
    private final String siteId;
    private final String museumName;
    private final String url;
    private final boolean rendered;
    private final HeadlessBrowser.PageAction pageAction;

    public MuseumCareerPageScraper(String siteId, String museumName, String url, boolean rendered, HeadlessBrowser.PageAction pageAction) {
        this.siteId = siteId;
        this.museumName = museumName;
        this.url = url;
        this.rendered = rendered;
        this.pageAction = pageAction;
    }

    @Override
    public String siteId() {
        return siteId;
    }

    @Override
    public String displayName() {
        return museumName;
    }

    @Override
    public List<JobPosting> crawl(CrawlContext context) throws Exception {
        Document doc;
        if (rendered) {
            if (context.browser() == null) {
                throw new IllegalStateException("Headless browser not available");
            }
            String html = context.browser().getContent(url, pageAction);
            doc = Jsoup.parse(html, url);
        } else {
            doc = context.http().get(url);
        }

        Element container = JobPageExtractors.findJobContainer(doc);
        return extractJobsFromContainer(container, museumName, context, doc.baseUri().isBlank() ? url : doc.baseUri());
    }

    private static List<JobPosting> extractJobsFromContainer(Element container, String museumName, CrawlContext context, String baseUri) {
        List<JobPosting> jobs = new ArrayList<>();
        Set<String> seenUrls = new HashSet<>();

        Elements links = container.select("a[href]");
        for (Element link : links) {
            String extractedUrl = LinkUtils.normalizeJobUrl(LinkUtils.extractNavigableUrl(link, baseUri));

            if (!extractedUrl.isEmpty()) {
                if (extractedUrl.startsWith("mailto:") || extractedUrl.startsWith("tel:")) continue;
                if (extractedUrl.startsWith("javascript:")) continue;
                if (extractedUrl.contains("#")) continue;
            }

            String jobUrl = extractedUrl.isEmpty() ? baseUri : extractedUrl;
            jobUrl = LinkUtils.normalizeJobUrl(jobUrl);
            String lowerUrl = jobUrl.toLowerCase();
            if (lowerUrl.endsWith(".pdf") || lowerUrl.endsWith(".doc") || lowerUrl.endsWith(".docx") || lowerUrl.endsWith(".xls") || lowerUrl.endsWith(".xlsx") || lowerUrl.endsWith(".zip")) {
                continue;
            }
            if (jobUrl.contains("/visit") || jobUrl.contains("/contact") || jobUrl.contains("/shop")) continue;
            if (jobUrl.contains("/login") || jobUrl.contains("/register") || jobUrl.contains("/sign")) continue;
            if (jobUrl.contains("/about") && !jobUrl.contains("job") && !jobUrl.contains("vacanc")) continue;

            String rawTitle = link.text().trim();
            if (rawTitle.isEmpty()) rawTitle = link.attr("aria-label").trim();
            if (rawTitle.isEmpty()) rawTitle = link.attr("title").trim();

            String title = JobFilters.cleanJobTitle(rawTitle);
            if (title.isEmpty() || title.length() < 5) continue;
            if (!JobFilters.isAllowedMuseumRoleTitle(title)) continue;

            String dedupKey = extractedUrl.isEmpty() ? (baseUri + "::" + title) : jobUrl;
            if (!seenUrls.add(dedupKey)) continue;

            String lowerTitle = title.toLowerCase();
            if (lowerTitle.equals("apply") || lowerTitle.equals("apply now")
                    || lowerTitle.equals("find out more") || lowerTitle.equals("read more")
                    || lowerTitle.equals("view") || lowerTitle.equals("more info")
                    || lowerTitle.equals("search") || lowerTitle.equals("back")) {
                continue;
            }

            boolean matches = JobFilters.matches(context.keywords(), context.excludeKeywords(), title, "");
            if (!matches) continue;

            String id = JobFilters.legacyIdForDedup(title, museumName);
            if (context.seenJobIds().contains(id)) continue;

            jobs.add(new JobPosting(id, title, museumName, "London", jobUrl, "", LocalDateTime.now()));
        }

        return jobs;
    }
}

