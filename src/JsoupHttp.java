import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.IOException;

public final class JsoupHttp {
    private final String userAgent;
    private final int timeoutMs;

    public JsoupHttp(String userAgent, int timeoutMs) {
        this.userAgent = userAgent;
        this.timeoutMs = timeoutMs;
    }

    public Document get(String url) throws IOException {
        return Jsoup.connect(url)
                .userAgent(userAgent)
                .timeout(timeoutMs)
                .get();
    }
}

