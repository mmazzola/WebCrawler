public interface CrawlStateStore {
    CrawlState load();
    void save(CrawlState state);
    void reset();
}

