import org.jsoup.nodes.Element;

import java.net.URI;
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

            if (host.endsWith("linkedin.com")) {
                Matcher m = LINKEDIN_JOB_ID.matcher(path);
                if (m.find()) {
                    return "https://www.linkedin.com/jobs/view/" + m.group(1) + "/";
                }
                return path.isBlank() ? value : "https://www.linkedin.com" + path;
            }

            return value;
        } catch (Exception e) {
            return value;
        }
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

