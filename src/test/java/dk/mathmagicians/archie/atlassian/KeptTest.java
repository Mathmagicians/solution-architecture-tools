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
import static dk.mathmagicians.archie.atlassian.StorageFixtures.anchor;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.anchorLink;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.codeOf;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.ofTheEditor;
import static dk.mathmagicians.archie.atlassian.Trench.FLOW;
import static dk.mathmagicians.archie.atlassian.Trench.THE_RUNG;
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
        String thatDay = ConfluenceFixtures.THAT_DAY;
        String theDayAfter = Plan.DAY.format(WRITTEN_ON.plusDays(1));
        String before = updated(thatDay);
        String after = updated(theDayAfter);
        String sign = row(TD, Trench.SIGN, Trench.MEANS);
        String asItIs = asHeld(withAnId(why), withAnId(upInBold), widenedTable(signs), emptyLine());
        String dated = asHeld(before, withAnId(up));
        String rung = ofTheEditor(anchor(THE_RUNG));
        String step = ofTheEditor(anchor(UP));
        String whyWithItsRung = withAnId(heading(WHY + rung));
        String upToTheRung = withAnId(paragraph(WE_DIG_A_WAY.formatted(anchorLink(THE_RUNG, UP))));
        String upToAnAddress =
                paragraph(WE_DIG_A_WAY.formatted(StorageFixtures.link(Trench.AN_ADDRESS, UP)));
        String upToTheRungOfTheLadder =
                withAnId(
                        paragraph(
                                WE_DIG_A_WAY.formatted(
                                        anchorLink(THE_RUNG, Trench.LADDER.title(), UP))));
        return Stream.of(
                Arguments.of(
                        "an anchor of a heading stays where its file holds none and another line"
                                + " changes",
                        asHeld(whyWithItsRung, withAnId(down)),
                        why + up,
                        written(whyWithItsRung, up)),
                Arguments.of(
                        "an anchor on a line of its own stays where its file holds none",
                        asHeld(paragraph(rung), withAnId(why), withAnId(down)),
                        why + up,
                        written(paragraph(rung), withAnId(why), up)),
                Arguments.of(
                        "a link to an anchor stays where its file holds the words of it and"
                                + " another line changes",
                        asHeld(upToTheRung, withAnId(climb)),
                        up + rest,
                        written(upToTheRung, rest)),
                Arguments.of(
                        "a link to an anchor of another page stays on its one word where another"
                                + " line changes",
                        asHeld(upToTheRungOfTheLadder, withAnId(climb)),
                        up + rest,
                        written(upToTheRungOfTheLadder, rest)),
                Arguments.of(
                        "an anchor the file places in a heading is written",
                        asHeld(withAnId(why), withAnId(up)),
                        heading(WHY + anchor(THE_RUNG)) + up,
                        written(heading(WHY + anchor(THE_RUNG)), withAnId(up))),
                Arguments.of(
                        "an anchor its file holds none of stays in the heading written in its"
                                + " place, after its words",
                        asHeld(whyWithItsRung, withAnId(up)),
                        heading(Trench.WHY_UPWARDS) + up,
                        written(heading(Trench.WHY_UPWARDS + rung), withAnId(up))),
                Arguments.of(
                        "an anchor in a cell stays after its words where another cell changes",
                        asHeld(table(row(TD, UP + rung, Trench.THE_WAY_OUT))),
                        table(row(TD, UP, Trench.DOWN)),
                        table(row(TD, UP + rung, Trench.DOWN))),
                Arguments.of(
                        "a link to an anchor stays on its words where the line around them"
                                + " changes",
                        asHeld(upToTheRung),
                        paragraph(Trench.AND_THEN_WE_REST.formatted(UP)),
                        paragraph(Trench.AND_THEN_WE_REST.formatted(anchorLink(THE_RUNG, UP)))),
                Arguments.of(
                        "a link to an anchor the file holds is written once where its line"
                                + " changes",
                        asHeld(upToTheRung),
                        paragraph(Trench.AND_THEN_WE_REST.formatted(anchorLink(THE_RUNG, UP))),
                        paragraph(Trench.AND_THEN_WE_REST.formatted(anchorLink(THE_RUNG, UP)))),
                Arguments.of(
                        "a link to an anchor gives way to the link its file writes on its words",
                        asHeld(upToTheRung),
                        upToAnAddress,
                        upToAnAddress),
                Arguments.of(
                        "an anchor on a line of its own stays above the code written under it",
                        asHeld(paragraph(rung), codeOf(Trench.BASH, UP)),
                        codeOf(Trench.BASH, Trench.DOWN),
                        written(paragraph(rung), codeOf(Trench.BASH, Trench.DOWN))),
                Arguments.of(
                        "two anchors stay each in the heading written in its place",
                        asHeld(whyWithItsRung, withAnId(heading(Trench.SIGN + step))),
                        heading(Trench.WHY_UPWARDS) + heading(Trench.MEANS),
                        written(heading(Trench.WHY_UPWARDS + rung), heading(Trench.MEANS + step))),
                Arguments.of(
                        "an anchor in a cell stays in its cell where the words of that cell"
                                + " change",
                        asHeld(table(row(TD, UP + rung, Trench.THE_WAY_OUT))),
                        table(row(TD, Trench.DOWN, Trench.THE_WAY_OUT)),
                        table(row(TD, Trench.DOWN + rung, Trench.THE_WAY_OUT))),
                Arguments.of(
                        "an anchor that opens a line stays before the words written in its place",
                        asHeld(withAnId(paragraph(rung + WE_DIG_A_WAY.formatted(UP)))),
                        down,
                        paragraph(rung + WE_DIG_A_WAY.formatted(Trench.DOWN))),
                Arguments.of(
                        "an anchor on a line of its own stays above the table the day is written"
                                + " into",
                        asHeld(paragraph(rung), table(sign, updated(TD, thatDay)), withAnId(down)),
                        table(sign, updated(TD, theDayAfter)) + up,
                        written(paragraph(rung), table(sign, updated(TD, theDayAfter)), up)),
                Arguments.of(
                        "an anchor goes with its heading where the file has nothing in its place",
                        asHeld(whyWithItsRung, withAnId(up)),
                        up,
                        written(withAnId(up))),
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
