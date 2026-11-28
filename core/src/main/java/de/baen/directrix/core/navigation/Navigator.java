package de.baen.directrix.core.navigation;

import java.util.List;
import java.util.Map;

import de.baen.directrix.core.cache.CacheWrapper;
import de.baen.directrix.util.Metric;
import de.baen.directrix.util.error.AmbiguousPathException;

/**
 * Encapsulates the navigation logic
 */
public class Navigator {

    private CacheWrapper cacheWrapper;
    private Map<String, List<String>> cache;
    private List<String> targetPathList;

    public Navigator(CacheWrapper cacheWrapper) {
        this.cacheWrapper = cacheWrapper;
    }

    private void initializeAndValidateExistence(String dirName) {
        cache = cacheWrapper.loadCache();
        targetPathList = cache.get(dirName);
        // Pfad nicht vorhanden
        if (targetPathList == null || targetPathList.isEmpty()) {
            throw new IllegalArgumentException(String.format("Keinen Pfad zu Ordner %s gefunden!", dirName));
        }
    }

    public String findPathToNearestDirectory(String dirName, String currentPath) {
        initializeAndValidateExistence(dirName);

        // Ambiguität
        if (targetPathList.size() > 1) {
            return Metric.sortPathList(targetPathList, currentPath).getFirst();
        }

        // Happy Case
        return targetPathList.getFirst();
    }

    /**
     * 
     * @param dirName
     * @param ambiguousListIndex optionales Argument zum Auflösen von Uneindeutigkeit.
     *  Gibt an, der wievielte der möglichen Pfade gewählt werden soll.
     * @return Eindeutigen, vollständigen Pfad zum Zielordner als String.
     */
    public String findPathToDirectory(String dirName, Integer ambiguousListIndex) {
        initializeAndValidateExistence(dirName);

        // Ambiguität
        if (targetPathList.size() > 1) {
            if (ambiguousListIndex == null) {
                String errorMessage = String.format("Pfad zu Ordner %s nicht eindeutig zuordenbar! Wähle einen der Pfade:", dirName);
                throw new AmbiguousPathException(errorMessage, targetPathList);
            }

            if (ambiguousListIndex > targetPathList.size() || ambiguousListIndex <= 0) {
                String errorMessage = String.format("Gewählter Pfad ungültig! Wähle eine Zahl zwischen 1 und %d.", targetPathList.size());
                throw new AmbiguousPathException(errorMessage);
            }
            return targetPathList.get(ambiguousListIndex-1);
            
        }

        // Happy Case
        return targetPathList.getFirst();
    }

    public String findPathToDirectory(String dirName) {
        initializeAndValidateExistence(dirName);
        
        // Ambiguität
        if (targetPathList.size() > 1) {
            String errorMessage = String.format("Pfad zu Ordner %s nicht eindeutig zuordenbar!", dirName);
            throw new AmbiguousPathException(errorMessage, targetPathList);
        }

        // Happy Case
        return targetPathList.getFirst();
    }



}
