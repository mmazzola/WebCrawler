import java.util.Set;

public record CrawlState(Set<String> seenJobIds, Set<String> crawledSiteIds) {}

