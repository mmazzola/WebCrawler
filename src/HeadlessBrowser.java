import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.LoadState;

public final class HeadlessBrowser implements AutoCloseable {
    @FunctionalInterface
    public interface PageAction {
        void apply(Page page) throws Exception;
    }

    private final Playwright playwright;
    private final Browser browser;

    public HeadlessBrowser() {
        this.playwright = Playwright.create();

        Browser launched = null;
        String chromiumPath = System.getenv("CHROMIUM_PATH");

        if (chromiumPath != null && !chromiumPath.isBlank()) {
            try {
                launched = playwright.chromium().launch(
                        new BrowserType.LaunchOptions()
                                .setHeadless(true)
                                .setExecutablePath(java.nio.file.Paths.get(chromiumPath))
                );
            } catch (Exception ignored) {}
        }

        if (launched == null) {
            try {
                // Prefer bundled Chromium (works well in Playwright Docker images and CI).
                launched = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
            } catch (Exception ignored) {}
        }

        if (launched == null) {
            try {
                // Fallback to system Chrome channel when available.
                launched = playwright.chromium().launch(
                        new BrowserType.LaunchOptions().setHeadless(true).setChannel("chrome")
                );
            } catch (Exception ignored) {}
        }

        if (launched == null) {
            try {
                launched = playwright.firefox().launch(new BrowserType.LaunchOptions().setHeadless(true));
            } catch (Exception ignored) {}
        }

        if (launched == null) {
            try {
                launched = playwright.webkit().launch(new BrowserType.LaunchOptions().setHeadless(true));
            } catch (Exception ignored) {}
        }

        if (launched == null) {
            throw new IllegalStateException("No Playwright browser could be launched");
        }

        this.browser = launched;
    }

    public String getContent(String url, PageAction action) throws Exception {
        try (BrowserContext context = browser.newContext()) {
            Page page = context.newPage();
            page.navigate(url);
            page.waitForLoadState(LoadState.NETWORKIDLE);
            if (action != null) {
                action.apply(page);
                page.waitForLoadState(LoadState.NETWORKIDLE);
            }
            return page.content();
        }
    }

    @Override
    public void close() {
        browser.close();
        playwright.close();
    }
}

