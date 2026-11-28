package de.baen.directrix.util;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import de.baen.directrix.util.error.ArgumentParsingException;
import de.baen.directrix.util.option.AbstractOption;
import de.baen.directrix.util.option.NearestNeighbourOption;
import de.baen.directrix.util.option.ResolveAmbiguityOption;

public class ArgumentParserTest {

    @Test
    public void validateArgumentsAcceptsOneToThreeArguments() {
        String[][] validArguments = {
                {"projects"},
                {"projects", "--nearest-neighbour"},
                {"projects", "--resolve-ambiguity", "2"}
        };

        for (String[] arguments : validArguments) {
            assertDoesNotThrow(() -> new ArgumentParser(arguments).validateArguments());
        }
    }

    @Test
    public void validateArgumentsRejectsNullEmptyAndMoreThanThreeArguments() {
        String[][] invalidArguments = {
                null,
                {},
                {"projects", "--resolve-ambiguity", "2", "extra"}
        };

        for (String[] arguments : invalidArguments) {
            ArgumentParsingException exception = assertThrows(
                    ArgumentParsingException.class,
                    () -> new ArgumentParser(arguments).validateArguments());
            assertEquals(
                    "Benötige Aufruf der Form: dirx <subcommand> [option] [argument]",
                    exception.getMessage());
        }
    }

    @Test
    public void validateArgumentsRejectsAnOptionAsTheSubcommand() {
        ArgumentParsingException exception = assertThrows(
                ArgumentParsingException.class,
                () -> new ArgumentParser(new String[] {"--nearest-neighbour"})
                        .validateArguments());

        assertEquals("Erster Parameter darf keine Option sein!", exception.getMessage());
    }

    @Test
    public void validateArgumentsRequiresAnOptionAsTheSecondArgument() {
        ArgumentParsingException exception = assertThrows(
                ArgumentParsingException.class,
                () -> new ArgumentParser(new String[] {"projects", "directory"})
                        .validateArguments());

        assertEquals("Zweiter Parameter muss eine Option sein!", exception.getMessage());
    }

    @Test
    public void validateArgumentsRejectsAnOptionAsTheThirdArgument() {
        ArgumentParsingException exception = assertThrows(
                ArgumentParsingException.class,
                () -> new ArgumentParser(
                        new String[] {"projects", "--resolve-ambiguity", "-3"})
                        .validateArguments());

        assertEquals("Dritter Parameter darf keine Option sein!", exception.getMessage());
    }

    @Test
    public void parseArgumentsReturnsNullWhenNoOptionIsGiven() {
        // Given
        String[] args = new String[] {"projects"};
        ArgumentParser parser = new ArgumentParser(args);

        // When
        AbstractOption option = parser.parseArguments();

        // Then
        assertNull(option);
    }

    // ------------ Resolve Ambiguity ---------------
    
    @Test
    public void parsesBothResolveAmbiguityAliases() {
        for (String alias : new String[] {"-ra", "--resolve-ambiguity"}) {
            AbstractOption parsed = new ArgumentParser(
                    new String[] {"projects", alias, "3"}).parseArguments();

            ResolveAmbiguityOption option = assertInstanceOf(ResolveAmbiguityOption.class, parsed);
            assertEquals(3, option.getArgument());
        }
    }

    @Test
    public void resolveAmbiguityRequiresAnArgument() {
        ArgumentParsingException exception = assertThrows(
                ArgumentParsingException.class,
                () -> new ArgumentParser(new String[] {"projects", "--resolve-ambiguity"})
                        .parseArguments());

        assertEquals(
                "Bitte eine Zahl als Argument für --resolve-ambiguity angeben!",
                exception.getMessage());
    }

    @Test
    public void resolveAmbiguityRejectsNonIntegerArgument() {
        assertThrows(
                NumberFormatException.class,
                () -> new ArgumentParser(
                        new String[] {"projects", "--resolve-ambiguity", "first"}).parseArguments());
    }

    @Test
    public void rejectsUnknownOptionsWithSupportedOptionsInMessage() {
        UnsupportedOperationException exception = assertThrows(
                UnsupportedOperationException.class,
                () -> new ArgumentParser(new String[] {"projects", "--unknown"}).parseArguments());

        assertTrue(exception.getMessage().contains("--resolve-ambiguity"));
        assertTrue(exception.getMessage().contains("--nearest-neighbour"));
    }

    // ------------- Nearest Neighbour -----------------------

    @Test
    public void nearestNeighbourAliasesReturnAnOptionWithCurrentPath() {
        String currentPath = "C:\\projects";

        for (String alias : new String[] {"-nn", "--nearest-neighbour"}) {
            AbstractOption parsed = new ArgumentParser(
                    new String[] {"projects", alias, currentPath}).parseArguments();

            NearestNeighbourOption option = assertInstanceOf(NearestNeighbourOption.class, parsed);
            assertEquals(currentPath, option.getCurrentPath());
        }
    }

    @Test
    public void nearestNeighbourOptionRequiresThreeArgs() {
        ArgumentParsingException exception = assertThrows(
                ArgumentParsingException.class,
                () -> new ArgumentParser(
                        new String[] {"projects", "--nearest-neighbour", "hidden current path", "extra"}).parseArguments());

        assertEquals(
                "Option --nearest-neighbour nimmt kein weiteres Argument entgegen!",
                exception.getMessage());
    }

    @Test
    public void nearestNeighbourOptionRejectsNullBlankCurrentPath() {
        for (String currentPath : new String[] {null, " "}) {
            ArgumentParsingException exception = assertThrows(
                    ArgumentParsingException.class,
                    () -> new ArgumentParser(
                            new String[] {"projects", "--nearest-neighbour", currentPath}).parseArguments());

            assertEquals(
                    "Fehler beim Übermitteln des aktuellen Pfades des Powershell-Aufrufers!",
                    exception.getMessage());
        }
    }
}
