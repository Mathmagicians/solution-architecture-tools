package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.Burrow.A_DECK;
import static dk.mathmagicians.archie.Burrow.A_DRAWING;
import static dk.mathmagicians.archie.Burrow.A_TARGET;
import static dk.mathmagicians.archie.Burrow.CLOSED_IN_A_MAKEFILE;
import static dk.mathmagicians.archie.Burrow.DECISION;
import static dk.mathmagicians.archie.Burrow.DIG;
import static dk.mathmagicians.archie.Burrow.IN_A_MAKEFILE;
import static dk.mathmagicians.archie.Burrow.ITS_HEADING;
import static dk.mathmagicians.archie.Burrow.LADDER;
import static dk.mathmagicians.archie.Burrow.MAKE;
import static dk.mathmagicians.archie.Burrow.MAKEFILE;
import static dk.mathmagicians.archie.Burrow.NO_FILE;
import static dk.mathmagicians.archie.Burrow.ONE;
import static dk.mathmagicians.archie.Burrow.OPEN;
import static dk.mathmagicians.archie.Burrow.QUESTIONS;
import static dk.mathmagicians.archie.Burrow.RECORD;
import static dk.mathmagicians.archie.Burrow.SHOVEL;
import static dk.mathmagicians.archie.Burrow.THE_DECISION;
import static dk.mathmagicians.archie.Burrow.THE_DIG;
import static dk.mathmagicians.archie.Burrow.THE_LADDER;
import static dk.mathmagicians.archie.Burrow.THE_SHOVEL;
import static dk.mathmagicians.archie.Burrow.WE_DIG_UPWARDS;
import static dk.mathmagicians.archie.Burrow.WHY_WE_DIG;
import static dk.mathmagicians.archie.NuggetFixtures.closes;
import static dk.mathmagicians.archie.NuggetFixtures.nugget;
import static dk.mathmagicians.archie.NuggetFixtures.opens;
import static dk.mathmagicians.archie.NuggetFixtures.takes;
import static dk.mathmagicians.archie.atlassian.FileFixtures.code;
import static dk.mathmagicians.archie.atlassian.FileFixtures.comment;
import static dk.mathmagicians.archie.atlassian.FileFixtures.fence;
import static dk.mathmagicians.archie.atlassian.FileFixtures.file;
import static dk.mathmagicians.archie.atlassian.FileFixtures.lines;
import static dk.mathmagicians.archie.atlassian.FileFixtures.row;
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
        Files.writeString(folder.resolve(RECORD), Burrow.record());
        Files.writeString(folder.resolve(OPEN), Burrow.open());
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
                        file(DECISION, LADDER)),
                Arguments.of(
                        "a nugget is printed as its lines, without the markers",
                        THE_DECISION,
                        file(WE_DIG_UPWARDS)),
                Arguments.of("a nugget of several lines keeps them", THE_LADDER, file(A_DRAWING)));
    }

    @ParameterizedTest(name = Cases.BY_ITS_RULE)
    @MethodSource("anAddressAndWhatItPrints")
    void anAddressPrintsWhatItNames(String rule, String address, String expected) {
        run(address);

        assertEquals(expected, printed());
    }

    static Stream<Arguments> anAddressAndItsRefusal() {
        return Stream.of(
                Arguments.of(
                        "a nugget the file has not is refused with the ones it has",
                        THE_SHOVEL,
                        Nugget.NO_NUGGET.formatted(
                                RECORD, SHOVEL, Refused.itHas(List.of(DECISION, LADDER)))),
                Arguments.of(
                        "a file that is not there is refused by its name",
                        NO_FILE + Nugget.OF + DECISION,
                        Nugget.NOT_THERE.formatted(NO_FILE)),
                Arguments.of(
                        "a nugget that is not closed is refused with its line",
                        OPEN,
                        Nugget.NOT_CLOSED.formatted(OPEN, 3, ONE, closes())));
    }

    @ParameterizedTest(name = Cases.BY_ITS_RULE)
    @MethodSource("anAddressAndItsRefusal")
    void anAddressThatNamesNothingIsRefused(String rule, String address, String message) {
        Refused refused = assertThrows(Refused.class, () -> run(address));

        assertEquals(message, refused.getMessage());
    }

    /// The comment of each kind of file, typed here: its form is what the test proves.
    static Stream<Arguments> aFileAndTheCommentItMarksANuggetWith() {
        return Stream.of(
                Arguments.of(MAKEFILE, IN_A_MAKEFILE, CLOSED_IN_A_MAKEFILE),
                Arguments.of("settings.yaml", "  # nugget: " + DIG, "  # /nugget"),
                Arguments.of("Spade.java", "    // nugget: " + DIG, "    // /nugget"),
                Arguments.of("burrow.css", "/* nugget: " + DIG + " */", "/* /nugget */"),
                Arguments.of("tunnel.puml", "' nugget: " + DIG, "' /nugget"),
                Arguments.of("tunnel.mmd", "%% nugget: " + DIG, "%% /nugget"),
                Arguments.of("gold.sql", "-- nugget: " + DIG, "-- /nugget"),
                Arguments.of("map.svg", opens(DIG), closes()));
    }

    @ParameterizedTest(name = Cases.BY_ITS_FIRST_TWO)
    @MethodSource("aFileAndTheCommentItMarksANuggetWith")
    void aNuggetIsMarkedWithTheCommentOfItsFile(String file, String opens, String closes)
            throws IOException {
        String itsLine = Burrow.ITS_RECIPE;
        Files.writeString(
                folder.resolve(file), file(WHY_WE_DIG, opens, itsLine, closes, QUESTIONS));

        run(file + Nugget.OF + DIG);

        assertEquals(file(itsLine), printed());
    }

    @Test
    void aNuggetThatIsNotClosedIsRefusedWithTheLineThatClosesItInItsOwnComment()
            throws IOException {
        Files.writeString(folder.resolve(MAKEFILE), file(IN_A_MAKEFILE, A_TARGET));

        Refused refused = assertThrows(Refused.class, () -> run(MAKEFILE));

        assertEquals(
                Nugget.NOT_CLOSED.formatted(MAKEFILE, 3, DIG, CLOSED_IN_A_MAKEFILE),
                refused.getMessage());
    }

    @Test
    void aDeckTakesANuggetOfAMakefileAsItTakesOneOfARecord() throws IOException {
        Files.writeString(
                folder.resolve(MAKEFILE), file(IN_A_MAKEFILE, A_TARGET, CLOSED_IN_A_MAKEFILE));

        assertEquals(
                fence(MAKE, A_TARGET.toArray(String[]::new)),
                Nugget.embedded(folder, fence(MAKE, takes(THE_DIG))));
    }

    @Test
    void theManualIsReadWithoutTheMarkersMarkdownHidesAndWithTheOnesAFenceShows() {
        List<String> anExample =
                fence(Burrow.MARKDOWN, opens(SHOVEL), closes()).stream()
                        .map(NuggetFixtures::underAnItem)
                        .toList();
        String aHeadingMarkdownShows = IN_A_MAKEFILE;
        List<String> readme =
                lines(
                        ITS_HEADING,
                        nugget(DECISION, WE_DIG_UPWARDS),
                        anExample,
                        aHeadingMarkdownShows);

        assertEquals(
                lines(ITS_HEADING, WE_DIG_UPWARDS, anExample, aHeadingMarkdownShows),
                Nugget.asRead(readme));
    }

    @Test
    void theReadmeListsEveryCommentANuggetIsMarkedWith() throws IOException {
        String readme = Files.readString(Path.of(Archie.MANUAL));

        for (Nugget.Comment comment : Nugget.COMMENTS) {
            String row = row(code(comment.written(Nugget.OPENING)), comment.in());
            assertTrue(readme.contains(row), row);
        }
    }

    @Test
    void aLineThatNamesANuggetOfAFileIsReplacedByTheNugget() {
        List<String> deck = List.of(WHY_WE_DIG, "", takes(THE_DECISION), "", QUESTIONS);

        assertEquals(
                List.of(WHY_WE_DIG, "", WE_DIG_UPWARDS, "", QUESTIONS),
                Nugget.embedded(folder, deck));
    }

    @Test
    void aTextWithoutSuchALineStaysAsItIs() {
        List<String> deck = List.of(WHY_WE_DIG, comment(WE_DIG_UPWARDS), QUESTIONS);

        assertEquals(deck, Nugget.embedded(folder, deck));
    }

    @Test
    void aLineThatNamesANuggetTheFileHasNotIsRefused() {
        Refused refused =
                assertThrows(
                        Refused.class, () -> Nugget.embedded(folder, List.of(takes(THE_SHOVEL))));

        assertTrue(refused.getMessage().startsWith(Nugget.NO_NUGGET.formatted(RECORD, SHOVEL, "")));
    }

    @Test
    void aLineThatNamesANuggetOfAFileIsNoNuggetOfItsOwnFile() throws IOException {
        Files.writeString(folder.resolve(A_DECK.file()), A_DECK.text());

        run(A_DECK.file());

        assertEquals("", printed());
    }

    @Test
    void withoutAFileTheUsageIsTheRefusal() {
        Refused refused = assertThrows(Refused.class, () -> run());

        assertEquals(Refused.usage(Nugget.USAGE).getMessage(), refused.getMessage());
    }
}
