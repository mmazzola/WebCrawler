import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public final class JsonCrawlStateStore implements CrawlStateStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path seenJobsFile;
    private final Path crawledSitesFile;

    public JsonCrawlStateStore(Path seenJobsFile, Path crawledSitesFile) {
        this.seenJobsFile = seenJobsFile;
        this.crawledSitesFile = crawledSitesFile;
    }

    @Override
    public CrawlState load() {
        return new CrawlState(loadSet(seenJobsFile), loadSet(crawledSitesFile));
    }

    @Override
    public void save(CrawlState state) {
        writeSet(seenJobsFile, state.seenJobIds());
        writeSet(crawledSitesFile, state.crawledSiteIds());
    }

    @Override
    public void reset() {
        deleteIfExists(seenJobsFile);
        deleteIfExists(crawledSitesFile);
    }

    private static Set<String> loadSet(Path file) {
        if (!Files.exists(file)) return new HashSet<>();
        try {
            String json = Files.readString(file);
            Set<String> set = GSON.fromJson(json, new TypeToken<HashSet<String>>() {}.getType());
            return set == null ? new HashSet<>() : set;
        } catch (IOException e) {
            System.err.println("Could not load " + file + ": " + e.getMessage());
            return new HashSet<>();
        }
    }

    private static void writeSet(Path file, Set<String> set) {
        try {
            Files.writeString(file, GSON.toJson(set));
        } catch (IOException e) {
            System.err.println("Could not save " + file + ": " + e.getMessage());
        }
    }

    private static void deleteIfExists(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            System.err.println("Could not delete " + file + ": " + e.getMessage());
        }
    }
}

