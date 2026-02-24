import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class Sites {
    private Sites() {}

    public static final String ARTS_JOBS_URL =
            "https://www.artsjobs.org.uk/jobs/search?title=&aj_hp_id=&regions_in_england%5B%5D=3&part_time=All&aj_hp_id=";
    public static final String NATIONAL_MUSEUMS_URL =
            "https://www.nationalmuseums.org.uk/jobs/?region=1&organisation=&category=&salary=";

    private static final List<String> EXPANDED_ROLE_SEARCH_SLUGS = List.of(
            "museum",
            "museum-collections",
            "cataloguer",
            "cataloguing",
            "archivist",
            "librarian",
            "assistant-curator",
            "assistant-registrar",
            "exhibition-assistant",
            "collections-assistant",
            "collections-officer",
            "documentation-officer",
            "collection-management"
    );

    public static final Set<String> KEYWORDS = Set.of(
            "cataloguer",
            "cataloguing",
            "cataloging",
            "catalogu",
            "documentation",
            "documentation officer",
            "officer",
            "assistant",
            "assistant curator",
            "assistant registrar",
            "assistant registrat",
            "exhibition",
            "exhibition assistant",
            "loans",
            "registrar",
            "registrat",
            "collection",
            "collections assistant",
            "collections officer",
            "collection management",
            "library",
            "librarian",
            "archive",
            "archivist",
            "archiv"
    );

    public static final Set<String> EXCLUDE_KEYWORDS = Set.of(
            "kitchen", "finance", "executive", "make-up", "hair",
            "marketing", "manager", "director",
            // Exclude too-senior / wrong-skillset roles
            "lead",
            // Programming language / dev-heavy roles
            "python", "c++", "c#", "java", "javascript", "typescript",
            "react", "angular", "vue", "node", "nodejs",
            "ruby", "php", "kotlin", "swift", "rust", "scala", "golang"
    );

    // Roles in different sectors (corporate archives/DAM/content ops/information governance/etc)
    public static final Set<String> ALT_SECTOR_KEYWORDS = Set.of(
            "museum",
            "museum collections",
            "records officer",
            "records management",
            "records manager",
            "records administrator",
            "records management officer",
            "information governance",
            "information governance officer",
            "information governance lead",
            "data governance",
            "data governance analyst",
            "information manager",
            "information management",
            "archive assistant",
            "archives assistant",
            "archivist",
            "archiv",
            "digital archivist",
            "cataloguer",
            "cataloguing",
            "cataloging",
            "catalogu",
            "librarian",
            "library assistant",
            "digital assets assistant",
            "digital asset coordinator",
            "digital asset manager",
            "digital asset management",
            "dam specialist",
            "dam coordinator",
            "content asset manager",
            "media librarian",
            "metadata specialist",
            "metadata",
            "content operations",
            "content operations executive",
            "editorial operations",
            "editorial assistant",
            "documentation officer",
            "assistant curator",
            "assistant registrar",
            "assistant registrat",
            "exhibition assistant",
            "collections assistant",
            "collections officer",
            "collection management",
            "production assistant",
            "assistant producer",
            "production coordinator",
            "localisation producer",
            "digital asset assistant",
            "special collections archivist",
            "research assistant",
            "annotator",
            "image/video annotator",
            "homes assistant",
            "knowledge base manager",
            "content coordinator",
            "data administrator",
            "data manager",
            "compliance coordinator",
            "gdpr assistant",
            "data protection",
            "data protection officer",
            "data quality officer",
            "operations coordinator",
            "facilities coordinator",
            "workplace experience",
            "workplace experience executive",
            "visitor experience manager"
    );

    // Important: do NOT reuse museum exclusions here (e.g. "manager") because they would block target roles like "Content Asset Manager".
    public static final Set<String> ALT_SECTOR_EXCLUDE_KEYWORDS = Set.of(
            "kitchen", "make-up", "hair",
            // Avoid too-senior roles
            "lead",
            // Avoid dev-heavy roles
            "python", "c++", "c#", "java", "javascript", "typescript",
            "react", "angular", "vue", "node", "nodejs",
            "ruby", "php", "kotlin", "swift", "rust", "scala", "golang"
    );

    public static final List<String> PRIORITY_COMPANIES = List.of(
            "V&A", "Victoria & Albert", "Victoria and Albert",
            "British Museum",
            "National Gallery",
            "National Portrait Gallery",
            "British Library",
            "Tate Modern", "Tate Britain", "Tate",
            "Natural History Museum",
            "Science Museum",
            "Wallace Collection",
            "Wellcome Collection", "Wellcome",
            "Dulwich Picture Gallery",
            "Museum of London", "London Museum",
            "Museum of the Home",
            "Transport Museum", "London Transport",
            "Soane Museum", "Sir John Soane",
            "Horniman Museum", "Horniman",
            "Historic Royal Palaces",
            "National Trust",
            "Royal Museums Greenwich", "Royal Museums of Greenwich",
            "Royal Botanic Gardens Kew", "Royal Botanic Gardens, Kew", "Kew Gardens",
            "Royal Collection Trust",
            "The National Archives", "National Archives"
    );

    private static final Set<String> RENDERED_REQUIRED = Set.of(
            "British Museum",
            "National Gallery",
            "British Library",
            "Tate",
            "Natural History Museum",
            "Science Museum Group",
            "Wellcome Collection",
            "Museum of London",
            "Museum of the Home",
            "Historic Royal Palaces",
            "National Trust",
            "Royal Botanic Gardens Kew",
            "The National Archives"
    );

    public static final Map<String, String> MUSEUM_CAREER_PAGES;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("V&A Museum", "https://www.vam.ac.uk/vacancies");
        m.put("British Museum", "https://bmrecruit.ciphr-irecruit.com/templates/CIPHR/job_list.aspx");
        m.put("National Gallery", "https://ce0838li.webitrent.com/ce0838li_webrecruitment/wrd/run/ETREC179GF.open?WVID=7102672HeH");
        m.put("National Portrait Gallery", "https://www.npg.org.uk/about/jobs/current-vacancies/?_gl=1*1dt4dgi*_up*MQ..*_ga*NTM0MTkzNDcwLjE3Njg1MDExMzY.*_ga_3D53N72CHJ*czE3Njg1MDExMzUkbzEkZzEkdDE3Njg1MDExMzYkajU5JGwwJGgw");
        m.put("British Library", "https://ce0752li.webitrent.com/ce0752li_webrecruitment/wrd/run/ETREC179GF.open?WVID=5071482BMD");
        m.put("Tate", "https://jobsearch.tate.org.uk/jobs/search");
        m.put("Natural History Museum", "https://jobs.nhm.ac.uk/Home/Job");
        m.put("Science Museum Group", "https://ce0111li.webitrent.com/ce0111li_webrecruitment/wrd/run/ETREC179GF.open?WVID=8453269WXp");
        m.put("Wallace Collection", "https://www.wallacecollection.org/about-us/join-team/");
        m.put("Wellcome Collection", "https://wellcome.wd3.myworkdayjobs.com/Wellcome");
        m.put("Dulwich Picture Gallery", "https://www.dulwichpicturegallery.org.uk/about-us/careers-opportunities/");
        m.put("Museum of London", "https://jobs.londonmuseum.org.uk/jobs/vacancy/find/results/?_gl=1*3smen4*_gcl_au*NzY0MjYwNzcuMTc2ODUwMTIyOQ..");
        m.put("Museum of the Home", "https://hr.moorepay.co.uk/hr/recruitment/roles/32a34856f9031365764b7c3c2731183e%20");
        m.put("London Transport Museum", "https://www.ltmuseum.co.uk/about-us/jobs");
        m.put("Sir John Soane's Museum", "https://www.soane.org/about/work-with-us");
        m.put("Horniman Museum", "https://www.horniman.ac.uk/about/jobs/");
        m.put("Historic Royal Palaces", "https://hrp.tal.net/vx/candidate/jobboard/vacancy/4/adv");
        m.put("National Trust", "https://careers.nationaltrust.org.uk/");
        m.put("Royal Museums Greenwich", "https://www.rmg.co.uk/about-us/jobs/vacancies?_gl=1*jqf6nr*_up*MQ..*_ga*MTY0ODY5Nzg2OC4xNzY4NTAxMzc5*_ga_4MH5VEZTEK*czE3Njg1MDEzNzgkbzEkZzAkdDE3Njg1MDEzNzgkajYwJGwwJGgw*_ga_7JJ3J5DBF6*czE3Njg1MDEzNzgkbzEkZzAkdDE3Njg1MDEzNzgkajYwJGwwJGgw");
        m.put("Royal Botanic Gardens Kew", "https://careers.kew.org/vacancies.html#filter=p_web_site_id%3D4671%26p_published_to%3DWWW%26p_language%3DDEFAULT%26p_direct%3DY%26p_format%3DMOBILE%26p_include_exclude_from_list%3DN%26p_search%3D");
        m.put("Royal Collection Trust", "https://www.rct.uk/about/working-for-us/vacancies");
        m.put("The National Archives", "https://www.civilservicejobs.service.gov.uk/csr/index.cgi?SID=cGFnZWNsYXNzPVNlYXJjaCZvd25lcnR5cGU9ZmFpciZwYWdlYWN0aW9uPXNlYXJjaGNvbnRleHQmb3duZXI9NTA3MDAwMCZjb250ZXh0aWQ9MTY4ODUzNzE2JnJlcXNpZz0xNzY4NTAxNDY2LTY5MWJlMzkxOWQ5ODdlZTJlNmY4OWNhNmEzNDQwYTdkZTE1ZmRlZWY=");
        MUSEUM_CAREER_PAGES = Collections.unmodifiableMap(m);
    }

    public static List<SiteScraper> defaultScrapers() {
        List<SiteScraper> scrapers = new java.util.ArrayList<>();
        scrapers.add(new ArtsJobsUkScraper(ARTS_JOBS_URL));
        scrapers.add(new NationalMuseumsUkScraper(NATIONAL_MUSEUMS_URL));

        for (var entry : MUSEUM_CAREER_PAGES.entrySet()) {
            String name = entry.getKey();
            String url = entry.getValue();
            boolean rendered = RENDERED_REQUIRED.contains(name);
            scrapers.add(new MuseumCareerPageScraper(siteIdFromName(name), name, url, rendered, BrowserActions.forSite(url)));
        }

        return scrapers;
    }

    public static List<SiteScraper> alternativeSectorScrapers() {
        List<SiteScraper> scrapers = new java.util.ArrayList<>();

        // Archives & records sector
        scrapers.add(new LinkPatternScraper(
                "alt_ara_arc_recruitment",
                "Archives & Records Association (ARC Recruitment)",
                "https://www.archives.org.uk/ara-recruitment-job-board",
                false,
                null,
                List.of("arc-recruitment-job-board"),
                List.of("ara-recruitment-job-board")
        ));

        // General job boards (keyword filtering is done client-side by our crawler)
        scrapers.add(new LinkPatternScraper(
                "alt_nhs_jobs_ig_london",
                "NHS Jobs (Information Governance, London)",
                "https://www.jobs.nhs.uk/candidate/search/results?keyword=information+governance&location=London",
                false,
                null,
                List.of("/candidate/jobadvert/"),
                List.of("/candidate/search/", "/candidate/search/")
        ));
        scrapers.add(new LinkPatternScraper(
                "alt_nhs_jobs_museum_cataloguing_london",
                "NHS Jobs (Museum/Cataloguing terms, London)",
                "https://www.jobs.nhs.uk/candidate/search/results?keyword=archivist+librarian+cataloguer+documentation+officer+collections+assistant+collections+officer+assistant+curator+assistant+registrar+museum&location=London",
                false,
                null,
                List.of("/candidate/jobadvert/"),
                List.of("/candidate/search/", "/candidate/search/")
        ));

        scrapers.add(new LinkPatternScraper(
                "alt_charityjob_ig_london",
                "CharityJob (Information Governance, London)",
                "https://www.charityjob.co.uk/information-governance-officer-jobs-in-london",
                false,
                null,
                List.of("charityjob.co.uk/jobs/"),
                List.of("/organisation/", "/info/")
        ));

        scrapers.add(new LinkPatternScraper(
                "alt_charityjob_data_gov_london",
                "CharityJob (Data Governance)",
                "https://www.charityjob.co.uk/data-governance-officer-jobs",
                false,
                null,
                List.of("charityjob.co.uk/jobs/"),
                List.of("/organisation/", "/info/")
        ));

        scrapers.add(new LinkPatternScraper(
                "alt_charityjob_data_protection_greater_london",
                "CharityJob (Data Protection, Greater London)",
                "https://www.charityjob.co.uk/data-protection-officer-jobs-in-greater-london",
                false,
                null,
                List.of("charityjob.co.uk/jobs/"),
                List.of("/organisation/", "/info/")
        ));

        scrapers.add(new LinkPatternScraper(
                "alt_charityjob_records_manager_greater_london",
                "CharityJob (Records Manager, Greater London)",
                "https://www.charityjob.co.uk/records-manager-jobs-in-greater-london",
                false,
                null,
                List.of("charityjob.co.uk/jobs/"),
                List.of("/organisation/", "/info/")
        ));

        scrapers.add(new LinkPatternScraper(
                "alt_jobs_ac_uk_london",
                "jobs.ac.uk (London - IG/Records/DAM)",
                "https://www.jobs.ac.uk/search/?location=London&keywords=information%20governance%20records%20metadata%20digital%20asset%20content%20operations%20museum%20cataloguer%20cataloguing%20archivist%20librarian%20documentation%20officer%20assistant%20curator%20assistant%20registrar%20exhibition%20assistant%20collections%20assistant%20collections%20officer%20collection%20management",
                false,
                null,
                List.of("/job/"),
                List.of("/search/")
        ));

        scrapers.add(new LinkPatternScraper(
                "alt_totaljobs_ig_london",
                "Totaljobs (Information Governance, London)",
                "https://www.totaljobs.com/jobs/information-governance/in-london",
                false,
                null,
                List.of("/job/"),
                List.of("/jobs/")
        ));

        scrapers.add(new LinkPatternScraper(
                "alt_totaljobs_metadata_london",
                "Totaljobs (Metadata, London)",
                "https://www.totaljobs.com/jobs/metadata/in-london",
                false,
                null,
                List.of("/job/"),
                List.of("/jobs/")
        ));

        scrapers.add(new LinkPatternScraper(
                "alt_totaljobs_records_manager_london",
                "Totaljobs (Records Manager, London)",
                "https://www.totaljobs.com/jobs/records-manager/in-london",
                false,
                null,
                List.of("/job/"),
                List.of("/jobs/")
        ));

        scrapers.add(new LinkPatternScraper(
                "alt_totaljobs_dam_london",
                "Totaljobs (Digital Asset Management, London)",
                "https://www.totaljobs.com/jobs/digital-asset-management/in-london",
                false,
                null,
                List.of("/job/"),
                List.of("/jobs/")
        ));

        // Third sector specialist board (often has governance/data roles)
        scrapers.add(new LinkPatternScraper(
                "alt_thirdsector_london_greater",
                "Third Sector Jobs (London Greater)",
                "https://jp.thirdsector.co.uk/jobs/london-(greater)",
                false,
                null,
                List.of("/jobdetail/"),
                List.of("/jobs/")
        ));

        scrapers.add(new LinkPatternScraper(
                "alt_thirdsector_data_management",
                "Third Sector Jobs (Data Management)",
                "https://jp.thirdsector.co.uk/jobs/data-management",
                false,
                null,
                List.of("/jobdetail/"),
                List.of("/jobs/")
        ));

        // Reed is largely JS-rendered; enable only when headless browser is available.
        scrapers.add(new LinkPatternScraper(
                "alt_reed_ig_london",
                "Reed (Information Governance, London)",
                "https://www.reed.co.uk/jobs/information-governance-jobs-in-london",
                true,
                null,
                List.of("/jobs/"),
                List.of(
                        "/authentication/",
                        "/courses/",
                        "/average-salary",
                        "/popularjobs",
                        "/developers/",
                        "click.reed.co.uk"
                )
        ));

        scrapers.add(new LinkPatternScraper(
                "alt_reed_metadata_london",
                "Reed (Metadata, London)",
                "https://www.reed.co.uk/jobs/metadata-jobs-in-london",
                true,
                null,
                List.of("/jobs/"),
                List.of(
                        "/authentication/",
                        "/courses/",
                        "/average-salary",
                        "/popularjobs",
                        "/developers/",
                        "click.reed.co.uk"
                )
        ));

        scrapers.add(new LinkPatternScraper(
                "alt_reed_records_management_london",
                "Reed (Records Management, London)",
                "https://www.reed.co.uk/jobs/records-management-officer-jobs-in-london",
                true,
                null,
                List.of("/jobs/"),
                List.of(
                        "/authentication/",
                        "/courses/",
                        "/average-salary",
                        "/popularjobs",
                        "/developers/",
                        "click.reed.co.uk"
                )
        ));

        scrapers.add(new LinkPatternScraper(
                "alt_reed_digital_asset_london",
                "Reed (Digital Asset, London)",
                "https://www.reed.co.uk/jobs/digital-asset-jobs-in-london",
                true,
                null,
                List.of("/jobs/"),
                List.of(
                        "/authentication/",
                        "/courses/",
                        "/average-salary",
                        "/popularjobs",
                        "/developers/",
                        "click.reed.co.uk"
                )
        ));

        // Apply role expansion across all boards, not only LinkedIn.
        addCharityJobExpandedRoleSearches(scrapers, EXPANDED_ROLE_SEARCH_SLUGS);
        addTotaljobsExpandedRoleSearches(scrapers, EXPANDED_ROLE_SEARCH_SLUGS);
        addReedExpandedRoleSearches(scrapers, EXPANDED_ROLE_SEARCH_SLUGS);

        // LinkedIn guest endpoint with pagination (deeper than the first page).
        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_archive_assistant_uk",
                "LinkedIn (Archive Assistant, UK)",
                "archive assistant",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_production_assistant_uk",
                "LinkedIn (Production Assistant, UK)",
                "production assistant",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_localisation_producer_uk",
                "LinkedIn (Localisation Producer, UK)",
                "localisation producer",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_digital_asset_assistant_uk",
                "LinkedIn (Digital Asset Assistant, UK)",
                "digital asset assistant",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_special_collections_archivist_uk",
                "LinkedIn (Special Collections Archivist, UK)",
                "special collections archivist",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_homes_assistant_uk",
                "LinkedIn (Homes Assistant, UK)",
                "homes assistant",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_image_video_annotator_uk",
                "LinkedIn (Image/Video Annotator, UK)",
                "image video annotator",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_research_assistant_uk",
                "LinkedIn (Research Assistant, UK)",
                "research assistant",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_editorial_assistant_uk",
                "LinkedIn (Editorial Assistant, UK)",
                "editorial assistant",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_archivist_uk",
                "LinkedIn (Archivist, UK)",
                "archivist",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_digital_asset_management_uk",
                "LinkedIn (Digital Asset Management, UK)",
                "digital asset management",
                "United Kingdom"
        ));

        // Museum-focused generic and role-targeted LinkedIn searches.
        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_museum_uk",
                "LinkedIn (Museum, UK)",
                "museum",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_museum_collections_uk",
                "LinkedIn (Museum Collections, UK)",
                "museum collections",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_cataloguer_uk",
                "LinkedIn (Cataloguer, UK)",
                "cataloguer",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_cataloguing_uk",
                "LinkedIn (Cataloguing, UK)",
                "cataloguing",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_documentation_officer_uk",
                "LinkedIn (Documentation Officer, UK)",
                "documentation officer",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_librarian_uk",
                "LinkedIn (Librarian, UK)",
                "librarian",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_assistant_curator_uk",
                "LinkedIn (Assistant Curator, UK)",
                "assistant curator",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_exhibition_assistant_uk",
                "LinkedIn (Exhibition Assistant, UK)",
                "exhibition assistant",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_assistant_registrar_uk",
                "LinkedIn (Assistant Registrar, UK)",
                "assistant registrar",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_collections_assistant_uk",
                "LinkedIn (Collections Assistant, UK)",
                "collections assistant",
                "United Kingdom"
        ));

        scrapers.add(new LinkedInSearchScraper(
                "alt_linkedin_collections_officer_uk",
                "LinkedIn (Collections Officer, UK)",
                "collections officer",
                "United Kingdom"
        ));

        return scrapers;
    }

    private static String siteIdFromName(String name) {
        String id = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
        id = id.replaceAll("^_+", "").replaceAll("_+$", "");
        return "museum_" + id;
    }

    private static void addCharityJobExpandedRoleSearches(List<SiteScraper> scrapers, List<String> roleSlugs) {
        for (String slug : roleSlugs) {
            String id = "alt_charityjob_" + slug.replace("-", "_") + "_london";
            String label = titleFromSlug(slug);
            String url = "https://www.charityjob.co.uk/" + slug + "-jobs-in-london";
            scrapers.add(new LinkPatternScraper(
                    id,
                    "CharityJob (" + label + ", London)",
                    url,
                    false,
                    null,
                    List.of("charityjob.co.uk/jobs/"),
                    List.of("/organisation/", "/info/")
            ));
        }
    }

    private static void addTotaljobsExpandedRoleSearches(List<SiteScraper> scrapers, List<String> roleSlugs) {
        for (String slug : roleSlugs) {
            String id = "alt_totaljobs_" + slug.replace("-", "_") + "_london";
            String label = titleFromSlug(slug);
            String url = "https://www.totaljobs.com/jobs/" + slug + "/in-london";
            scrapers.add(new LinkPatternScraper(
                    id,
                    "Totaljobs (" + label + ", London)",
                    url,
                    false,
                    null,
                    List.of("/job/"),
                    List.of("/jobs/")
            ));
        }
    }

    private static void addReedExpandedRoleSearches(List<SiteScraper> scrapers, List<String> roleSlugs) {
        for (String slug : roleSlugs) {
            String id = "alt_reed_" + slug.replace("-", "_") + "_london";
            String label = titleFromSlug(slug);
            String url = "https://www.reed.co.uk/jobs/" + slug + "-jobs-in-london";
            scrapers.add(new LinkPatternScraper(
                    id,
                    "Reed (" + label + ", London)",
                    url,
                    true,
                    null,
                    List.of("/jobs/"),
                    List.of(
                            "/authentication/",
                            "/courses/",
                            "/average-salary",
                            "/popularjobs",
                            "/developers/",
                            "click.reed.co.uk"
                    )
            ));
        }
    }

    private static String titleFromSlug(String slug) {
        String[] parts = slug.split("-");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isBlank()) continue;
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(part.substring(0, 1).toUpperCase(Locale.ROOT));
            if (part.length() > 1) sb.append(part.substring(1));
        }
        return sb.toString();
    }
}

