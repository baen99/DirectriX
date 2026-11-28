package de.baen.directrix.cli;

import java.util.List;

import de.baen.directrix.core.cache.CacheWrapper;
import de.baen.directrix.core.navigation.Navigator;
import de.baen.directrix.util.ArgumentParser;
import de.baen.directrix.util.error.AmbiguousPathException;
import de.baen.directrix.util.option.AbstractOption;
import de.baen.directrix.util.option.NearestNeighbourOption;
import de.baen.directrix.util.option.ResolveAmbiguityOption;

public class Main {
    /**
     * Printing the target directory to stdout such that the Powershell process can capture it.
     * @param args Array containing the name of the target directory plus optional arguments.
     */
    public static void main(String[] args) {
        
        CacheWrapper cacheWrapper = new CacheWrapper();
        Navigator navigator = new Navigator(cacheWrapper);
        ArgumentParser parser = new ArgumentParser(args);
        AbstractOption option = null;

        try {
            parser.validateArguments();
            option = parser.parseArguments();
        }
        catch (RuntimeException e) { // fängt sowohl ArgumentParsingException als auch UnsupportedOperationException
            System.err.println(e.getMessage());
            System.exit(1);
        }
        
        try {
            if (option == null) {
                System.out.println(navigator.findPathToDirectory(args[0]));
            }
            else if (option instanceof ResolveAmbiguityOption resolveAmbiguityOption) {
                System.out.println(navigator.findPathToDirectory(args[0], resolveAmbiguityOption.getArgument()));
            }
            else if (option instanceof NearestNeighbourOption nearestNeighbourOption) {
                System.out.println(navigator.findPathToNearestDirectory(args[0], nearestNeighbourOption.getCurrentPath()));
            }
            // FUTURE Version 2.2: option instanceof CacheOption
            
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        } catch (AmbiguousPathException e) {
            System.err.println(e.getMessage());
            List<String> paths = e.getPaths();
            //paths.forEach(System.err::println);
            for (int i=0; i<paths.size(); i++) {
                System.err.println(String.format("%d) %s", i+1, paths.get(i)));
            }
            System.exit(1);
        }

        
    }
}