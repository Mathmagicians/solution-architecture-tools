package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.Burrow.DECISION;
import static dk.mathmagicians.archie.Cases.BY_ITS_RULE;
import static dk.mathmagicians.archie.NuggetFixtures.nugget;
import static dk.mathmagicians.archie.NuggetFixtures.opens;
import static dk.mathmagicians.archie.atlassian.FileFixtures.betweenTheMarks;
import static dk.mathmagicians.archie.atlassian.FileFixtures.code;
import static dk.mathmagicians.archie.atlassian.FileFixtures.comment;
import static dk.mathmagicians.archie.atlassian.FileFixtures.fence;
import static dk.mathmagicians.archie.atlassian.FileFixtures.header;
import static dk.mathmagicians.archie.atlassian.FileFixtures.lines;
import static dk.mathmagicians.archie.atlassian.FileFixtures.onOneLine;
import static dk.mathmagicians.archie.atlassian.FileFixtures.title;
import static dk.mathmagicians.archie.atlassian.Trench.AFTER;
import static dk.mathmagicians.archie.atlassian.Trench.A_NOTE;
import static dk.mathmagicians.archie.atlassian.Trench.BEFORE;
import static dk.mathmagicians.archie.atlassian.Trench.DEEP;
import static dk.mathmagicians.archie.atlassian.Trench.DEEPER;
import static dk.mathmagicians.archie.atlassian.Trench.FIVE_RUNGS;
import static dk.mathmagicians.archie.atlassian.Trench.FOUR_RUNGS;
import static dk.mathmagicians.archie.atlassian.Trench.GAP;
import static dk.mathmagicians.archie.atlassian.Trench.LADDER;
import static dk.mathmagicians.archie.atlassian.Trench.MARKDOWN;
import static dk.mathmagicians.archie.atlassian.Trench.OF_TWO_LINES;
import static dk.mathmagicians.archie.atlassian.Trench.SIX_RUNGS;
import static dk.mathmagicians.archie.atlassian.Trench.WE_DIG;
import static dk.mathmagicians.archie.atlassian.Trench.theLadder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class MarkdownTest {

    static Stream<Arguments> linesAndWhatAReaderIsShown() {
        String text = WE_DIG;
        String note = comment(A_NOTE);
        List<String> overTwoLines = comment(A_NOTE, OF_TWO_LINES);
        List<String> inAFence = fence(MARKDOWN, opens(DECISION));
        List<String> inCode = List.of(Trench.THE_MARKER_IS.formatted(code(opens(DECISION))));
        List<String> inTheHeader = lines(header(Pages.ID, note), title(LADDER.title()));
        return Stream.of(
                Arguments.of(
                        "a line that is a comment is left out",
                        nugget(DECISION, text),
                        List.of(text)),
                Arguments.of(
                        "a comment within a line is left out, and the line stays",
                        List.of(text + note),
                        List.of(text)),
                Arguments.of(
                        "a comment over several lines is left out with its lines",
                        lines(BEFORE, overTwoLines, AFTER),
                        List.of(BEFORE, AFTER)),
                Arguments.of(
                        "a line that was blank before stays",
                        List.of(BEFORE, "", note, "", AFTER),
                        List.of(BEFORE, "", "", AFTER)),
                Arguments.of("a comment in a fence is an example, and stays", inAFence, inAFence),
                Arguments.of("a comment in code stays", inCode, inCode),
                Arguments.of("the header stays as it is", inTheHeader, inTheHeader));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("linesAndWhatAReaderIsShown")
    void aReaderIsShownTheLinesWithoutTheirComments(
            String rule, List<String> lines, List<String> shown) {
        assertEquals(shown, Markdown.shown(lines));
    }

    static Stream<Arguments> aFileAndItsPageAsItIsPulled() {
        String ladder = title(LADDER.title());
        String name = DECISION;
        String five = FIVE_RUNGS;
        String six = SIX_RUNGS;
        String gap = GAP;
        String end = Trench.THEN_WE_REST;
        String count = comment(A_NOTE);
        List<String> marked = lines(ladder, "", nugget(name, five), "", end);
        List<String> aNote = lines(five, comment(A_NOTE, OF_TWO_LINES), end);
        List<String> inAFence = fence(MARKDOWN, opens(name));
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
                        List.of(ladder, onOneLine(five, count)),
                        List.of(ladder, five),
                        List.of(ladder, onOneLine(five, count))),
                Arguments.of(
                        "a comment within a line that was edited stands after the new text",
                        List.of(ladder, onOneLine(five, count), "", end),
                        List.of(ladder, six, "", end),
                        List.of(ladder, six, count, "", end)),
                Arguments.of(
                        "a comment over several lines stays with its lines",
                        aNote,
                        List.of(five, end),
                        aNote),
                Arguments.of(
                        "the header of the file is no line of the page",
                        lines(header(Pages.ID, LADDER.id()), ladder, nugget(name, five)),
                        List.of(ladder, five),
                        lines(ladder, nugget(name, five))),
                Arguments.of(
                        "a comment in a fence is code the page holds, and comes once",
                        inAFence,
                        inAFence,
                        inAFence));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aFileAndItsPageAsItIsPulled")
    void aPulledPageKeepsTheCommentsOfItsFile(
            String rule, List<String> file, List<String> pulled, List<String> kept) {
        assertEquals(kept, Markdown.withTheCommentsOf(file, pulled));
    }

    static Stream<Arguments> aFileAndItsPageBothChangedSinceThePush() {
        List<String> pushed = theLadder(FIVE_RUNGS, DEEP);
        return Stream.of(
                Arguments.of(
                        "a block only the page changed is the page's",
                        pushed,
                        theLadder(FIVE_RUNGS, DEEPER),
                        theLadder(FIVE_RUNGS, DEEPER)),
                Arguments.of(
                        "a block only the file changed stays, beside the block the page changed",
                        theLadder(FOUR_RUNGS, DEEP),
                        theLadder(FIVE_RUNGS, DEEPER),
                        theLadder(FOUR_RUNGS, DEEPER)),
                Arguments.of(
                        "a block the file added stays",
                        theLadder(FIVE_RUNGS, GAP, DEEP),
                        theLadder(FIVE_RUNGS, DEEPER),
                        theLadder(FIVE_RUNGS, GAP, DEEPER)),
                Arguments.of(
                        "a block the page dropped is gone, and what the file changed stays",
                        theLadder(FOUR_RUNGS, DEEP),
                        theLadder(FIVE_RUNGS),
                        theLadder(FOUR_RUNGS)),
                Arguments.of(
                        "a block both changed to the same words stands once",
                        theLadder(SIX_RUNGS, DEEP),
                        theLadder(SIX_RUNGS, DEEP),
                        theLadder(SIX_RUNGS, DEEP)),
                Arguments.of(
                        "a block both changed stands between the marks, the file's lines first",
                        theLadder(FOUR_RUNGS, DEEP),
                        theLadder(SIX_RUNGS, DEEP),
                        theLadder(betweenTheMarks(FOUR_RUNGS, SIX_RUNGS), DEEP)));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aFileAndItsPageBothChangedSinceThePush")
    void aPulledPageIsMergedWithWhatItsFileChangedAsGitMerges(
            String rule, List<String> file, List<String> pulled, List<String> merged) {
        List<String> pushed = theLadder(FIVE_RUNGS, DEEP);

        assertEquals(merged, Markdown.merged(file, pushed, pulled, block -> null, block -> null));
    }

    @Test
    void aFileAPullLeftAMarkInIsMarkedAndOneItSettledIsNot() {
        assertTrue(Markdown.marked(theLadder(betweenTheMarks(FOUR_RUNGS, SIX_RUNGS))));
        assertFalse(Markdown.marked(theLadder(FOUR_RUNGS)));
    }
}
