package de.baen.directrix.core;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import de.baen.directrix.util.Metric;

public class Main {

    public static void main(String[] args) {
        List<String> pathList = new ArrayList<>();
        pathList.add("root/A2/B3");
        pathList.add("root/A1/B1/C2");
        pathList.add("root/A1/B1");
        pathList.add("root/A2");
        System.out.println(pathList);
        System.out.println(Metric.sortPathList(pathList, "root/A1"));

        /* 
        CacheWrapper cacheWrapper = new CacheWrapper();
        Map<String, List<String>> cache = cacheWrapper.loadCache();
        //System.out.println(cache);
        cacheWrapper.saveCache();
        */
    }

}
