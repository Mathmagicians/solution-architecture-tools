package dk.mathmagicians.archie.atlassian;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class FromStorageTest {

    private static final String IMAGE =
            "<p><ac:image ac:alt=\"A hat\"%s><ri:attachment ri:filename=\"hat.png\"/></ac:image></p>";
    private static final Map<String, Integer> SIZES = Map.of("sm", 48, "lg", 640);

    private static String pulled(String storage) {
        return FromStorage.of(
                        storage,
                        Map.of(),
                        List.of("drawings/hat.png"),
                        "https://trench.example",
                        SIZES)
                .strip();
    }

    static Stream<Arguments> anImageOfConfluenceAndItsLine() {
        return Stream.of(
                Arguments.of(
                        "an image as wide as a size comes with the name of that size",
                        " ac:width=\"48\"",
                        "![A hat](drawings/hat.png \"sm\")"),
                Arguments.of(
                        "an image without a width comes without a size",
                        "",
                        "![A hat](drawings/hat.png)"),
                Arguments.of(
                        "a width no size has takes the name of the nearest",
                        " ac:width=\"400\"",
                        "![A hat](drawings/hat.png \"lg\")"),
                Arguments.of(
                        "of two sizes as near, the smaller is taken",
                        " ac:width=\"344\"",
                        "![A hat](drawings/hat.png \"sm\")"),
                Arguments.of(
                        "a width that is no whole number comes without a size",
                        " ac:width=\"50%\"",
                        "![A hat](drawings/hat.png)"));
    }

    @Test
    void aPageInALayoutIsPulledTopToBottomWithoutTheDayOfItsFirstCell() {
        assertEquals(
                "## The ladder\n\nOne command.\n\n```bash\nmake check\n```",
                pulled(
                        "<ac:layout>\n<ac:layout-section ac:type=\"single\"><ac:layout-cell>\n"
                                + "<p>Updated: 2026-12-14</p>\n<h2>The ladder</h2>\n"
                                + "</ac:layout-cell></ac:layout-section>\n"
                                + "<ac:layout-section ac:type=\"two_equal\"><ac:layout-cell>\n"
                                + "<p>One command.</p>\n</ac:layout-cell><ac:layout-cell>\n"
                                + "<ac:structured-macro ac:name=\"code\"><ac:parameter"
                                + " ac:name=\"language\">bash</ac:parameter><ac:plain-text-body>"
                                + "<![CDATA[make check\n]]></ac:plain-text-body>"
                                + "</ac:structured-macro>\n</ac:layout-cell></ac:layout-section>\n"
                                + "</ac:layout>\n"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("anImageOfConfluenceAndItsLine")
    void anImageIsPulledWithTheNameOfItsSize(String rule, String width, String line) {
        assertEquals(line, pulled(IMAGE.formatted(width)));
    }

    private static final String FOLD =
            "<ac:structured-macro ac:name=\"expand\" ac:schema-version=\"1\" data-layout=\"wide\">"
                    + "<ac:parameter ac:name=\"title\">Click to see the ladder</ac:parameter>"
                    + "<ac:parameter ac:name=\"breakoutWidth\">1011</ac:parameter>"
                    + "<ac:rich-text-body>%s</ac:rich-text-body></ac:structured-macro>";
    private static final String CODE =
            "<ac:structured-macro ac:name=\"code\"><ac:parameter ac:name=\"language\">bash"
                    + "</ac:parameter><ac:plain-text-body><![CDATA[dig up]]></ac:plain-text-body>"
                    + "</ac:structured-macro>";

    static Stream<Arguments> aFoldOfConfluenceAndItsBlock() {
        return Stream.of(
                Arguments.of(
                        "a fold comes as the block a browser folds, its title the summary",
                        FOLD.formatted("<p>We dig upwards.</p>"),
                        """
                        <details>
                        <summary>Click to see the ladder</summary>

                        We dig upwards.

                        </details>"""),
                Arguments.of(
                        "the title of a fold comes with its characters as they are read",
                        FOLD.formatted("<p>Up.</p>").replace("Click to see", "Dig &amp; climb"),
                        """
                        <details>
                        <summary>Dig & climb the ladder</summary>

                        Up.

                        </details>"""),
                Arguments.of(
                        "a code block in a fold ends itself, and the fold ends after what follows it",
                        FOLD.formatted(CODE + "<p>The way out is up.</p>") + "<p>Above ground.</p>",
                        """
                        <details>
                        <summary>Click to see the ladder</summary>

                        ```bash
                        dig up
                        ```

                        The way out is up.

                        </details>

                        Above ground."""));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("aFoldOfConfluenceAndItsBlock")
    void aFoldIsPulledAsABlockWithItsTitleAndItsBody(String rule, String storage, String block) {
        assertEquals(block, pulled(storage));
    }
}
