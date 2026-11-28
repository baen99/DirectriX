package de.baen.directrix.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

public class MetricTest {

    @Test 
    public void testMeasureDistance() {
        // given
        Path p1 = Path.of("A/..");
        Path p2 = Path.of("A/B/C1/../../C2");

        // when
        int distance = Metric.measureDistance(p1, p2);

        // then
        assertEquals(2, distance);

    }

    @Test 
    public void testMeasureDistanceIsSymmetric() {
        // given
        Path p1 = Path.of("A/B/C");
        Path p2 = Path.of("A/D/E");

        // when
        int distance = Metric.measureDistance(p1, p2);

        // then
        assertEquals(4, distance);
        assertEquals(Metric.measureDistance(p1, p2), Metric.measureDistance(p2, p1));
    }

    @Test 
    public void testMeasureTreelevelDifference() {
        // given
        Path p1 = Path.of("A/B/C");
        Path p2 = Path.of("A/B/D");
        Path p3 = Path.of("A/B");
        Path p4 = Path.of("A/B/C/D");

        // when & then
        assertEquals(0, Metric.measureTreelevelDifference(p1, p2));
        assertEquals(1, Metric.measureTreelevelDifference(p1, p3));
        assertEquals(-1, Metric.measureTreelevelDifference(p1, p4));
    }

    @Test
    public void pathDistanceComparatorOrdersByDistanceFromCurrentPath() {
        Metric.PathDistanceComparator comparator =
                new Metric.PathDistanceComparator(Path.of("A/B"));
        Path nearer = Path.of("A/B/C");
        Path farther = Path.of("A/C");

        assertEquals(-1, comparator.compare(nearer, farther));
        assertEquals(1, comparator.compare(farther, nearer));
    }

    @Test
    public void pathDistanceComparatorPrefersDeeperPathWhenDistancesAreEqual() {
        Metric.PathDistanceComparator comparator =
                new Metric.PathDistanceComparator(Path.of("A/B/C"));
        Path deeper = Path.of("A/B/C/D");
        Path higher = Path.of("A/B");

        assertEquals(-1, comparator.compare(deeper, higher));
        assertEquals(1, comparator.compare(higher, deeper));
    }

    @Test
    public void pathDistanceComparatorReturnsZeroForEqualDistanceAndLevel() {
        Metric.PathDistanceComparator comparator =
                new Metric.PathDistanceComparator(Path.of("A/B"));

        assertEquals(0, comparator.compare(Path.of("A/C"), Path.of("A/D")));
    }

    @Test
    public void sortPathListOrdersPathsByDistanceAndTreeLevel() {
        List<String> paths = List.of("A/C", "A", "A/B/C/D", "A/B/C");

        List<String> sortedPaths = Metric.sortPathList(paths, "A/B");

        assertEquals(
                List.of(
                        Path.of("A/B/C").toString(),
                        Path.of("A").toString(),
                        Path.of("A/B/C/D").toString(),
                        Path.of("A/C").toString()),
                sortedPaths);
    }

}
