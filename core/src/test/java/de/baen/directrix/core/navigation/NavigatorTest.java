package de.baen.directrix.core.navigation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import de.baen.directrix.core.cache.CacheWrapper;
import de.baen.directrix.util.error.AmbiguousPathException;

class NavigatorTest {

    @Test
    public void findPathToDirectoryHappyCase() {
        // Given
        Map<String, List<String>> map = Map.of(
            "A", List.of("C:\\workspace\\A"),
            "B", List.of("C:\\workspace\\A\\B"));
        CacheWrapperMock mock = new CacheWrapperMock(map);
        Navigator toTest = new Navigator(mock);
        
        // When
        String path = toTest.findPathToDirectory("B");

        // Then
        assertEquals("C:\\workspace\\A\\B", path);

    }

    @Test
    public void findPathToDirectoryAmbiguousPaths() {
        // Given
        List<String> ambiguousList = List.of("C:\\workspace\\A\\B", "D:\\backup\\B");
        Map<String, List<String>> map = Map.of(
            "A", List.of("C:\\workspace\\A"),
            "B", ambiguousList);
        CacheWrapperMock mock = new CacheWrapperMock(map);
        Navigator toTest = new Navigator(mock);
        
        // When
        AmbiguousPathException exception = assertThrows(
            AmbiguousPathException.class, 
            () -> toTest.findPathToDirectory("B"));

        // Then
        assertEquals("Pfad zu Ordner B nicht eindeutig zuordenbar!", exception.getMessage());
        assertEquals(ambiguousList, exception.getPaths());

    }

    @Test
    public void findPathToDirectoryPathNotFound() {
        // Given
        Map<String, List<String>> map = Map.of(
            "A", List.of("C:\\workspace\\A"));
        CacheWrapperMock mock = new CacheWrapperMock(map);
        Navigator toTest = new Navigator(mock);
        
        // When
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class, 
            () -> toTest.findPathToDirectory("B"));

        // Then
        assertEquals("Keinen Pfad zu Ordner B gefunden!", exception.getMessage());

    }

    @Test
    public void findPathToDirectoryNullPath() {
        // Given
        Map<String, List<String>> map = new HashMap<>(); // HashMap allows null values
        map.put("B", null);
        CacheWrapperMock mock = new CacheWrapperMock(map);
        Navigator toTest = new Navigator(mock);
        
        // When
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class, 
            () -> toTest.findPathToDirectory("B"));

        // Then
        assertEquals("Keinen Pfad zu Ordner B gefunden!", exception.getMessage());

    }

    @Test
    public void findPathToDirectoryResolveAmbiguityException() {
        // Given
        Map<String, List<String>> map = Map.of(
                "A", List.of("C:\\workspace\\A"),
                "B", List.of("C:\\workspace\\A\\B", "D:\\backup\\B"));
        CacheWrapperMock mock = new CacheWrapperMock(map);
        Navigator toTest = new Navigator(mock);
        
        // When
        AmbiguousPathException exception = assertThrows(
            AmbiguousPathException.class, 
            () -> toTest.findPathToDirectory("B", 3));

        // Then
        assertEquals("Gewählter Pfad ungültig! Wähle eine Zahl zwischen 1 und 2.", exception.getMessage());
        assertEquals(List.of(), exception.getPaths());

    }

    @Test
    public void findPathToDirectoryResolveAmbiguityHappyCase() {
        // Given
        Map<String, List<String>> map = Map.of(
                "A", List.of("C:\\workspace\\A"),
                "B", List.of("C:\\workspace\\A\\B", "D:\\backup\\B"));
        CacheWrapperMock mock = new CacheWrapperMock(map);
        Navigator toTest = new Navigator(mock);
        
        // When
        String path = toTest.findPathToDirectory("B", 2);

        // Then
        assertEquals("D:\\backup\\B", path);

    }

    @Test
    public void findPathToNearestDirectoryReturnsTheClosestAmbiguousPath() {
        Map<String, List<String>> map = Map.of(
                "C", List.of("A/C", "A/B/C"));
        Navigator toTest = new Navigator(new CacheWrapperMock(map));

        String path = toTest.findPathToNearestDirectory("C", "A/B");

        assertEquals(Path.of("A/B/C").toString(), path);
    }

    @Test
    public void findPathToNearestDirectoryReturnsTheOnlyMatchingPath() {
        Map<String, List<String>> map = Map.of(
                "C", List.of("A/B/C"));
        Navigator toTest = new Navigator(new CacheWrapperMock(map));

        String path = toTest.findPathToNearestDirectory("C", "A/B");

        assertEquals("A/B/C", path);
    }



    class CacheWrapperMock extends CacheWrapper {

        private Map<String, List<String>> returnedMap;
        
        CacheWrapperMock(Map<String, List<String>> returnedMap) {
            this.returnedMap = returnedMap;
        }

        @Override 
        public Map<String, List<String>> loadCache() {
            return returnedMap;
        }

    }

}
