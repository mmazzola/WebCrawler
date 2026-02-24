import java.time.LocalDateTime;

public record JobPosting(
    String id,
    String title,
    String company,
    String location,
    String url,
    String description,
    LocalDateTime foundAt
) {
    public String toEmailHtml() {
        return """
            <div style="margin-bottom: 20px; padding: 15px; border: 1px solid #ddd; border-radius: 8px;">
                <h3 style="margin: 0 0 8px 0;"><a href="%s">%s</a></h3>
                <p style="margin: 4px 0; color: #666;"><strong>%s</strong> — %s</p>
                <p style="margin: 8px 0; font-size: 14px;">%s</p>
            </div>
            """.formatted(url, title, company, location, 
                description.length() > 200 ? description.substring(0, 200) + "..." : description);
    }
}

