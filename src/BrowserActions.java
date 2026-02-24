public final class BrowserActions {
    private BrowserActions() {}

    public static HeadlessBrowser.PageAction forSite(String url) {
        if (url.contains("careers.nationaltrust")) {
            return page -> {
                try {
                    var searchBtn = page.locator("button:has-text('Search')").first();
                    if (searchBtn.isVisible()) {
                        searchBtn.click();
                    }
                } catch (Exception ignored) {}
            };
        }
        return null;
    }
}

