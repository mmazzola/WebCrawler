import java.util.Locale;
import java.util.Set;

public final class JobFilters {
    private JobFilters() {}

    public static boolean isAllowedMuseumRoleTitle(String title) {
        String t = title == null ? "" : title.toLowerCase(Locale.ROOT);
        boolean isAssistant = t.contains("assistant");

        if (t.contains("conservator") && !isAssistant) return false;
        if (t.contains("curator") && !isAssistant) return false;

        return true;
    }

    public static String cleanJobTitle(String rawTitle) {
        String title = rawTitle == null ? "" : rawTitle;

        title = title.replaceAll("^[A-Z]{0,3}\\d{5,}\\s*[-–]\\s*", "");
        title = title.replaceAll("£[\\d,]+(?:\\.\\d{2})?(?:\\s*(?:per\\s+(?:annum|hour|day|week)|p/?a|k))?(?:\\s*pro\\s*rata)?", "");
        title = title.replaceAll("\\$[\\d,]+(?:\\.\\d{2})?(?:\\s*(?:per\\s+(?:annum|hour|day|week)|p/?a|k))?", "");
        title = title.replaceAll("(?i)\\s*(Fixed\\s*Term|Permanent|Temporary|Contract|Full[- ]?Time|Part[- ]?Time|FT|PT)\\s*[-–]?", " ");
        title = title.replaceAll("(?i)Apply\\s*by\\s*\\d{1,2}\\s+\\w+,?\\s*\\d{4}", "");
        title = title.replaceAll("(?i)Posted\\s*(?:on)?\\s*\\d{1,2}\\s+\\w+,?\\s*\\d{4}", "");
        title = title.replaceAll(",?\\s*(?:United\\s*Kingdom|UK|England|London|Scotland|Wales)\\s*$", "");
        title = title.replaceAll("\\s+(?:Millbank|Westminster|Kensington|Greenwich|Bloomsbury),?\\s*(?:United\\s*Kingdom|UK|London)?\\s*$", "");
        title = title.replaceAll("(?i)\\s*Location:\\s*\\w+.*$", "");
        title = title.replaceAll("\\s+", " ").trim();
        title = title.replaceAll("\\s*[-–—]\\s*$", "").trim();

        return title;
    }

    public static String legacyIdForDedup(String title, String company) {
        String normalized = (title + "_" + company)
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");
        return "job_" + Math.abs(normalized.hashCode());
    }

    public static boolean matches(Set<String> keywords, Set<String> excludeKeywords, String title, String description) {
        String t = title == null ? "" : title.toLowerCase(Locale.ROOT);
        String d = description == null ? "" : description.toLowerCase(Locale.ROOT);
        String search = (t + " " + d).trim();

        boolean keywordMatch = keywords.stream().anyMatch(kw -> search.contains(kw.toLowerCase(Locale.ROOT)));
        if (!keywordMatch) return false;

        for (String ex : excludeKeywords) {
            String exclusion = ex.toLowerCase(Locale.ROOT);
            if (!t.contains(exclusion)) continue;
            if (exclusion.equals("manager") && isManagerRoleAllowed(t)) continue;
            return false;
        }
        return true;
    }

    public static boolean isLondonOrRemote(String title, String location, String description) {
        String t = title == null ? "" : title.toLowerCase(Locale.ROOT);
        String l = location == null ? "" : location.toLowerCase(Locale.ROOT);
        String d = description == null ? "" : description.toLowerCase(Locale.ROOT);
        String all = (t + " " + l + " " + d).trim();

        if (containsAny(all,
                "remote",
                "work from home",
                "wfh",
                "home-based",
                "home based",
                "fully remote",
                "100% remote"
        )) {
            return true;
        }

        if (l.contains("london")) return true;

        // Keep common London area labels that can appear without "London".
        return containsAny(l,
                "bloomsbury",
                "westminster",
                "kensington",
                "greenwich",
                "kew",
                "hackney",
                "farringdon",
                "camden",
                "islington",
                "wandsworth",
                "hammersmith",
                "city of london",
                "canary wharf"
        );
    }

    public static boolean needsDescriptionEnrichment(String title, String description) {
        String d = description == null ? "" : description.trim();
        if (!d.isEmpty()) return false;
        String t = title == null ? "" : title.toLowerCase(Locale.ROOT);
        return containsAny(t,
                "collection",
                "collections",
                "loan",
                "loans"
        );
    }

    public static boolean shouldExcludeByRoleContext(String title, String company, String description, String url) {
        String t = title == null ? "" : title.toLowerCase(Locale.ROOT);
        String c = company == null ? "" : company.toLowerCase(Locale.ROOT);
        String d = description == null ? "" : description.toLowerCase(Locale.ROOT);
        String u = url == null ? "" : url.toLowerCase(Locale.ROOT);
        String text = (t + " " + c + " " + d + " " + u).trim();

        boolean financeSignals = containsAny(text,
                "debt",
                "arrears",
                "collections advisor",
                "collections agent",
                "debt collection",
                "loan collections",
                "credit control",
                "credit risk",
                "risk documentation",
                "credit documentation",
                "loan facilities",
                "accounts receivable",
                "collections strategy",
                "recoveries",
                "bank",
                "banking",
                "mortgage",
                "borrower",
                "financial services",
                "treasury",
                "dunning"
        );

        boolean museumSignals = containsAny(text,
                "museum",
                "gallery",
                "heritage",
                "archive",
                "archives",
                "archivist",
                "library",
                "librarian",
                "collections care",
                "collections management",
                "object",
                "objects",
                "curator",
                "curatorial",
                "registrar",
                "documentation",
                "catalogu",
                "cataloging",
                "cataloguing",
                "exhibition",
                "acquisition"
        );

        return financeSignals && !museumSignals;
    }

    private static boolean isManagerRoleAllowed(String titleLower) {
        if (titleLower.contains("assistant manager") || titleLower.contains("junior manager") || titleLower.contains("deputy manager")) {
            return true;
        }
        return containsAny(titleLower,
                "collection", "collections", "archive", "archives", "library",
                "documentation", "records", "registrar", "metadata", "digital asset");
    }

    private static boolean containsAny(String text, String... tokens) {
        for (String token : tokens) {
            if (text.contains(token)) return true;
        }
        return false;
    }
}

