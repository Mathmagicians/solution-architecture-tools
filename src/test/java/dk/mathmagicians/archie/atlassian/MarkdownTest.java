package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.NuggetFixtures.nugget;
import static dk.mathmagicians.archie.NuggetFixtures.opens;
import static dk.mathmagicians.archie.atlassian.FileFixtures.comment;
import static dk.mathmagicians.archie.atlassian.FileFixtures.fence;
import static dk.mathmagicians.archie.atlassian.FileFixtures.header;
import static dk.mathmagicians.archie.atlassian.FileFixtures.lines;
import static dk.mathmagicians.archie.atlassian.FileFixtures.title;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class MarkdownTest {

    static Stream<Arguments> linesAndWhatAReaderIsShown() {
        String text = "We dig upwards.";
        String note = comment("a note");
        List<String> overTwoLines = comment("a note", "of two lines");
        List<String> inAFence = fence("markdown", opens("the-decision"));
        List<String> inCode = List.of("The marker is `%s`.".formatted(opens("the-decision")));
        List<String> inTheHeader = lines(header(Pages.ID, note), title("Hat"));
        return Stream.of(
                Arguments.of(
                        "a line that is a comment is left out",
                        nugget("the-decision", text),
                        List.of(text)),
                Arguments.of(
                        "a comment within a line is left out, and the line stays",
                        List.of(text + note),
                        List.of(text)),
                Arguments.of(
                        "a comment over several lines is left out with its lines",
                        lines("Before", overTwoLines, "After"),
                        List.of("Before", "After")),
                Arguments.of(
                        "a line that was blank before stays",
                        List.of("Before", "", note, "", "After"),
                        List.of("Before", "", "", "After")),
                Arguments.of("a comment in a fence is an example, and stays", inAFence, inAFence),
                Arguments.of("a comment in code stays", inCode, inCode),
                Arguments.of("the header stays as it is", inTheHeader, inTheHeader));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("linesAndWhatAReaderIsShown")
    void aReaderIsShownTheLinesWithoutTheirComments(
            String rule, List<String> lines, List<String> shown) {
        assertEquals(shown, Markdown.shown(lines));
    }

    static Stream<Arguments> aFileAndItsPageAsItIsPulled() {
        String ladder = title("The ladder");
        String name = "the-ladder";
        String five = "Five rungs.";
        String six = "Six rungs.";
        String gap = "Mind the gap.";
        String end = "The end.";
        String count = comment("count them");
        List<String> marked = lines(ladder, "", nugget(name, five), "", end);
        List<String> aNote = lines(five, comment("a note", "of two lines"), end);
        List<String> inAFence = fence("markdown", opens(name));
        return Stream.of(
                Arguments.of(
                        "the two lines of a nugget stay where they were",
                        marked,
                        List.of(ladder, "", five, "", end),
                        marked),
                Arguments.of(
                        "they stay around a text that was edited in Confluence",
                        marked,
                        List.of(ladder, "", six, "", end),
                        lines(ladder, "", nugget(name, six), "", end)),
                Arguments.of(
                        "a line added before a nugget stays outside it",
                        marked,
                        List.of(ladder, "", gap, "", five, "", end),
                        lines(ladder, "", gap, "", nugget(name, five), "", end)),
                Arguments.of(
                        "a line added after a nugget stays outside it",
                        marked,
                        List.of(ladder, "", five, gap, "", end),
                        lines(ladder, "", nugget(name, five), gap, "", end)),
                Arguments.of(
                        "a comment within a line stays in the line the page still has",
                        List.of(ladder, five + " " + count),
                        List.of(ladder, five),
                        List.of(ladder, five + " " + count)),
                Arguments.of(
                        "a comment within a line that was edited stands after the new text",
                        List.of(ladder, five + " " + count, "", end),
                        List.of(ladder, six, "", end),
                        List.of(ladder, six, count, "", end)),
                Arguments.of(
                        "a comment over several lines stays with its lines",
                        aNote,
                        List.of(five, end),
                        aNote),
                Arguments.of(
                        "the header of the file is no line of the page",
                        lines(header(Pages.ID, Trench.LADDER), ladder, nugget(name, five)),
                        List.of(ladder, five),
                        lines(ladder, nugget(name, five))),
                Arguments.of(
                        "a comment in a fence is code the page holds, and comes once",
                        inAFence,
                        inAFence,
                        inAFence));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("aFileAndItsPageAsItIsPulled")
    void aPulledPageKeepsTheCommentsOfItsFile(
            String rule, List<String> file, List<String> pulled, List<String> kept) {
        assertEquals(kept, Markdown.withTheCommentsOf(file, pulled));
    }
}
