package de.baen.directrix.core.cache;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class CacheSaverTest {

    @TempDir 
    private Path temporaryDirectory;

    @Test
    public void savesAndReloadsStringListMap() {
        Map<String, List<String>> expected = Map.of(
                "A", List.of("C:\\workspace\\A"),
                "B", List.of("C:\\workspace\\A\\B", "D:\\backup\\B"));
        Path cacheFile = temporaryDirectory.resolve("cache.json");

        CacheSaver<Map<String, List<String>>> saver = new CacheSaver<>();
        saver.save(cacheFile, expected);

        CacheLoader<Map<String, List<String>>> loader = new CacheLoader<>();
        assertEquals(expected, loader.load(cacheFile));
    }

    @Test
    public void savesAndReloadsIntegerMap() {
        Map<String, Integer> expected = Map.of("visitedDirectories", 12, "cacheVersion", 2);
        Path cacheFile = temporaryDirectory.resolve("numeric-cache.json");

        CacheSaver<Map<String, Integer>> saver = new CacheSaver<>();
        saver.save(cacheFile, expected);

        CacheLoader<Map<String, Integer>> loader = new CacheLoader<>();
        assertEquals(expected, loader.load(cacheFile));
    }
}
