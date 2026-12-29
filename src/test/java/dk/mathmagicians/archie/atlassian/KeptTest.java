package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.Cases.BY_ITS_RULE;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.TD;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.WRITTEN_ON;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.asHeld;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.commented;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.drawing;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.drawn;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.drawnFrom;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.emptyLine;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.expand;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.headerRow;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.heading;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.paragraph;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.row;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.strong;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.table;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.updated;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.widenedFold;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.widenedTable;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.withAnId;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.written;
import static dk.mathmagicians.archie.atlassian.Trench.FLOW;
import static dk.mathmagicians.archie.atlassian.Trench.UP;
import static dk.mathmagicians.archie.atlassian.Trench.WE_DIG_A_WAY;
import static dk.mathmagicians.archie.atlassian.Trench.WHY;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class KeptTest {

    static Stream<Arguments> aPageWhatItsFileGivesAndWhatAPushWrites() {
        String why = heading(WHY);
        String up = paragraph(WE_DIG_A_WAY.formatted(UP));
        String upInBold = paragraph(WE_DIG_A_WAY.formatted(strong(UP)));
        String down = paragraph(WE_DIG_A_WAY.formatted(Trench.DOWN));
        String climb = paragraph(Trench.THEN_WE_CLIMB);
        String rest = paragraph(Trench.THEN_WE_REST);
        String signs = table(headerRow(Trench.SIGN, Trench.MEANS), row(TD, UP, Trench.THE_WAY_OUT));
        String ladder = Trench.LADDER.name();
        String commentedOn = withAnId(paragraph(WE_DIG_A_WAY.formatted(commented(UP))));
        String theirs = Trench.THEIR_DRAWING;
        String ours = FLOW.file();
        String sum = FLOW.checksum();
        String drawnAgain = drawn(ours, Trench.ANOTHER_CHECKSUM, FLOW.width(), FLOW.height());
        String before = updated(ConfluenceFixtures.THAT_DAY);
        String after = updated(Plan.DAY.format(WRITTEN_ON.plusDays(1)));
        String asItIs = asHeld(withAnId(why), withAnId(upInBold), widenedTable(signs), emptyLine());
        String dated = asHeld(before, withAnId(up));
        return Stream.of(
                Arguments.of(
                        "a page that says what its file says is as Confluence holds it, an empty"
                                + " element included",
                        asItIs,
                        why + upInBold + signs,
                        asItIs),
                Arguments.of(
                        "a changed paragraph is written, and what stands around it stays as"
                                + " Confluence holds it",
                        asHeld(withAnId(why), withAnId(down), widenedTable(signs)),
                        why + up + signs,
                        written(withAnId(why), up, widenedTable(signs))),
                Arguments.of(
                        "a fold keeps its width where a line of its body changes, and that line"
                                + " is written alone",
                        asHeld(widenedFold(expand(ladder, withAnId(up), withAnId(climb)))),
                        expand(ladder, up, rest),
                        widenedFold(expand(ladder, withAnId(up), rest))),
                Arguments.of(
                        "a comment a colleague put on words of a line stays on them where another"
                                + " line changes",
                        asHeld(commentedOn, withAnId(climb)),
                        up + rest,
                        written(commentedOn, rest)),
                Arguments.of(
                        "a comment stays on its words where the line around them changes",
                        asHeld(commentedOn),
                        paragraph(Trench.AND_THEN_WE_REST.formatted(UP)),
                        paragraph(Trench.AND_THEN_WE_REST.formatted(commented(UP)))),
                Arguments.of(
                        "a comment on words that stand twice stays on the ones it was put on",
                        asHeld(withAnId(paragraph(Trench.UP_WE_GO.formatted(commented(UP))))),
                        paragraph(Trench.UP_AND_UP_WE_GO.formatted(UP)),
                        paragraph(Trench.UP_AND_UP_WE_GO.formatted(commented(UP)))),
                Arguments.of(
                        "a comment under the day of the update stays where the day is written",
                        asHeld(before, withAnId(heading(commented(WHY))), withAnId(down)),
                        after + why + up,
                        after + heading(commented(WHY)) + up),
                Arguments.of(
                        "a comment goes with its words where the file no longer has them",
                        asHeld(commentedOn),
                        down,
                        down),
                Arguments.of(
                        "a drawing that is on the page only stays the macro Confluence holds",
                        asHeld(drawing(theirs), withAnId(down)),
                        drawn(theirs) + up,
                        written(drawing(theirs), up)),
                Arguments.of(
                        "a drawing whose file is the one the page was drawn from stays its macro",
                        asHeld(drawnFrom(ours, sum), withAnId(down)),
                        drawn(FLOW) + up,
                        written(drawnFrom(ours, sum), up)),
                Arguments.of(
                        "a drawing whose file changed is drawn again",
                        asHeld(drawnFrom(ours, sum), withAnId(up)),
                        drawnAgain + up,
                        written(drawnAgain, withAnId(up))),
                Arguments.of(
                        "the day of the update stays where nothing else changes",
                        dated,
                        after + up,
                        dated),
                Arguments.of(
                        "the day of the update is written where something else is",
                        asHeld(before, withAnId(up), down),
                        after + up + rest,
                        written(after, up, rest)));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aPageWhatItsFileGivesAndWhatAPushWrites")
    void aPushKeepsWhatThePageHoldsWhereTheFileSaysTheSame(
            String rule, String live, String rendered, String written) {
        assertEquals(written, Kept.of(live, rendered, Trench.SIZES));
    }
}
