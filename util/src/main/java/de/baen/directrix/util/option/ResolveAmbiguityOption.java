package de.baen.directrix.util.option;

public class ResolveAmbiguityOption extends AbstractOption {

    private Integer argument;

    public ResolveAmbiguityOption(Integer argument) {
        this.optionName = "RESOLVE_AMBIGUITY";
        this.argument = argument;
    }

    public Integer getArgument() {
        return argument;
    }

}
