package de.baen.directrix.util.option;

public class NearestNeighbourOption extends AbstractOption {

    private String currentPath;

    public NearestNeighbourOption(String currentPath) {
        this.optionName = "NEAREST_NEIGHBOUR";
        this.currentPath = currentPath;
    }

    public String getCurrentPath() {
        return currentPath;
    }

}
