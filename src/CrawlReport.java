import java.util.List;

public record CrawlReport(
        List<JobPosting> newJobs,
        List<String> okSites,
        List<String> emptySites,
        List<String> failedSites
) {}

