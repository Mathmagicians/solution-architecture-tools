package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.Burrow.OPEN;
import static dk.mathmagicians.archie.Burrow.RECORD;
import static dk.mathmagicians.archie.Burrow.THE_DECISION;
import static dk.mathmagicians.archie.Burrow.WE_DIG_UPWARDS;
import static dk.mathmagicians.archie.NuggetFixtures.closes;
import static dk.mathmagicians.archie.NuggetFixtures.takes;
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
                        .formatted(WE_DIG_UPWARDS));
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
                        WE_DIG_UPWARDS + "\n"),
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
                        Nugget.NO_NUGGET.formatted(
                                RECORD,
                                "the-shovel",
                                Refused.itHas(List.of("the-decision", "the-ladder")))),
                Arguments.of(
                        "a file that is not there is refused by its name",
                        "nowhere.md#the-decision",
                        Nugget.NOT_THERE.formatted("nowhere.md")),
                Arguments.of(
                        "a nugget that is not closed is refused with its line",
                        OPEN,
                        Nugget.NOT_CLOSED.formatted(OPEN, 3, "one", closes())));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("anAddressAndItsRefusal")
    void anAddressThatNamesNothingIsRefused(String rule, String address, String message) {
        Refused refused = assertThrows(Refused.class, () -> run(address));

        assertEquals(message, refused.getMessage());
    }

    static Stream<Arguments> aFileAndTheCommentItMarksANuggetWith() {
        return Stream.of(
                Arguments.of("Makefile", "# nugget: the-dig", "# /nugget"),
                Arguments.of("settings.yaml", "  # nugget: the-dig", "  # /nugget"),
                Arguments.of("Spade.java", "    // nugget: the-dig", "    // /nugget"),
                Arguments.of("burrow.css", "/* nugget: the-dig */", "/* /nugget */"),
                Arguments.of("tunnel.puml", "' nugget: the-dig", "' /nugget"),
                Arguments.of("tunnel.mmd", "%% nugget: the-dig", "%% /nugget"),
                Arguments.of("gold.sql", "-- nugget: the-dig", "-- /nugget"),
                Arguments.of("map.svg", "<!-- nugget: the-dig -->", "<!-- /nugget -->"));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @MethodSource("aFileAndTheCommentItMarksANuggetWith")
    void aNuggetIsMarkedWithTheCommentOfItsFile(String file, String opens, String closes)
            throws IOException {
        Files.writeString(
                folder.resolve(file),
                String.join("\n", "before", opens, "\tdig upwards", closes, "after") + "\n");

        run(file + "#the-dig");

        assertEquals("\tdig upwards\n", printed());
    }

    @Test
    void aNuggetThatIsNotClosedIsRefusedWithTheLineThatClosesItInItsOwnComment()
            throws IOException {
        Files.writeString(folder.resolve("Makefile"), "# nugget: the-dig\ndig:\n\t@echo up\n");

        Refused refused = assertThrows(Refused.class, () -> run("Makefile"));

        assertEquals(
                Nugget.NOT_CLOSED.formatted("Makefile", 3, "the-dig", "# /nugget"),
                refused.getMessage());
    }

    @Test
    void aDeckTakesANuggetOfAMakefileAsItTakesOneOfARecord() throws IOException {
        Files.writeString(
                folder.resolve("Makefile"), "# nugget: the-dig\ndig:\n\t@echo up\n# /nugget\n");

        assertEquals(
                List.of("```make", "dig:", "\t@echo up", "```"),
                Nugget.embedded(folder, List.of("```make", takes("Makefile#the-dig"), "```")));
    }

    @Test
    void theManualIsReadWithoutTheMarkersMarkdownHidesAndWithTheOnesAFenceShows() {
        List<String> readme =
                List.of(
                        "## Decision",
                        "<!-- nugget: the-decision -->",
                        "We dig upwards.",
                        "<!-- /nugget -->",
                        "   ```markdown",
                        "   <!-- nugget: an-example -->",
                        "   <!-- /nugget -->",
                        "   ```",
                        "# nugget: a heading Markdown shows");

        assertEquals(
                List.of(
                        "## Decision",
                        "We dig upwards.",
                        "   ```markdown",
                        "   <!-- nugget: an-example -->",
                        "   <!-- /nugget -->",
                        "   ```",
                        "# nugget: a heading Markdown shows"),
                Nugget.asRead(readme));
    }

    @Test
    void theReadmeListsEveryCommentANuggetIsMarkedWith() throws IOException {
        String readme = Files.readString(Path.of("README.md"));

        for (Nugget.Comment comment : Nugget.COMMENTS) {
            String row = "| `%s` | %s |".formatted(comment.written("nugget: <name>"), comment.in());
            assertTrue(readme.contains(row), row);
        }
    }

    @Test
    void aLineThatNamesANuggetOfAFileIsReplacedByTheNugget() {
        List<String> deck = List.of("# Why we dig", "", takes(THE_DECISION), "", "Questions?");

        assertEquals(
                List.of("# Why we dig", "", WE_DIG_UPWARDS, "", "Questions?"),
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
                        () -> Nugget.embedded(folder, List.of(takes(RECORD + "#the-shovel"))));

        assertTrue(
                refused.getMessage()
                        .startsWith(Nugget.NO_NUGGET.formatted(RECORD, "the-shovel", "")));
    }

    @Test
    void aLineThatNamesANuggetOfAFileIsNoNuggetOfItsOwnFile() throws IOException {
        Files.writeString(
                folder.resolve("deck.md"), "# Why we dig\n" + takes(RECORD + "#the-ladder") + "\n");

        run("deck.md");

        assertEquals("", printed());
    }

    @Test
    void withoutAFileTheUsageIsTheRefusal() {
        Refused refused = assertThrows(Refused.class, () -> run());

        assertEquals(Refused.usage(Nugget.USAGE).getMessage(), refused.getMessage());
    }
}
