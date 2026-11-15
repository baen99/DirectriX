package de.baen.directrix.util;

import de.baen.directrix.util.error.ArgumentParsingException;
import de.baen.directrix.util.option.AbstractOption;
import de.baen.directrix.util.option.NearestNeighbourOption;
import de.baen.directrix.util.option.ResolveAmbiguityOption;

public class ArgumentParser {

    private String[] args;

    public ArgumentParser(String[] args) {
        this.args = args;
    }

    /**
     * Momentan werden nur Aufrufe der reinen Form {@code dirx <subcommand> [option] [argument]} unterstützt.
     * D.h. mindestens 1 Parameter (subcommand), höchstens 3 (optionale Parameter). Es lassen sich 
     * im Moment noch nicht mehr als 1 subcommand oder option miteinander kombinieren.
     */
    public void validateArguments() {
        if (args == null || args.length == 0 || args.length > 3) {
            throw new ArgumentParsingException("Benötige Aufruf der Form: dirx <subcommand> [option] [argument]");
        }
        if (args[0].startsWith("-")) {
            throw new ArgumentParsingException("Erster Parameter darf keine Option sein!");
        }
        if (args.length >= 2) {
            if (!args[1].startsWith("-")) {
                throw new ArgumentParsingException("Zweiter Parameter muss eine Option sein!");
            }
            if (args.length == 3) {
                if (args[2].startsWith("-")) {
                    throw new ArgumentParsingException("Dritter Parameter darf keine Option sein!");
                }
            }
        }
    }

    /**
     * Gibt ein Objekt vom Typ der ermittelten Option zurück, damit dieses vom Aufrufer
     * an die {@link Navigator} Klasse weitergegeben werden kann. Somit sind die
     * Responsibilities des {@link ArgumentParser}s und {@link Navigator}s logisch voneinander 
     * getrennt und nur ein übergeordneter Aufrufer kann sie miteinander verknüpfen.
     * @return Konkrete Subklasse von {@link AbstractOption}, welche die ermittelte
     * Option beschreibt. null falls keine optionalen Argumente übergeben wurden.
     */
    public AbstractOption parseArguments() {
        if (args.length == 1) {
            return null;
        }

        AbstractOption option;
        switch (args[1]) {
            case "-ra": // bewusster Fallthrough für identische Behandlung
            case "--resolve-ambiguity": 
                option = createResolveAmbiguityOption();
                break;
            case "-nn":
            case "--nearest-neighbour":
                option = createNearestNeighbourOption();
                break;
            default:
                String errorMessage = String.format("Bitte eine der unterstützten Optionen verwenden:"+
                    "%n [--resolve-ambiguity | -ra]"+
                    "%n [--nearest-neighbour | -nn]");
                throw new UnsupportedOperationException(errorMessage);
        }
        return option;
    }

    private AbstractOption createNearestNeighbourOption() {
        if (args.length != 3) {
            throw new ArgumentParsingException("Option --nearest-neighbour nimmt kein weiteres Argument entgegen!");
        }
        if (args[2] == null || args[2].isBlank()) {
            throw new ArgumentParsingException("Fehler beim Übermitteln des aktuellen Pfades des Powershell-Aufrufers!");
        }
        return new NearestNeighbourOption(args[2]);
    }

    private AbstractOption createResolveAmbiguityOption() {
        if (args.length <= 2) {
            // kein Argument mit übergeben
            throw new ArgumentParsingException("Bitte eine Zahl als Argument für --resolve-ambiguity angeben!");
        }
        Integer parsedIntegerArgument = Integer.parseInt(args[2]);
        return new ResolveAmbiguityOption(parsedIntegerArgument);
    }

    /**
     * Ermittelt anhand des subcommands, in welchem Mode 'dirx' ausgeführt werden soll.
     * Derzeit unterstützte Modi:
     *  1. Hauptmodus: dirx <dir-name> [option] [argument]. Wechselt in Verzeichnis.
     *  2. Cache-Modus: dirx cache [option] [argument]. Gibt Informationen zum Zustand des Caches
     *     aus, ohne eine Aktion auszuführen.
     * 
     * @TODO Implement Me!
     */
    public void determineMode() {}

}
