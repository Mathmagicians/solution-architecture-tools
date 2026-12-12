package dk.mathmagicians.archtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/// `arch-tool nugget`: a named part of a file, listed and printed.
class NuggetTest {

    @TempDir Path folder;

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();

    @BeforeEach
    void aRecordWithTwoNuggets() throws IOException {
        Files.writeString(
                folder.resolve("record.md"),
                """
                # ADR001: We dig upwards

                ## Decision

                <!-- nugget: the-decision -->
                We dig upwards, because the way out is up.
                <!-- /nugget -->

                The options left behind are long.

                <!-- nugget: the-ladder -->
                ```mermaid
                flowchart TB
                  trench --> ladder --> daylight
                ```
                <!-- /nugget -->
                """);
    }

    private void run(String... words) {
        Nugget.run(folder, new PrintStream(out, true, StandardCharsets.UTF_8), List.of(words));
    }

    private String printed() {
        return out.toString(StandardCharsets.UTF_8);
    }

    @Test
    void aFileListsItsNuggetsALineEachInTheOrderOfTheFile() {
        run("record.md");

        assertEquals("the-decision\nthe-ladder\n", printed());
    }

    @Test
    void aNuggetIsPrintedAsItsLinesWithoutTheMarkers() {
        run("record.md#the-decision");

        assertEquals("We dig upwards, because the way out is up.\n", printed());
    }

    @Test
    void aNuggetOfSeveralLinesKeepsThem() {
        run("record.md#the-ladder");

        assertEquals(
                "```mermaid\nflowchart TB\n  trench --> ladder --> daylight\n```\n", printed());
    }

    @Test
    void aNuggetTheFileHasNotIsRefusedWithTheOnesItHas() {
        Refused refused = assertThrows(Refused.class, () -> run("record.md#the-shovel"));

        assertEquals(
                "record.md has no nugget the-shovel; it has: the-decision, the-ladder",
                refused.getMessage());
    }

    @Test
    void aFileThatIsNotThereIsRefusedByItsName() {
        Refused refused = assertThrows(Refused.class, () -> run("nowhere.md#the-decision"));

        assertEquals("nowhere.md is not there", refused.getMessage());
    }

    @Test
    void aLineThatNamesANuggetOfAFileIsReplacedByTheNugget() {
        List<String> deck =
                List.of(
                        "# Why we dig",
                        "",
                        "<!-- nugget: record.md#the-decision -->",
                        "",
                        "Questions?");

        assertEquals(
                List.of(
                        "# Why we dig",
                        "",
                        "We dig upwards, because the way out is up.",
                        "",
                        "Questions?"),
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
                                        folder, List.of("<!-- nugget: record.md#the-shovel -->")));

        assertTrue(refused.getMessage().startsWith("record.md has no nugget the-shovel"));
    }

    @Test
    void aLineThatNamesANuggetOfAFileIsNoNuggetOfItsOwnFile() throws IOException {
        Files.writeString(
                folder.resolve("deck.md"), "# Why we dig\n<!-- nugget: record.md#the-ladder -->\n");

        run("deck.md");

        assertEquals("", printed());
    }

    @Test
    void aNuggetThatIsNotClosedIsRefusedWithItsLine() throws IOException {
        Files.writeString(
                folder.resolve("open.md"),
                "<!-- nugget: one -->\ntext\n<!-- nugget: two -->\nmore\n<!-- /nugget -->\n");

        Refused refused = assertThrows(Refused.class, () -> run("open.md"));

        assertEquals(
                "open.md, line 3: the nugget one is not closed with <!-- /nugget -->",
                refused.getMessage());
    }

    @Test
    void withoutAFileTheUsageIsTheRefusal() {
        Refused refused = assertThrows(Refused.class, () -> run());

        assertTrue(refused.getMessage().startsWith("usage: arch-tool nugget"));
    }
}
