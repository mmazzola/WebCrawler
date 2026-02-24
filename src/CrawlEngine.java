import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CrawlEngine {
    private static final int MAX_DESCRIPTION_ENRICHMENTS_PER_SITE = 20;

    private final List<SiteScraper> scrapers;
    private final CrawlStateStore stateStore;
    private final JsoupHttp http;
    private final Set<String> keywords;
    private final Set<String> excludeKeywords;
    private final HeadlessBrowser browser;

    public CrawlEngine(
            List<SiteScraper> scrapers,
            CrawlStateStore stateStore,
            JsoupHttp http,
            Set<String> keywords,
            Set<String> excludeKeywords,
            HeadlessBrowser browser
    ) {
        this.scrapers = scrapers;
        this.stateStore = stateStore;
        this.http = http;
        this.keywords = keywords;
        this.excludeKeywords = excludeKeywords;
        this.browser = browser;
    }

    public CrawlReport runOnce() {
        return runOnce(stateStore.load());
    }

    public CrawlReport runOnce(CrawlState state) {
        Map<String, JobPosting> allNewJobs = new LinkedHashMap<>();
        Set<String> allRunUrls = new java.util.HashSet<>();

        List<String> okSites = new ArrayList<>();
        List<String> emptySites = new ArrayList<>();
        List<String> failedSites = new ArrayList<>();

        for (SiteScraper scraper : scrapers) {
            boolean firstRun = !state.crawledSiteIds().contains(scraper.siteId());
            CrawlContext ctx = new CrawlContext(keywords, excludeKeywords, state.seenJobIds(), firstRun, http, browser);

            try {
                List<JobPosting> siteJobs = scraper.crawl(ctx);
                List<JobPosting> scopedJobs = new ArrayList<>();
                int enrichments = 0;
                for (JobPosting job : siteJobs) {
                    if (!JobFilters.isLondonOrRemote(job.title(), job.location(), job.description())) continue;

                    JobPosting contextualized = job;
                    if (JobFilters.needsDescriptionEnrichment(job.title(), job.description()) && enrichments < MAX_DESCRIPTION_ENRICHMENTS_PER_SITE) {
                        String contextText = fetchContextText(ctx, job.url());
                        if (!contextText.isBlank()) {
                            contextualized = new JobPosting(
                                    job.id(),
                                    job.title(),
                                    job.company(),
                                    job.location(),
                                    job.url(),
                                    contextText,
                                    job.foundAt()
                            );
                            enrichments++;
                        }
                    }

                    if (JobFilters.shouldExcludeByRoleContext(
                            contextualized.title(),
                            contextualized.company(),
                            contextualized.description(),
                            contextualized.url()
                    )) {
                        continue;
                    }

                    String normalizedUrl = LinkUtils.normalizeJobUrl(contextualized.url());
                    if (!normalizedUrl.isBlank() && !allRunUrls.add(normalizedUrl)) {
                        continue;
                    }

                    scopedJobs.add(contextualized);
                }

                if (scopedJobs.isEmpty()) {
                    emptySites.add(scraper.displayName());
                } else {
                    okSites.add(scraper.displayName());
                }

                for (JobPosting job : scopedJobs) {
                    allNewJobs.putIfAbsent(job.id(), job);
                }

                state.crawledSiteIds().add(scraper.siteId());
            } catch (Exception e) {
                failedSites.add(scraper.displayName() + " (" + e.getMessage() + ")");
            }
        }

        List<JobPosting> newJobs = new ArrayList<>(allNewJobs.values());
        for (JobPosting job : newJobs) {
            state.seenJobIds().add(job.id());
        }
        stateStore.save(state);

        return new CrawlReport(newJobs, okSites, emptySites, failedSites);
    }

    private static String fetchContextText(CrawlContext context, String url) {
        try {
            var doc = context.http().get(url);
            return JobPageExtractors.extractPageContext(doc);
        } catch (Exception ignored) {
            return "";
        }
    }
}

