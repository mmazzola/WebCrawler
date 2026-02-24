import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

public final class JobPageExtractors {
    private JobPageExtractors() {}

    public static Element findJobContainer(Document doc) {
        Elements headings = doc.select("h1, h2, h3, h4");
        for (Element heading : headings) {
            String text = heading.text().toLowerCase();
            if (text.contains("vacanc") || text.contains("job")
                    || text.contains("opportunit") || text.contains("career")
                    || text.contains("position") || text.contains("role")
                    || text.contains("search result")) {

                Element parent = heading.parent();
                if (parent != null && parent.select("a").size() > 0) return parent;

                if (parent != null && parent.parent() != null) {
                    Element grandparent = parent.parent();
                    if (grandparent.select("a").size() > 0) return grandparent;
                }

                Element sibling = heading.nextElementSibling();
                if (sibling != null && sibling.select("a").size() > 0) return sibling;
            }
        }

        String[] selectors = {
                ".vacancies", ".jobs", ".job-list", ".vacancy-list", ".job-results",
                ".search-results", ".results", ".listings", ".opportunities",
                "#vacancies", "#jobs", "#results", "[class*=vacancy]", "[class*=job-list]",
                "table", "main", "section", "article"
        };
        for (String selector : selectors) {
            Element container = doc.selectFirst(selector);
            if (container != null && container.select("a").size() > 0) return container;
        }

        return doc.body();
    }

    public static String extractPageContext(Document doc) {
        if (doc == null || doc.body() == null) return "";

        doc.select("script, style, noscript").remove();
        String text = doc.body().text().replaceAll("\\s+", " ").trim();
        if (text.length() > 4000) {
            return text.substring(0, 4000);
        }
        return text;
    }
}

