import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

public class EmailSender {
    
    private static final String RESEND_API_URL = "https://api.resend.com/emails";
    
    private final String apiKey;
    private final String fromEmail;
    private final CompanyPrioritizer prioritizer;
    
    public EmailSender(String apiKey, String fromEmail, CompanyPrioritizer prioritizer) {
        this.apiKey = apiKey;
        this.fromEmail = fromEmail;
        this.prioritizer = prioritizer;
    }
    
    public void sendJobDigest(String toEmail, Map<String, List<JobPosting>> groupedJobs) throws Exception {
        sendJobDigest(toEmail, groupedJobs, Map.of());
    }

    public void sendJobDigest(
            String toEmail,
            Map<String, List<JobPosting>> museumJobs,
            Map<String, List<JobPosting>> otherSectorJobs
    ) throws Exception {
        if (museumJobs.isEmpty() && otherSectorJobs.isEmpty()) {
            System.out.println("No new jobs to send.");
            return;
        }

        int museumCount = museumJobs.values().stream().mapToInt(List::size).sum();
        int otherCount = otherSectorJobs.values().stream().mapToInt(List::size).sum();
        int totalJobs = museumCount + otherCount;

        String subject = "🔔 " + totalJobs + " New Roles Found!";
        String htmlBody = buildEmailHtml(museumJobs, otherSectorJobs, museumCount, otherCount);
        
        String jsonBody = """
            {
                "from": "%s",
                "to": ["%s"],
                "subject": "%s",
                "html": %s
            }
            """.formatted(fromEmail, toEmail, subject, escapeJson(htmlBody));
        
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(RESEND_API_URL))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            System.out.println("✅ Email sent successfully to " + toEmail);
        } else {
            System.err.println("❌ Failed to send email: " + response.statusCode());
            String body = response.body() == null ? "" : response.body().replaceAll("\\s+", " ").trim();
            if (body.length() > 500) body = body.substring(0, 500) + "...";
            if (!body.isEmpty()) System.err.println("Email API response: " + body);
        }
    }
    
    private String buildEmailHtml(
            Map<String, List<JobPosting>> museumJobs,
            Map<String, List<JobPosting>> otherSectorJobs,
            int museumCount,
            int otherCount
    ) {
        StringBuilder html = new StringBuilder();
        int totalJobs = museumCount + otherCount;
        int orgCount = museumJobs.size() + otherSectorJobs.size();
        html.append("""
            <html>
            <head>
            <style>
                body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; max-width: 650px; margin: 0 auto; padding: 20px; background: #f5f5f5; }
                .container { background: white; padding: 30px; border-radius: 12px; }
                h1 { color: #1e3a5f; margin-bottom: 5px; }
                h2 { color: #1e3a5f; margin-top: 26px; margin-bottom: 10px; font-size: 18px; }
                .subtitle { color: #666; margin-bottom: 25px; }
                .company-section { margin-bottom: 25px; }
                .company-header { padding: 12px 15px; background: #f8f9fa; border-radius: 8px; margin-bottom: 10px; }
                .company-header.priority { background: linear-gradient(135deg, #fef3c7 0%%, #fde68a 100%%); }
                .company-name { font-weight: 600; color: #1e3a5f; font-size: 16px; }
                .star { margin-right: 8px; }
                .job-count { color: #888; font-size: 13px; margin-left: 10px; }
                .job-card { padding: 12px 15px; border-left: 3px solid #e5e7eb; margin-left: 10px; margin-bottom: 8px; }
                .job-card.priority { border-left-color: #f59e0b; }
                .job-title { font-weight: 500; color: #2563eb; text-decoration: none; }
                .job-location { color: #666; font-size: 13px; margin-top: 4px; }
                .footer { margin-top: 30px; padding-top: 20px; border-top: 1px solid #eee; color: #888; font-size: 12px; text-align: center; }
            </style>
            </head>
            <body>
            <div class="container">
            <h1>🔔 New roles found</h1>
            <p class="subtitle">Found %d new position%s across %d source%s</p>
            """.formatted(totalJobs, totalJobs == 1 ? "" : "s", orgCount, orgCount == 1 ? "" : "s"));

        if (!museumJobs.isEmpty()) {
            html.append("<h2>🏛️ Museum roles</h2>");
            appendCompanySections(html, museumJobs);
        }

        if (!otherSectorJobs.isEmpty()) {
            html.append("<h2>🏢 Roles in different sectors</h2>");
            appendCompanySections(html, otherSectorJobs);
        }
        
        html.append("""
            <div class="footer">
            Sent by Museum Jobs Crawler
            </div>
            </div>
            </body>
            </html>
            """);
        
        return html.toString();
    }

    private void appendCompanySections(StringBuilder html, Map<String, List<JobPosting>> groupedJobs) {
        for (var entry : groupedJobs.entrySet()) {
            String company = entry.getKey();
            List<JobPosting> jobs = entry.getValue();
            boolean isPriority = prioritizer.isPriorityCompany(company);

            html.append("<div class=\"company-section\">");
            html.append("<div class=\"company-header").append(isPriority ? " priority" : "").append("\">");
            if (isPriority) html.append("<span class=\"star\">⭐</span>");
            html.append("<span class=\"company-name\">").append(escapeHtml(company)).append("</span>");
            html.append("<span class=\"job-count\">").append(jobs.size()).append(" job").append(jobs.size() > 1 ? "s" : "").append("</span>");
            html.append("</div>");

            for (JobPosting job : jobs) {
                html.append("<div class=\"job-card").append(isPriority ? " priority" : "").append("\">");
                html.append("<a class=\"job-title\" href=\"").append(escapeHtml(job.url())).append("\">").append(escapeHtml(job.title())).append("</a>");
                html.append("<div class=\"job-location\">📍 ").append(escapeHtml(job.location())).append("</div>");
                html.append("</div>");
            }

            html.append("</div>");
        }
    }
    
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;");
    }
    
    private String escapeJson(String text) {
        return "\"" + text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t")
                + "\"";
    }
}
