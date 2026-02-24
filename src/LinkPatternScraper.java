import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class LinkPatternScraper implements SiteScraper {
    private final String siteId;
    private final String displayName;
    private final String url;
    private final boolean rendered;
    private final HeadlessBrowser.PageAction pageAction;
    private final List<String> hrefIncludes;
    private final List<String> hrefExcludes;

    public LinkPatternScraper(
            String siteId,
            String displayName,
            String url,
            boolean rendered,
            HeadlessBrowser.PageAction pageAction,
            List<String> hrefIncludes,
            List<String> hrefExcludes
    ) {
        this.siteId = siteId;
        this.displayName = displayName;
        this.url = url;
        this.rendered = rendered;
        this.pageAction = pageAction;
        this.hrefIncludes = hrefIncludes;
        this.hrefExcludes = hrefExcludes;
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
        Document doc;
        if (rendered) {
            if (context.browser() == null) throw new IllegalStateException("Headless browser not available");
            String html = context.browser().getContent(url, pageAction);
            doc = Jsoup.parse(html, url);
        } else {
            doc = context.http().get(url);
        }

        List<JobPosting> jobs = new ArrayList<>();
        Set<String> acceptedUrls = new HashSet<>();

        Elements links = doc.select("a[href]");
        for (Element link : links) {
            String baseUri = doc.baseUri().isBlank() ? url : doc.baseUri();
            String href = LinkUtils.extractNavigableUrl(link, baseUri);
            if (href.isEmpty()) continue;
            href = LinkUtils.normalizeJobUrl(href);
            if (href.isEmpty()) continue;
            if (acceptedUrls.contains(href)) continue;
            if (!matchesHref(href)) continue;

            if (href.startsWith("mailto:") || href.startsWith("tel:")) continue;
            if (href.startsWith("javascript:")) continue;
            if (href.contains("#")) continue;

            // Reed search/category pages look like ".../jobs/metadata-jobs-in-london" (no numeric id).
            // Actual job pages look like ".../jobs/<slug>/<id>".
            if (href.contains("://www.reed.co.uk/jobs/") && !href.matches(".*/\\d{6,}(\\?.*)?$")) {
                continue;
            }

            String lowerUrl = href.toLowerCase();
            if (lowerUrl.endsWith(".pdf") || lowerUrl.endsWith(".doc") || lowerUrl.endsWith(".docx") || lowerUrl.endsWith(".xls") || lowerUrl.endsWith(".xlsx") || lowerUrl.endsWith(".zip")) {
                continue;
            }

            String rawTitle = link.text().trim();
            if (rawTitle.isEmpty()) rawTitle = link.attr("aria-label").trim();
            if (rawTitle.isEmpty()) rawTitle = link.attr("title").trim();

            String title = JobFilters.cleanJobTitle(rawTitle);
            if (title.isEmpty() || title.length() < 5) continue;

            String lowerTitle = title.toLowerCase();
            if (lowerTitle.equals("apply") || lowerTitle.equals("apply now")
                    || lowerTitle.equals("find out more") || lowerTitle.equals("read more")
                    || lowerTitle.equals("view") || lowerTitle.equals("more info")
                    || lowerTitle.equals("search") || lowerTitle.equals("back")
                    || lowerTitle.equals("save") || lowerTitle.equals("save this job")) {
                continue;
            }

            if (!JobFilters.matches(context.keywords(), context.excludeKeywords(), title, "")) continue;

            String id = JobFilters.legacyIdForDedup(title, href);
            if (context.seenJobIds().contains(id)) continue;

            acceptedUrls.add(href);
            jobs.add(new JobPosting(id, title, displayName, "London", href, "", LocalDateTime.now()));
        }

        return jobs;
    }

    private boolean matchesHref(String href) {
        boolean includes = hrefIncludes == null || hrefIncludes.isEmpty() || hrefIncludes.stream().anyMatch(href::contains);
        if (!includes) return false;
        return hrefExcludes == null || hrefExcludes.isEmpty() || hrefExcludes.stream().noneMatch(href::contains);
    }
}

