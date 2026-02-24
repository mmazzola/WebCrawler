import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.*;

public class Main {
    
    private static final Path SEEN_JOBS_FILE = resolveStateFile("seen_jobs.json");
    private static final Path CRAWLED_SITES_FILE = resolveStateFile("crawled_sites.json");
    private static final String USER_AGENT = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36";
    private static final int DEFAULT_CHECK_INTERVAL_HOURS = 24;
    private static final boolean VERBOSE_LOGS = Booleans.parseBoolean(Env.get("VERBOSE_LOGS", "false"));
    private static final boolean LOG_JOB_DETAILS = Booleans.parseBoolean(Env.get("LOG_JOB_DETAILS", "false"));
    
    public static void main(String[] args) {
        // Handle command line arguments
        if (args.length > 0) {
            switch (args[0]) {
                case "--reset" -> {
                    reset();
                    return;
                }
                case "--once" -> {
                    printBanner();
                    try {
                        runCrawl();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    return;
                }
                case "--no-email" -> {
                    System.out.println("📣 Email disabled for this run (--no-email)");
                    printBanner();
                    try {
                        runCrawl(true);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    return;
                }
                case "--help" -> {
                    printHelp();
                    return;
                }
            }
        }
        
        printBanner();
        
        int checkIntervalHours = Env.getInt("CHECK_INTERVAL_HOURS", DEFAULT_CHECK_INTERVAL_HOURS);
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        
        Runnable crawlTask = () -> {
            try {
                runCrawl(false);
            } catch (Exception e) {
                System.err.println("Crawl failed: " + e.getMessage());
                e.printStackTrace();
            }
        };
        
        scheduler.scheduleAtFixedRate(crawlTask, 0, checkIntervalHours, TimeUnit.HOURS);
        
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nShutting down crawler...");
            scheduler.shutdown();
        }));
    }
    
    private static void runCrawl() throws Exception {
        runCrawl(false);
    }

    private static void runCrawl(boolean emailDisabledOverride) throws Exception {
        System.out.println("⏳ Running crawl at " + java.time.LocalDateTime.now());
        
        CrawlStateStore stateStore = new JsonCrawlStateStore(SEEN_JOBS_FILE, CRAWLED_SITES_FILE);
        CrawlState state = stateStore.load();
        System.out.println("Previously seen: " + state.seenJobIds().size() + " jobs");

        JsoupHttp http = new JsoupHttp(USER_AGENT, 15000);

        HeadlessBrowser browser = null;
        String disableHeadless = Env.get("DISABLE_HEADLESS", "false");
        boolean headlessEnabled = !disableHeadless.equalsIgnoreCase("true");
        if (headlessEnabled) {
            try {
                browser = new HeadlessBrowser();
            } catch (Exception e) {
                System.out.println("  ⚠️  Headless browser not available: " + e.getMessage());
            }
        }
        
        boolean emailDisabled = emailDisabledOverride
                || Booleans.parseBoolean(Env.get("DISABLE_EMAIL", "false"));

        try {
            CrawlEngine museumEngine = new CrawlEngine(
                    Sites.defaultScrapers(),
                    stateStore,
                    http,
                    Sites.KEYWORDS,
                    Sites.EXCLUDE_KEYWORDS,
                    browser
            );

            CrawlReport museumReport = museumEngine.runOnce(state);

            // Report summary
            System.out.println("\n--- Site Scraping Summary ---");
            System.out.println("✅ Working sites (" + museumReport.okSites().size() + "): " + summarizeList(museumReport.okSites(), 8));
            System.out.println("⚪ No matching jobs (" + museumReport.emptySites().size() + "): " + summarizeList(museumReport.emptySites(), 8));
            System.out.println("❌ Failed sites (" + museumReport.failedSites().size() + "): " + summarizeList(museumReport.failedSites(), 5));

            System.out.println("\nTotal unique new museum jobs: " + museumReport.newJobs().size());

            CompanyPrioritizer prioritizer = new CompanyPrioritizer(Sites.PRIORITY_COMPANIES);
            var museumGroupedJobs = prioritizer.groupAndSortByCompany(museumReport.newJobs());

            if (LOG_JOB_DETAILS && !museumReport.newJobs().isEmpty()) {
                System.out.println("\n--- New Jobs (by Company) ---");
                for (var entry : museumGroupedJobs.entrySet()) {
                    String company = entry.getKey();
                    var jobs = entry.getValue();
                    boolean isPriority = prioritizer.isPriorityCompany(company);

                    System.out.println("\n" + (isPriority ? "⭐ " : "") + company + " (" + jobs.size() + " job" + (jobs.size() > 1 ? "s" : "") + ")");
                    System.out.println("─".repeat(40));
                    for (JobPosting job : jobs) {
                        System.out.println("  • " + job.title());
                        System.out.println("    " + job.location());
                        System.out.println("    " + job.url());
                    }
                }
                System.out.println();
            }

            CrawlEngine altEngine = new CrawlEngine(
                    Sites.alternativeSectorScrapers(),
                    stateStore,
                    http,
                    Sites.ALT_SECTOR_KEYWORDS,
                    Sites.ALT_SECTOR_EXCLUDE_KEYWORDS,
                    browser
            );

            CrawlReport altReport = altEngine.runOnce(state);
            var altGroupedJobs = prioritizer.groupAndSortByCompany(altReport.newJobs());

            System.out.println("\n--- Roles in different sectors ---");
            System.out.println("Sources checked: " + (altReport.okSites().size() + altReport.emptySites().size() + altReport.failedSites().size()));
            System.out.println("✅ Working sources (" + altReport.okSites().size() + "): " + summarizeList(altReport.okSites(), 8));
            System.out.println("⚪ No matching roles (" + altReport.emptySites().size() + "): " + summarizeList(altReport.emptySites(), 8));
            System.out.println("❌ Failed sources (" + altReport.failedSites().size() + "): " + summarizeList(altReport.failedSites(), 5));
            System.out.println("Total unique new roles (other sectors): " + altReport.newJobs().size());

            if (LOG_JOB_DETAILS && !altReport.newJobs().isEmpty()) {
                System.out.println("\n--- New Roles (other sectors) ---");
                for (var entry : altGroupedJobs.entrySet()) {
                    String company = entry.getKey();
                    var jobs = entry.getValue();
                    System.out.println("\n" + company + " (" + jobs.size() + " role" + (jobs.size() > 1 ? "s" : "") + ")");
                    System.out.println("─".repeat(40));
                    for (JobPosting job : jobs) {
                        System.out.println("  • " + job.title());
                        System.out.println("    " + job.location());
                        System.out.println("    " + job.url());
                    }
                }
                System.out.println();
            }

            String apiKey = Env.get("RESEND_API_KEY", "re_xxx");
            String fromEmail = Env.get("FROM_EMAIL", "onboarding@resend.dev");
            String toEmail = Env.get("TO_EMAIL", "alessandra.becattini@gmail.com");

            if (emailDisabled) {
                System.out.println("📣 Email disabled (DISABLE_EMAIL=true)");
            } else {
                System.out.println("📧 Email config: apiKeyPresent=" + !apiKey.equals("re_xxx")
                        + ", to=" + toEmail + ", from=" + fromEmail);
            }

            if (emailDisabled) {
                // no-op
            } else if (!apiKey.equals("re_xxx") && !toEmail.isBlank() && (!museumGroupedJobs.isEmpty() || !altGroupedJobs.isEmpty())) {
                try {
                    EmailSender emailSender = new EmailSender(apiKey, fromEmail, prioritizer);
                    emailSender.sendJobDigest(toEmail, museumGroupedJobs, altGroupedJobs);
                } catch (Exception e) {
                    System.err.println("❌ Email send exception: " + e.getMessage());
                    if (VERBOSE_LOGS) {
                        e.printStackTrace();
                    }
                }
            } else if (!apiKey.equals("re_xxx") && !toEmail.isBlank()) {
                System.out.println("No new jobs to send.");
            } else {
                System.out.println("⚠️  Email not configured - set RESEND_API_KEY and TO_EMAIL env vars");
            }

            System.out.println("✅ Crawl complete\n");
        } finally {
            if (browser != null) {
                browser.close();
            }
        }
    }

    private static void printBanner() {
        System.out.println("🔍 Museum Jobs Crawler starting...");
        System.out.println("Sources: Arts Jobs UK, National Museums UK (London), museum career pages");
        if (VERBOSE_LOGS) {
            System.out.println("Keywords: " + String.join(", ", Sites.KEYWORDS));
        } else {
            System.out.println("Keywords configured: " + Sites.KEYWORDS.size());
        }
        System.out.println("Checking every " + Env.getInt("CHECK_INTERVAL_HOURS", DEFAULT_CHECK_INTERVAL_HOURS) + " hours");
        System.out.println();
    }

    private static void printHelp() {
        System.out.println("Museum Jobs Crawler");
        System.out.println();
        System.out.println("Usage: java Main [option]");
        System.out.println();
        System.out.println("Options:");
        System.out.println("  (none)    Run crawler continuously, checking every " + Env.getInt("CHECK_INTERVAL_HOURS", DEFAULT_CHECK_INTERVAL_HOURS) + " hours");
        System.out.println("  --once    Run crawler once and exit");
        System.out.println("  --reset   Clear all saved state (seen jobs & crawled sites)");
        System.out.println("  --no-email  Run once with email disabled");
        System.out.println("  --help    Show this help message");
        System.out.println();
        System.out.println("State files:");
        System.out.println("  " + SEEN_JOBS_FILE + "      - Tracks jobs already seen");
        System.out.println("  " + CRAWLED_SITES_FILE + " - Tracks which sites have had a full initial crawl");
        System.out.println();
        System.out.println("Env vars:");
        System.out.println("  CHECK_INTERVAL_HOURS (default " + DEFAULT_CHECK_INTERVAL_HOURS + ")");
        System.out.println("  RESEND_API_KEY, FROM_EMAIL, TO_EMAIL (email alerts)");
        System.out.println("  DISABLE_EMAIL=true (print logs only, never email)");
        System.out.println("  DISABLE_HEADLESS=true (skip Playwright/Chromium sites)");
        System.out.println("  VERBOSE_LOGS=true (enable detailed page-level logs)");
        System.out.println("  LOG_JOB_DETAILS=true (print every found job to logs)");
    }

    private static void reset() {
        System.out.println("🗑️  Resetting crawler state...");
        CrawlStateStore store = new JsonCrawlStateStore(SEEN_JOBS_FILE, CRAWLED_SITES_FILE);
        store.reset();
        System.out.println("✅ Reset complete. Next run will do a full crawl of all sites.");
    }

    private static Path resolveStateFile(String fileName) {
        String stateDir = Env.get("STATE_DIR", ".");
        Path dir = Path.of(stateDir);
        try {
            Files.createDirectories(dir);
        } catch (Exception e) {
            System.err.println("⚠️  Failed to create state directory '" + stateDir + "': " + e.getMessage());
            dir = Path.of(".");
        }
        return dir.resolve(fileName);
    }

    private static String summarizeList(java.util.List<String> items, int maxItems) {
        if (items == null || items.isEmpty()) return "-";
        if (items.size() <= maxItems) return String.join(", ", items);
        return String.join(", ", items.subList(0, maxItems)) + " ... +" + (items.size() - maxItems) + " more";
    }

}
