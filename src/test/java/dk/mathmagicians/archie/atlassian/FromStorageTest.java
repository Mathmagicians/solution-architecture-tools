package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.Cases.BY_ITS_RULE;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.asWideAsThePage;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.heading;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.layout;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.paragraph;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.sideBySide;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.updated;
import static dk.mathmagicians.archie.atlassian.FileFixtures.fence;
import static dk.mathmagicians.archie.atlassian.FileFixtures.image;
import static dk.mathmagicians.archie.atlassian.FileFixtures.item;
import static dk.mathmagicians.archie.atlassian.FileFixtures.label;
import static dk.mathmagicians.archie.atlassian.FileFixtures.lines;
import static dk.mathmagicians.archie.atlassian.FileFixtures.quote;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.code;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.codeOf;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.list;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.macro;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.madeWide;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.ofSize;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.parameter;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.richText;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.sized;
import static dk.mathmagicians.archie.atlassian.Trench.ABOVE_GROUND;
import static dk.mathmagicians.archie.atlassian.Trench.A_HAT;
import static dk.mathmagicians.archie.atlassian.Trench.BASH;
import static dk.mathmagicians.archie.atlassian.Trench.DIG_UP;
import static dk.mathmagicians.archie.atlassian.Trench.HAT;
import static dk.mathmagicians.archie.atlassian.Trench.IN_ITS_FOLDER;
import static dk.mathmagicians.archie.atlassian.Trench.LADDER;
import static dk.mathmagicians.archie.atlassian.Trench.LG;
import static dk.mathmagicians.archie.atlassian.Trench.MAKE_CHECK;
import static dk.mathmagicians.archie.atlassian.Trench.SIZES;
import static dk.mathmagicians.archie.atlassian.Trench.SM;
import static dk.mathmagicians.archie.atlassian.Trench.WE_DIG;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dk.mathmagicians.archie.atlassian.Storage.Name;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class FromStorageTest {

    private static String pulled(String storage) {
        return FromStorage.of(
                        storage,
                        Map.of(),
                        List.of(IN_ITS_FOLDER),
                        Map.of(LADDER.title(), LADDER.file()),
                        Trench.SITE,
                        SIZES)
                .strip();
    }

    /// The Markdown a page is pulled as, a line each, without the line break that closes it.
    private static String markdown(Object... parts) {
        return FileFixtures.text(parts);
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
                        sized(hat, StorageFixtures.HALF_THE_PAGE),
                        unsized));
    }

    @Test
    void aPageInALayoutIsPulledTopToBottomWithoutTheDayOfItsFirstCell() {
        String ladder = Trench.LADDER.name();
        String command = WE_DIG;
        assertEquals(
                markdown(FileFixtures.heading(ladder), "", command, "", fence(BASH, MAKE_CHECK)),
                pulled(
                        layout(
                                asWideAsThePage(
                                        updated(ConfluenceFixtures.THAT_DAY) + heading(ladder)),
                                sideBySide(paragraph(command), codeOf(BASH, MAKE_CHECK)))));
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
                        StorageFixtures.itsWidth(),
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
        String seeTheLadder = Trench.see(Trench.LADDER.name());
        String up = Trench.DEEP;
        String theWayOut = Trench.DEEPER;
        return Stream.of(
                Arguments.of(
                        "a fold comes as the block a browser folds, its title the summary",
                        fold(seeTheLadder, paragraph(WE_DIG)),
                        folded(seeTheLadder, WE_DIG)),
                Arguments.of(
                        "the title of a fold comes with its characters as they are read",
                        fold(StorageFixtures.escaped(Trench.DIG_AND_CLIMB), paragraph(up)),
                        folded(Trench.DIG_AND_CLIMB, up)),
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
        String green = Trench.GREEN;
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

    static Stream<Arguments> anAnchorOfConfluenceAndItsPlace() {
        String anchor = StorageFixtures.ofTheEditor(StorageFixtures.anchor(Trench.THE_RUNG));
        String placed = FileFixtures.anchor(Trench.THE_RUNG);
        return Stream.of(
                Arguments.of(
                        "an anchor of a heading comes after the words of the heading",
                        heading(Trench.WHY + anchor),
                        FileFixtures.heading(Trench.WHY + placed)),
                Arguments.of(
                        "an anchor in a cell of a table comes in that cell",
                        StorageFixtures.table(
                                StorageFixtures.rowOf(
                                        StorageFixtures.cell(Name.TH, Trench.SIGN),
                                        StorageFixtures.cell(Name.TH, Trench.MEANS)),
                                StorageFixtures.rowOf(
                                        StorageFixtures.cell(Name.TD, Trench.UP + anchor),
                                        StorageFixtures.cell(Name.TD, Trench.THE_WAY_OUT))),
                        markdown(
                                FileFixtures.row(Trench.SIGN, Trench.MEANS),
                                StorageFixtures.UNDER_THE_HEAD,
                                FileFixtures.row(Trench.UP + placed, Trench.THE_WAY_OUT))),
                Arguments.of(
                        "an anchor on a line of a paragraph comes in its place",
                        paragraph(anchor + WE_DIG),
                        placed + WE_DIG));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("anAnchorOfConfluenceAndItsPlace")
    void anAnchorIsPulledAsAFileWritesOneWithoutTheIdsOfTheEditor(
            String rule, String storage, String line) {
        assertEquals(line, pulled(storage));
    }

    static Stream<Arguments> aLinkToAnAnchorOfConfluenceAndItsLine() {
        String rung = Trench.THE_RUNG;
        String words = Trench.THE_WAY_OUT;
        String stairs = Trench.STAIRS.title();
        String halfway = Trench.HALFWAY.title();
        return Stream.of(
                Arguments.of(
                        "a link to an anchor of the page itself comes with the anchor alone",
                        StorageFixtures.anchorLink(rung, words),
                        FileFixtures.link(words, FileFixtures.anchorOf("", rung))),
                Arguments.of(
                        "a link to an anchor of another page comes with the file of that page,"
                                + " without the version of the editor",
                        StorageFixtures.savedAtAVersion(
                                StorageFixtures.anchorLink(rung, LADDER.title(), words)),
                        FileFixtures.link(words, FileFixtures.anchorOf(LADDER.file(), rung))),
                Arguments.of(
                        "a link to an anchor of a page no file names comes with the title of that"
                                + " page",
                        StorageFixtures.anchorLink(rung, stairs, words),
                        FileFixtures.link(words, FileFixtures.anchorOf(stairs, rung))),
                Arguments.of(
                        "a link to an anchor of a page no file names comes with a bracket, a"
                                + " hash, a slash, and a percent of its title as an address"
                                + " writes them",
                        StorageFixtures.anchorLink(rung, halfway, words),
                        FileFixtures.link(
                                words,
                                FileFixtures.anchorOf(Markdown.asALinkNamesIt(halfway), rung))),
                Arguments.of(
                        "a link to an anchor without words of its own comes with the name of the"
                                + " anchor",
                        StorageFixtures.anchorLink(rung, ""),
                        FileFixtures.link(rung, FileFixtures.anchorOf("", rung))));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aLinkToAnAnchorOfConfluenceAndItsLine")
    void aLinkToAnAnchorIsPulledAsALinkOfAFile(String rule, String link, String line) {
        assertEquals(line, pulled(paragraph(link)));
    }

    static Stream<Arguments> whatAPageHoldsAndTheLineThatHoldsItWhole() {
        String rung = Trench.THE_RUNG;
        String words = Trench.THE_WAY_OUT;
        String stairs = Trench.STAIRS.title();
        return Stream.of(
                Arguments.of(
                        "a link to an anchor of a page no file names, the bar of its title"
                                + " included",
                        StorageFixtures.anchorLink(rung, stairs, words),
                        FileFixtures.link(words, FileFixtures.anchorOf(stairs, rung))),
                Arguments.of(
                        "an anchor",
                        StorageFixtures.ofTheEditor(StorageFixtures.anchor(rung)),
                        FileFixtures.anchor(rung)),
                Arguments.of(
                        "a link to an address, with its words",
                        StorageFixtures.link(Trench.AN_ADDRESS, words),
                        FileFixtures.link(words, Trench.AN_ADDRESS)));
    }

    /// The words before it are a rung more each time, so one of the paragraphs is as wide as a line
    /// within what the page holds.
    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("whatAPageHoldsAndTheLineThatHoldsItWhole")
    void aPullBreaksNoLineWithinWhatReadsAsOne(String rule, String held, String whole) {
        for (int rungs = 1; rungs <= 30; rungs++) {
            String before = Trench.rungs(rungs);

            String pulled = pulled(paragraph(String.join(" ", before, held, before)));

            assertTrue(pulled.lines().anyMatch(line -> line.contains(whole)), pulled);
        }
    }

    /// The marks, typed here: that a pull leaves none of them at the start of a line is what the
    /// test proves.
    @ParameterizedTest
    @ValueSource(strings = {"-", "2.", "#", ">", "|"})
    void aPullBreaksNoLineBeforeWhatOpensABlock(String mark) {
        for (int rungs = 1; rungs <= 30; rungs++) {
            String before = Trench.rungs(rungs);

            String pulled = pulled(paragraph(String.join(" ", before, mark, before)));

            assertTrue(pulled.lines().noneMatch(line -> line.startsWith(mark)), pulled);
        }
    }

    /// The letter and its entity, typed here: that the one is pulled as the other is what the test
    /// proves.
    @Test
    void aLetterConfluenceWritesAsAnEntityIsPulledAsTheLetter() {
        assertEquals(
                FileFixtures.code("Grün"),
                pulled(paragraph(StorageFixtures.inlineCode("Gr&uuml;n"))));
    }
}
