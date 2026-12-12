package dk.mathmagicians.archtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/// `archie nugget`: a named part of a file, listed and printed.
class NuggetTest {

    private static final String RECORD = "record.md";
    private static final String THE_DECISION = RECORD + "#the-decision";
    private static final String DECISION = "We dig upwards, because the way out is up.";
    private static final String EMBEDS = "<!-- nugget: %s -->";

    /// a file whose first nugget is not closed
    private static final String OPEN = "open.md";

    @TempDir Path folder;

    private final Printed out = new Printed();

    @BeforeEach
    void aRecordWithTwoNuggetsAndAFileWithOneLeftOpen() throws IOException {
        Files.writeString(
                folder.resolve(RECORD),
                """
                # ADR001: We dig upwards

                ## Decision

                <!-- nugget: the-decision -->
                %s
                <!-- /nugget -->

                The options left behind are long.

                <!-- nugget: the-ladder -->
                ```mermaid
                flowchart TB
                  trench --> ladder --> daylight
                ```
                <!-- /nugget -->
                """
                        .formatted(DECISION));
        Files.writeString(
                folder.resolve(OPEN),
                "<!-- nugget: one -->\ntext\n<!-- nugget: two -->\nmore\n<!-- /nugget -->\n");
    }

    private void run(String... words) {
        Nugget.run(folder, out.stream(), List.of(words));
    }

    private String printed() {
        return out.text();
    }

    static Stream<Arguments> anAddressAndWhatItPrints() {
        return Stream.of(
                Arguments.of(
                        "a file lists its nuggets, a line each, in the order of the file",
                        RECORD,
                        "the-decision\nthe-ladder\n"),
                Arguments.of(
                        "a nugget is printed as its lines, without the markers",
                        THE_DECISION,
                        DECISION + "\n"),
                Arguments.of(
                        "a nugget of several lines keeps them",
                        RECORD + "#the-ladder",
                        "```mermaid\nflowchart TB\n  trench --> ladder --> daylight\n```\n"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("anAddressAndWhatItPrints")
    void anAddressPrintsWhatItNames(String rule, String address, String expected) {
        run(address);

        assertEquals(expected, printed());
    }

    static Stream<Arguments> anAddressAndItsRefusal() {
        return Stream.of(
                Arguments.of(
                        "a nugget the file has not is refused with the ones it has",
                        RECORD + "#the-shovel",
                        RECORD + " has no nugget the-shovel; it has: the-decision, the-ladder"),
                Arguments.of(
                        "a file that is not there is refused by its name",
                        "nowhere.md#the-decision",
                        "nowhere.md is not there"),
                Arguments.of(
                        "a nugget that is not closed is refused with its line",
                        OPEN,
                        OPEN + ", line 3: the nugget one is not closed with <!-- /nugget -->"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("anAddressAndItsRefusal")
    void anAddressThatNamesNothingIsRefused(String rule, String address, String message) {
        Refused refused = assertThrows(Refused.class, () -> run(address));

        assertEquals(message, refused.getMessage());
    }

    @Test
    void aLineThatNamesANuggetOfAFileIsReplacedByTheNugget() {
        List<String> deck =
                List.of("# Why we dig", "", EMBEDS.formatted(THE_DECISION), "", "Questions?");

        assertEquals(
                List.of("# Why we dig", "", DECISION, "", "Questions?"),
                Nugget.embedded(folder, deck));
    }

    @Test
    void aTextWithoutSuchALineStaysAsItIs() {
        List<String> deck = List.of("# Why we dig", "<!-- a comment -->", "Questions?");

        assertEquals(deck, Nugget.embedded(folder, deck));
    }

    @Test
    void aLineThatNamesANuggetTheFileHasNotIsRefused() {
        Refused refused =
                assertThrows(
                        Refused.class,
                        () ->
                                Nugget.embedded(
                                        folder, List.of(EMBEDS.formatted(RECORD + "#the-shovel"))));

        assertTrue(refused.getMessage().startsWith(RECORD + " has no nugget the-shovel"));
    }

    @Test
    void aLineThatNamesANuggetOfAFileIsNoNuggetOfItsOwnFile() throws IOException {
        Files.writeString(
                folder.resolve("deck.md"),
                "# Why we dig\n" + EMBEDS.formatted(RECORD + "#the-ladder") + "\n");

        run("deck.md");

        assertEquals("", printed());
    }

    @Test
    void withoutAFileTheUsageIsTheRefusal() {
        Refused refused = assertThrows(Refused.class, () -> run());

        assertTrue(refused.getMessage().startsWith("usage: archie nugget"));
    }
}
