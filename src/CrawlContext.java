import java.util.Set;

public record CrawlContext(
        Set<String> keywords,
        Set<String> excludeKeywords,
        Set<String> seenJobIds,
        boolean firstRun,
        JsoupHttp http,
        HeadlessBrowser browser
) {}

