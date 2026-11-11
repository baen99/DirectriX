package de.baen.directrix.core.cache;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class CacheWrapperTest {

    @TempDir
    private Path temporaryDirectory;

    @Test
    public void scansLeafDirectoriesAndMergesRepeatedDirectoryNames() throws Exception {
        Path root = Files.createDirectory(temporaryDirectory.resolve("root"));
        Path firstBranch = Files.createDirectories(root.resolve("first").resolve("shared"));
        Path secondBranch = Files.createDirectories(root.resolve("second").resolve("shared"));

        Map<String, List<String>> scanned = new CacheWrapper().addChildrenToMapRecursively(root);
        Map<String, List<String>> expected = Map.of(
                "root", List.of(root.toString()),
                "first", List.of(root.resolve("first").toString()),
                "second", List.of(root.resolve("second").toString()),
                "shared", List.of(firstBranch.toString(), secondBranch.toString()));

        assertEquals(expected.keySet(), scanned.keySet());
        expected.forEach((name, paths) ->
                assertEquals(Set.copyOf(paths), Set.copyOf(scanned.get(name)), name));
    }

    @Test
    public void continuesScanningWhenOneBranchThrowsIOException() throws Exception {
        Path root = Files.createDirectory(temporaryDirectory.resolve("root"));
        Path failedBranch = Files.createDirectory(root.resolve("broken"));
        Files.createDirectory(failedBranch.resolve("missing-leaf"));
        Path visibleLeaf = Files.createDirectories(root.resolve("healthy").resolve("visible-leaf"));

        CacheWrapper scanner = new CacheWrapper() {
            @Override
            Stream<Path> listChildren(Path dir) throws IOException {
                if (dir.equals(failedBranch)) {
                    throw new IOException("Simulated scan failure");
                }
                return super.listChildren(dir);
            }
        };

        Map<String, List<String>> scanned = scanner.addChildrenToMapRecursively(root);

        assertEquals(Map.of(
                "root", List.of(root.toString()),
                "healthy", List.of(root.resolve("healthy").toString()),
                "visible-leaf", List.of(visibleLeaf.toString())),
                scanned);
    }
}
