import org.jsoup.nodes.Element;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LinkUtils {
    private LinkUtils() {}

    private static final List<String> URL_ATTRS = List.of(
            "data-href",
            "data-url",
            "data-link",
            "data-target",
            "data-src"
    );

    // Rough but practical: grab first quoted http(s) URL or a relative path starting with /
    private static final Pattern QUOTED_URL = Pattern.compile("['\"](https?://[^'\"]+|/[^'\"]+)['\"]");
    private static final Pattern LINKEDIN_JOB_ID = Pattern.compile("/jobs/view/(?:[^/?#]*-)?(\\d{6,})(?:/)?$");
    private static final List<String> TRACKING_QUERY_PREFIXES = List.of(
            "utm_"
    );
    private static final List<String> TRACKING_QUERY_KEYS = List.of(
            "source", "filter", "trackingid", "refid", "lipi", "lici", "ebp", "tsid", "trk", "gh_jid"
    );

    public static String extractNavigableUrl(Element link, String baseUri) {
        if (link == null) return "";

        String abs = link.attr("abs:href");
        if (isNavigable(abs)) return abs;

        String href = link.attr("href");
        if (isNavigable(href)) return resolve(baseUri, href);

        for (String attr : URL_ATTRS) {
            String v = link.attr(attr);
            if (isNavigable(v)) return resolve(baseUri, v);
        }

        String onclick = link.attr("onclick");
        String fromOnclick = extractUrlFromOnclick(onclick);
        if (isNavigable(fromOnclick)) return resolve(baseUri, fromOnclick);

        return "";
    }

    public static String normalizeJobUrl(String url) {
        if (!isNavigable(url)) return "";

        String value = url.trim();
        try {
            URI uri = URI.create(value);
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
            String path = uri.getPath() == null ? "" : uri.getPath();
            String scheme = uri.getScheme() == null ? "https" : uri.getScheme();

            if (host.endsWith("linkedin.com")) {
                Matcher m = LINKEDIN_JOB_ID.matcher(path);
                if (m.find()) {
                    return "https://www.linkedin.com/jobs/view/" + m.group(1) + "/";
                }
                return path.isBlank() ? value : "https://www.linkedin.com" + path;
            }

            boolean stripAllQueryForHost =
                    host.endsWith("reed.co.uk")
                            || host.endsWith("totaljobs.com")
                            || host.endsWith("caterer.com")
                            || host.endsWith("charityjob.co.uk")
                            || host.endsWith("jobs.nhs.uk")
                            || host.endsWith("nationalmuseums.org.uk");

            String normalizedPath = normalizePath(path);
            if (stripAllQueryForHost) {
                return scheme + "://" + host + normalizedPath;
            }

            String query = uri.getQuery();
            if (query == null || query.isBlank()) {
                return scheme + "://" + host + normalizedPath;
            }

            String cleanedQuery = cleanQuery(query);
            if (cleanedQuery.isEmpty()) {
                return scheme + "://" + host + normalizedPath;
            }
            return scheme + "://" + host + normalizedPath + "?" + cleanedQuery;
        } catch (Exception e) {
            return value;
        }
    }

    private static String normalizePath(String path) {
        if (path == null || path.isBlank()) return "/";
        String p = path.replaceAll("/{2,}", "/");
        if (p.length() > 1 && p.endsWith("/")) p = p.substring(0, p.length() - 1);
        return p;
    }

    private static String cleanQuery(String query) {
        String[] parts = query.split("&");
        List<String> kept = new ArrayList<>();
        for (String part : parts) {
            if (part == null || part.isBlank()) continue;
            String[] kv = part.split("=", 2);
            String rawKey = kv[0];
            if (rawKey == null || rawKey.isBlank()) continue;
            String key = rawKey.toLowerCase(Locale.ROOT);
            boolean isTracking = TRACKING_QUERY_KEYS.contains(key)
                    || TRACKING_QUERY_PREFIXES.stream().anyMatch(key::startsWith);
            if (isTracking) continue;

            kept.add(part);
        }
        return String.join("&", kept);
    }

    private static String extractUrlFromOnclick(String onclick) {
        if (onclick == null || onclick.isBlank()) return "";
        Matcher m = QUOTED_URL.matcher(onclick);
        if (m.find()) return m.group(1);
        return "";
    }

    private static boolean isNavigable(String url) {
        if (url == null) return false;
        String u = url.trim();
        if (u.isEmpty()) return false;
        if (u.startsWith("javascript:")) return false;
        if (u.equals("#")) return false;
        if (u.startsWith("mailto:")) return false;
        if (u.startsWith("tel:")) return false;
        return true;
    }

    private static String resolve(String baseUri, String relativeOrAbsolute) {
        try {
            return URI.create(baseUri).resolve(relativeOrAbsolute).toString();
        } catch (Exception e) {
            return relativeOrAbsolute;
        }
    }
}

