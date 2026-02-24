import java.util.List;

public interface SiteScraper {
    String siteId();
    String displayName();

    List<JobPosting> crawl(CrawlContext context) throws Exception;
}

