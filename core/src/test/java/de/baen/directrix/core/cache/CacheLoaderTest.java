package de.baen.directrix.core.cache;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.net.URL;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class CacheLoaderTest {

    @Test
    public void loadsStringListMapFromFixture() throws Exception {
        URL fixture = getClass().getResource("/cache-loader-fixture.json");
        assertNotNull(fixture, "Cache fixture should be on the test classpath");

        CacheLoader<Map<String, List<String>>> loader = new CacheLoader<>();
        Map<String, List<String>> cache = loader.load(Path.of(fixture.toURI()));

        assertEquals(Map.of(
                "A", List.of("C:\\workspace\\A"),
                "B", List.of("C:\\workspace\\A\\B", "D:\\backup\\B")),
                cache);
    }

    @Test
    public void returnsNullWhenFileDoesNotExist(@TempDir Path temporaryDirectory) {
        CacheLoader<Map<String, List<String>>> loader = new CacheLoader<>();
        Path missingFile = temporaryDirectory.resolve("missing-cache.json");

        assertNull(loader.load(missingFile));
    }

    @Test
    public void loadsMapWithDifferentValueType() throws Exception {
        URL fixture = getClass().getResource("/numeric-cache-loader-fixture.json");
        assertNotNull(fixture, "Numeric cache fixture should be on the test classpath");

        CacheLoader<Map<String, Integer>> loader = new CacheLoader<>();
        Map<String, Integer> cache = loader.load(Path.of(fixture.toURI()));

        assertEquals(Map.of("visitedDirectories", 12, "cacheVersion", 2), cache);
    }
}
