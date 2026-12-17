package dk.mathmagicians.archie.atlassian;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class KeptTest {

    private static final String HEADING = "<h2 local-id=\"a1\">Why</h2>";
    private static final String TABLE =
            "<table data-layout=\"wide\"><colgroup><col style=\"width: 90px;\" /></colgroup>"
                    + "<tbody><tr><th>Sign</th></tr><tr><td>up</td></tr></tbody></table>";
    private static final String FOLD =
            "<ac:structured-macro ac:name=\"expand\" ac:schema-version=\"1\" data-layout=\"wide\""
                    + " ac:macro-id=\"m1\"><ac:parameter ac:name=\"title\">The ladder"
                    + "</ac:parameter><ac:parameter ac:name=\"breakoutWidth\">1011</ac:parameter>"
                    + "<ac:rich-text-body>";
    private static final String FOLD_END = "</ac:rich-text-body></ac:structured-macro>";

    /// the macro of draw.io as a page holds it, with the name of its drawing and its id
    private static final String NODE =
            "<ac:adf-node type=\"extension\"><ac:adf-attribute key=\"parameters\">"
                    + "<ac:adf-parameter key=\"guest-params\"><ac:adf-parameter"
                    + " key=\"diagram-name\">%1$s</ac:adf-parameter></ac:adf-parameter>"
                    + "<ac:adf-parameter key=\"local-id\">%2$s</ac:adf-parameter>"
                    + "</ac:adf-attribute></ac:adf-node>";

    private static final String DRAWING =
            "<ac:adf-extension>"
                    + NODE
                    + "<ac:adf-fallback>"
                    + NODE
                    + "</ac:adf-fallback></ac:adf-extension>";

    private static final String OF_A_COLLEAGUE =
            DRAWING.formatted("The ladder-17.drawio", "5f0c-of-a-colleague");
    private static final String OF_OUR_FILE =
            DRAWING.formatted("ladder.drawio", Push.drawnFrom("1219131554") + "000000000001");

    static Stream<Arguments> aPageWhatItsFileGivesAndWhatAPushWrites() {
        return Stream.of(
                Arguments.of(
                        "a page that says what its file says is as Confluence holds it, an empty"
                                + " element included",
                        HEADING
                                + "<p local-id=\"b2\">We dig <strong>up</strong>.</p>"
                                + TABLE
                                + "<p local-id=\"c3\" />",
                        "<h2>Why</h2>\n<p>We dig <strong>up</strong>.</p>\n<table><tbody>\n"
                                + "<tr><th>Sign</th></tr>\n<tr><td>up</td></tr>\n"
                                + "</tbody></table>\n",
                        HEADING
                                + "<p local-id=\"b2\">We dig <strong>up</strong>.</p>"
                                + TABLE
                                + "<p local-id=\"c3\" />"),
                Arguments.of(
                        "a changed paragraph is written, and what stands around it stays as"
                                + " Confluence holds it",
                        HEADING + "<p local-id=\"b2\">We dig down.</p>" + TABLE,
                        "<h2>Why</h2>\n<p>We dig up.</p>\n<table><tbody>\n"
                                + "<tr><th>Sign</th></tr>\n<tr><td>up</td></tr>\n"
                                + "</tbody></table>\n",
                        HEADING + "\n<p>We dig up.</p>\n" + TABLE + "\n"),
                Arguments.of(
                        "a fold keeps its width where a line of its body changes, and that line"
                                + " is written alone",
                        FOLD
                                + "<p local-id=\"a1\">We dig up.</p><p local-id=\"b2\">Then we"
                                + " climb.</p>"
                                + FOLD_END,
                        "<ac:structured-macro ac:name=\"expand\"><ac:parameter"
                                + " ac:name=\"title\">The ladder</ac:parameter>"
                                + "<ac:rich-text-body>\n<p>We dig up.</p>\n<p>Then we rest.</p>\n"
                                + FOLD_END
                                + "\n",
                        FOLD
                                + "\n<p local-id=\"a1\">We dig up.</p>\n<p>Then we rest.</p>\n"
                                + FOLD_END
                                + "\n"),
                Arguments.of(
                        "a comment a colleague put on words of a line stays on them where another"
                                + " line changes",
                        "<p local-id=\"a1\">We dig <ac:inline-comment-marker ac:ref=\"c-1\">up"
                                + "</ac:inline-comment-marker>.</p><p local-id=\"b2\">Then we"
                                + " climb.</p>",
                        "<p>We dig up.</p>\n<p>Then we rest.</p>\n",
                        "<p local-id=\"a1\">We dig <ac:inline-comment-marker ac:ref=\"c-1\">up"
                                + "</ac:inline-comment-marker>.</p>\n<p>Then we rest.</p>\n"),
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
                        OF_A_COLLEAGUE + "<p local-id=\"a1\">Down.</p>",
                        "@@DRAWIO@@\tThe ladder-17.drawio\n<p>Up.</p>\n",
                        OF_A_COLLEAGUE + "\n<p>Up.</p>\n"),
                Arguments.of(
                        "a drawing whose file is the one the page was drawn from stays its macro",
                        OF_OUR_FILE + "<p local-id=\"a1\">Down.</p>",
                        "@@DRAWIO@@\tladder.drawio\t1219131554\t102\t52\n<p>Up.</p>\n",
                        OF_OUR_FILE + "\n<p>Up.</p>\n"),
                Arguments.of(
                        "a drawing whose file changed is drawn again",
                        OF_OUR_FILE + "<p local-id=\"a1\">Up.</p>",
                        "@@DRAWIO@@\tladder.drawio\t7\t102\t52\n<p>Up.</p>\n",
                        "@@DRAWIO@@\tladder.drawio\t7\t102\t52\n<p local-id=\"a1\">Up.</p>\n"),
                Arguments.of(
                        "the day of the update stays where nothing else changes",
                        "<p>Updated: 01-12-2026</p><p local-id=\"a1\">Up.</p>",
                        "<p>Updated: 16-12-2026</p>\n<p>Up.</p>\n",
                        "<p>Updated: 01-12-2026</p><p local-id=\"a1\">Up.</p>"),
                Arguments.of(
                        "the day of the update is written where something else is",
                        "<p>Updated: 01-12-2026</p><p local-id=\"a1\">Up.</p><p>Down.</p>",
                        "<p>Updated: 16-12-2026</p>\n<p>Up.</p>\n<p>Sideways.</p>\n",
                        "<p>Updated: 16-12-2026</p>\n<p>Up.</p>\n<p>Sideways.</p>\n"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("aPageWhatItsFileGivesAndWhatAPushWrites")
    void aPushKeepsWhatThePageHoldsWhereTheFileSaysTheSame(
            String rule, String live, String rendered, String written) {
        assertEquals(written, Kept.of(live, rendered, Map.of()));
    }
}
