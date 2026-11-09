package de.baen.directrix.util.error;

import java.util.List;

public class AmbiguousPathException extends AbstractDirectrixException {

    private List<String> paths;

    public AmbiguousPathException(String message, List<String> paths) {
        super(message);
        if (paths != null) {
            this.paths = paths;
        } else {
            this.paths = List.of(); // leere Liste, um NPE zu verhindern
        }
        
    }

    public AmbiguousPathException(String message) {
        this(message, null);
    }

    public List<String> getPaths() {
        return paths;
    } 

}
