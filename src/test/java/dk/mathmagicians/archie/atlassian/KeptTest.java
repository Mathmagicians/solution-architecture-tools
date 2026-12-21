package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.TD;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.WRITTEN_ON;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.asHeld;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.checksum;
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
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class KeptTest {

    static Stream<Arguments> aPageWhatItsFileGivesAndWhatAPushWrites() {
        String why = heading("Why");
        String up = paragraph("We dig up.");
        String upInBold = paragraph("We dig " + strong("up") + ".");
        String down = paragraph("We dig down.");
        String climb = paragraph("Then we climb.");
        String rest = paragraph("Then we rest.");
        String signs = table(headerRow("Sign", "Means"), row(TD, "up", "the way out"));
        String ladder = "The ladder";
        String commentedOn = withAnId(paragraph("We dig " + commented("up") + "."));
        String theirs = "The ladder-17.drawio";
        String ours = "ladder.drawio";
        String sum = checksum("drawn");
        String drawnAgain = drawn(ours, checksum("drawn again"), "102", "52");
        String before = updated(Plan.DAY.format(WRITTEN_ON));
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
                        "<p local-id=\"a1\">We dig <ac:inline-comment-marker ac:ref=\"c-1\">up"
                                + "</ac:inline-comment-marker>.</p>",
                        "<p>We dig up, and then we rest.</p>\n",
                        "<p>We dig <ac:inline-comment-marker ac:ref=\"c-1\">up"
                                + "</ac:inline-comment-marker>, and then we rest.</p>\n"),
                Arguments.of(
                        "a comment on words that stand twice stays on the ones it was put on",
                        "<p local-id=\"a1\">Up we dig, <ac:inline-comment-marker ac:ref=\"c-1\">"
                                + "up</ac:inline-comment-marker> we go.</p>",
                        "<p>Up we dig, up and up we go.</p>\n",
                        "<p>Up we dig, <ac:inline-comment-marker ac:ref=\"c-1\">up"
                                + "</ac:inline-comment-marker> and up we go.</p>\n"),
                Arguments.of(
                        "a comment under the day of the update stays where the day is written",
                        "<p>Updated: 01-12-2026</p><h2 local-id=\"h1\">"
                                + "<ac:inline-comment-marker ac:ref=\"c-1\">Why</ac:inline-comment-marker>"
                                + "</h2><p local-id=\"a1\">Down.</p>",
                        "<p>Updated: 16-12-2026</p>\n<h2>Why</h2>\n<p>Up.</p>\n",
                        "<p>Updated: 16-12-2026</p>\n<h2><ac:inline-comment-marker ac:ref=\"c-1\">"
                                + "Why</ac:inline-comment-marker></h2>\n<p>Up.</p>\n"),
                Arguments.of(
                        "a comment goes with its words where the file no longer has them",
                        "<p local-id=\"a1\">We dig <ac:inline-comment-marker ac:ref=\"c-1\">up"
                                + "</ac:inline-comment-marker>.</p>",
                        "<p>We dig down.</p>\n",
                        "<p>We dig down.</p>\n"),
                Arguments.of(
                        "a drawing that is on the page only stays the macro Confluence holds",
                        asHeld(drawing(theirs), withAnId(down)),
                        drawn(theirs) + up,
                        written(drawing(theirs), up)),
                Arguments.of(
                        "a drawing whose file is the one the page was drawn from stays its macro",
                        asHeld(drawnFrom(ours, sum), withAnId(down)),
                        drawn(ours, sum, "102", "52") + up,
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

    @ParameterizedTest(name = "{0}")
    @MethodSource("aPageWhatItsFileGivesAndWhatAPushWrites")
    void aPushKeepsWhatThePageHoldsWhereTheFileSaysTheSame(
            String rule, String live, String rendered, String written) {
        assertEquals(written, Kept.of(live, rendered, Trench.SIZES));
    }
}
