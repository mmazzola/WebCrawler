import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CompanyPrioritizer {
    private final List<String> priorityCompanies;

    public CompanyPrioritizer(List<String> priorityCompanies) {
        this.priorityCompanies = priorityCompanies;
    }

    public Map<String, List<JobPosting>> groupAndSortByCompany(List<JobPosting> jobs) {
        Map<String, List<JobPosting>> grouped = new LinkedHashMap<>();
        for (JobPosting job : jobs) {
            String company = job.company() == null || job.company().isBlank() ? "Unknown" : normalizeCompanyName(job.company());
            grouped.computeIfAbsent(company, k -> new ArrayList<>()).add(job);
        }

        List<Map.Entry<String, List<JobPosting>>> entries = new ArrayList<>(grouped.entrySet());
        entries.sort((a, b) -> {
            int priorityA = getCompanyPriority(a.getKey());
            int priorityB = getCompanyPriority(b.getKey());
            if (priorityA != priorityB) return Integer.compare(priorityA, priorityB);
            return a.getKey().compareToIgnoreCase(b.getKey());
        });

        Map<String, List<JobPosting>> sorted = new LinkedHashMap<>();
        for (var entry : entries) {
            sorted.put(entry.getKey(), entry.getValue());
        }
        return sorted;
    }

    public boolean isPriorityCompany(String company) {
        return getCompanyPriority(company) < Integer.MAX_VALUE;
    }

    private int getCompanyPriority(String company) {
        String lowerCompany = (company == null ? "" : company).toLowerCase(Locale.ROOT);
        for (int i = 0; i < priorityCompanies.size(); i++) {
            if (lowerCompany.contains(priorityCompanies.get(i).toLowerCase(Locale.ROOT))) {
                return i;
            }
        }
        return Integer.MAX_VALUE;
    }

    private static String normalizeCompanyName(String company) {
        String lower = company.toLowerCase(Locale.ROOT);

        if (lower.contains("v&a") || lower.contains("victoria & albert") || lower.contains("victoria and albert")) {
            return "Victoria & Albert Museum";
        }
        if (lower.contains("tate britain") || lower.contains("tate modern") || lower.equals("tate")) {
            return "Tate";
        }
        if (lower.contains("museum of london") || lower.contains("london museum")) {
            return "Museum of London";
        }
        if (lower.contains("soane") || lower.contains("sir john soane")) {
            return "Sir John Soane's Museum";
        }
        if (lower.contains("national archives")) {
            return "The National Archives";
        }
        if (lower.contains("british library")) {
            return "British Library";
        }
        if (lower.contains("royal museums greenwich") || lower.contains("rmg")) {
            return "Royal Museums Greenwich";
        }
        if (lower.contains("kew") || lower.contains("royal botanic garden")) {
            return "Royal Botanic Gardens Kew";
        }

        return company;
    }
}

