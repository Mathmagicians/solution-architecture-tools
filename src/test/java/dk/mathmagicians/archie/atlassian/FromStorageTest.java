package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.asWideAsThePage;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.heading;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.layout;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.paragraph;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.sideBySide;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.updated;
import static dk.mathmagicians.archie.atlassian.FileFixtures.fence;
import static dk.mathmagicians.archie.atlassian.FileFixtures.file;
import static dk.mathmagicians.archie.atlassian.FileFixtures.image;
import static dk.mathmagicians.archie.atlassian.FileFixtures.item;
import static dk.mathmagicians.archie.atlassian.FileFixtures.label;
import static dk.mathmagicians.archie.atlassian.FileFixtures.lines;
import static dk.mathmagicians.archie.atlassian.FileFixtures.quote;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.code;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.list;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.macro;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.madeWide;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.ofSize;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.parameter;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.richText;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.sized;
import static dk.mathmagicians.archie.atlassian.Trench.ABOVE_GROUND;
import static dk.mathmagicians.archie.atlassian.Trench.DIG_UP;
import static dk.mathmagicians.archie.atlassian.Trench.WE_DIG;
import static org.junit.jupiter.api.Assertions.assertEquals;

import dk.mathmagicians.archie.atlassian.Storage.Name;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class FromStorageTest {

    /// a case is named by its rule, the first of its arguments
    private static final String BY_ITS_RULE = "{0}";

    /// the image: its alt text, the file Confluence holds, and the path a file names it by
    private static final String A_HAT = "A hat";

    private static final String HAT = "hat.png";
    private static final String IN_ITS_FOLDER = "drawings/" + HAT;
    private static final String SM = "sm";
    private static final String LG = "lg";
    private static final Map<String, Integer> SIZES = Map.of(SM, 48, LG, 640);
    private static final String BASH = "bash";

    private static String pulled(String storage) {
        return FromStorage.of(storage, Map.of(), List.of(IN_ITS_FOLDER), Trench.SITE, SIZES)
                .strip();
    }

    /// The Markdown a page is pulled as, a line each, without the line break that closes it.
    private static String markdown(Object... parts) {
        return String.join("\n", lines(parts));
    }

    static Stream<Arguments> anImageOfConfluenceAndItsLine() {
        String hat = ConfluenceFixtures.image(A_HAT, HAT);
        String unsized = image(A_HAT, IN_ITS_FOLDER);
        String small = image(A_HAT, ofSize(IN_ITS_FOLDER, SM));
        return Stream.of(
                Arguments.of(
                        "an image as wide as a size comes with the name of that size",
                        sized(hat, SIZES.get(SM)),
                        small),
                Arguments.of("an image without a width comes without a size", hat, unsized),
                Arguments.of(
                        "a width no size has takes the name of the nearest",
                        sized(hat, 400),
                        image(A_HAT, ofSize(IN_ITS_FOLDER, LG))),
                Arguments.of("of two sizes as near, the smaller is taken", sized(hat, 344), small),
                Arguments.of(
                        "a width that is no whole number comes without a size",
                        sized(hat, "50%"),
                        unsized));
    }

    @Test
    void aPageInALayoutIsPulledTopToBottomWithoutTheDayOfItsFirstCell() {
        String ladder = "The ladder";
        String command = "One command.";
        String check = "make check";
        assertEquals(
                markdown("## " + ladder, "", command, "", fence(BASH, check)),
                pulled(
                        layout(
                                asWideAsThePage(updated("2026-12-14") + heading(ladder)),
                                sideBySide(paragraph(command), code(BASH, file(check)) + "\n"))));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("anImageOfConfluenceAndItsLine")
    void anImageIsPulledWithTheNameOfItsSize(String rule, String image, String line) {
        assertEquals(line, pulled(paragraph(image)));
    }

    /// A fold as Confluence holds one a colleague made wide: its title, its width, and its body.
    private static String fold(String title, String... body) {
        return madeWide(
                macro(
                        Name.EXPAND,
                        parameter(Name.TITLE, title),
                        parameter("breakoutWidth", "1011"),
                        richText(body)));
    }

    /// The block a fold is pulled as: its summary, and the lines it folds.
    private static String folded(String summary, Object... folds) {
        return markdown(
                Markdown.FOLD,
                Markdown.SUMMARY.formatted(summary),
                "",
                lines(folds),
                "",
                Markdown.FOLD_END);
    }

    static Stream<Arguments> aFoldOfConfluenceAndItsBlock() {
        String seeTheLadder = "Click to see the ladder";
        String up = "Up.";
        String theWayOut = "The way out is up.";
        return Stream.of(
                Arguments.of(
                        "a fold comes as the block a browser folds, its title the summary",
                        fold(seeTheLadder, paragraph(WE_DIG)),
                        folded(seeTheLadder, WE_DIG)),
                Arguments.of(
                        "the title of a fold comes with its characters as they are read",
                        fold("Dig &amp; climb the ladder", paragraph(up)),
                        folded("Dig & climb the ladder", up)),
                Arguments.of(
                        "a code block in a fold ends itself, and the fold ends after what follows it",
                        fold(seeTheLadder, code(BASH, DIG_UP), paragraph(theWayOut))
                                + paragraph(ABOVE_GROUND),
                        markdown(
                                folded(seeTheLadder, fence(BASH, DIG_UP), "", theWayOut),
                                "",
                                ABOVE_GROUND)));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aFoldOfConfluenceAndItsBlock")
    void aFoldIsPulledAsABlockWithItsTitleAndItsBody(String rule, String storage, String block) {
        assertEquals(block, pulled(storage));
    }

    /// An info panel as Confluence holds one: what its body holds.
    private static String panel(String... body) {
        return macro(Name.INFO, richText(body));
    }

    static Stream<Arguments> anInfoPanelOfConfluenceAndItsQuote() {
        String green = "Green";
        return Stream.of(
                Arguments.of(
                        "a paragraph and a list of an info panel come as one quote",
                        panel(
                                paragraph(WE_DIG),
                                list(
                                        Name.UL,
                                        StorageFixtures.item(Trench.CUT),
                                        StorageFixtures.item(Trench.PUMP))),
                        markdown(quote(WE_DIG, "", item(Trench.CUT), item(Trench.PUMP)))),
                Arguments.of(
                        "a code block of an info panel is in the quote, and what follows the"
                                + " panel is not",
                        panel(paragraph(WE_DIG), code(BASH, DIG_UP)) + paragraph(ABOVE_GROUND),
                        markdown(quote(WE_DIG, "", fence(BASH, DIG_UP)), "", ABOVE_GROUND)),
                Arguments.of(
                        "a status label of an info panel is in the quote, and what follows the"
                                + " panel is not",
                        panel(
                                        paragraph(
                                                macro(
                                                        Name.STATUS,
                                                        parameter(Name.TITLE, Trench.DRAFT),
                                                        parameter(Name.COLOUR, green))))
                                + paragraph(ABOVE_GROUND),
                        markdown(quote(label(Trench.DRAFT, green)), "", ABOVE_GROUND)));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("anInfoPanelOfConfluenceAndItsQuote")
    void anInfoPanelIsPulledAsOneQuote(String rule, String storage, String quote) {
        assertEquals(quote, pulled(storage));
    }

    @Test
    void aLetterConfluenceWritesAsAnEntityIsPulledAsTheLetter() {
        assertEquals("`Grün`", pulled(paragraph("<code>Gr&uuml;n</code>")));
    }
}
