package de.baen.directrix.util;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Class for defining distances inside a given file tree.
 */
public class Metric {

    /**
     * Measures the distance between p1 and p2 by counting the number of 
     * elements in their relative path, i.e. the number of
     * traversal steps to navigate from p1 to p2.
     * <p>
     * Symmetric in its arguments, i.e. {@code measureDistance(p1,p2) = measureDistance(p2,p1)}. TODO to test!
     * @param p1
     * @param p2
     * @return
     */
    private static int measureDistance(Path p1, Path p2) {
        return p1.relativize(p2).getNameCount();
    }

    /**
     * 
     * @param p1
     * @param p2
     * @return  Level Difference of p1 and p2 in the tree hierarchy.
    *          <br>
    *          &lt; 0: p1 liegt höher als p2,<br>
    *          &gt; 0: p1 liegt tiefer als p2,<br>
    *          = 0: gleiches Level.
     */
    private static int measureTreelevelDifference(Path p1, Path p2) {
        return p1.getNameCount() - p2.getNameCount();
    }

    public static List<String> sortPathList(List<String> stringList, String currentPath) {
        List<Path> pathList = stringList.stream()
                .map(Path::of)
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll); // collect stream into a modifiable list

        pathList.sort(new PathDistanceComparator(Path.of(currentPath)));
        
        return pathList.stream()
                .map(Path::toString)
                .toList();
    }


    /**
     * Sorts paths based on their "distance" (as per {@link measureDistance}) to a fixed reference point
     * (the current directory path).
     * <p>
     * Bei gleichem Abstand gilt folgende Regel:<br>
     * Zuerst werden Pfade, welche auf einer tieferen Ebene des Filetrees liegen, gewählt 
     * (d.h. von current aus erfolgt eine <b>abwärts</b>-Navigation). Danach Pfade
     * auf der gleichen Ebene wie current und erst dann Pfade auf einer höheren Ebene
     * (d.h. die Navigation von current aus erfolgt <b>aufwärts</b>).
     * Wenn auch nach diesem Kriterium Gleichheit zwischen zwei Pfaden besteht,
     * gelten sie als ununterscheidbar.
     */
    static class PathDistanceComparator implements Comparator<Path> {
        
        /**
         * Reference point to which to calculate the distance to.
         */
        private Path currentPath; 

        PathDistanceComparator(Path currentPath) {
            this.currentPath = currentPath;
        }

        @Override
        public int compare(Path p1, Path p2) {
            // p1 näher an current als p2
            if (measureDistance(currentPath, p1) < measureDistance(currentPath, p2)) {
                return -1;
            }
            // p2 näher an current als p1
            if (measureDistance(currentPath, p1) > measureDistance(currentPath, p2)) {
                return 1;
            }
            // p1 und p2 haben gleichen Abstand zu current
            if (measureTreelevelDifference(p1, p2) > 0) {
                // p1 tiefer als p2
                return -1;
            }
            if (measureTreelevelDifference(p1, p2) < 0) {
                // p1 höher als p2
                return 1;
            }
            // p1 und p2 haben gleiches Level
            return 0;
        }

        
    }


    /*
    Bei -nn option muss powershell silently current path mit an jar passen, um von dort aus Abstände berechnen zu können.
    Navigator stellt einstiegspunkt bereit (vom Argumentparser identifizert und von Main angesprochen), bei dem Navigator bei Ambiguität 
    die ambiguousList nach Distanzen sortiert (durch Metric berechnet). Bei mehreren gleichen Entfernungen muss Regel herangezogen werden: erst
    Pfade nach unten (current.getNameCount() - target.getNameCount() < 0), dann gleiche Ebene (current.getNameCount() - target.getNameCount() = 0) und
    dann Pfade nach oben (current.getNameCount() - target.getNameCount() > 0). -> Eventuell custom Comparator definieren?
    Wenn auch in einem dieser Unterfälle noch 
    Ambiguität besteht, wird einfach ambiguousList.getFirst() gewählt.
    -> Mit geeignetem Comparator wäre Aufruf in jedem Falle einfach ambiguousList.stream().sort(CustomComparator).getFirst()
    */

}
