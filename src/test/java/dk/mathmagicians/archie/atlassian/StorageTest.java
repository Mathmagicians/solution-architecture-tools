package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.Cases.BY_ITS_RULE;
import static dk.mathmagicians.archie.Gnomes.ARCHIE;
import static dk.mathmagicians.archie.Gnomes.ARCHIES_ACCOUNT;
import static dk.mathmagicians.archie.NuggetFixtures.nugget;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.asWideAsThePage;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.checksum;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.drawn;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.heading;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.layout;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.mention;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.paragraph;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.sideBySide;
import static dk.mathmagicians.archie.atlassian.FileFixtures.bold;
import static dk.mathmagicians.archie.atlassian.FileFixtures.comment;
import static dk.mathmagicians.archie.atlassian.FileFixtures.drawio;
import static dk.mathmagicians.archie.atlassian.FileFixtures.emptyRow;
import static dk.mathmagicians.archie.atlassian.FileFixtures.fence;
import static dk.mathmagicians.archie.atlassian.FileFixtures.file;
import static dk.mathmagicians.archie.atlassian.FileFixtures.header;
import static dk.mathmagicians.archie.atlassian.FileFixtures.image;
import static dk.mathmagicians.archie.atlassian.FileFixtures.inBrackets;
import static dk.mathmagicians.archie.atlassian.FileFixtures.label;
import static dk.mathmagicians.archie.atlassian.FileFixtures.md;
import static dk.mathmagicians.archie.atlassian.FileFixtures.nested;
import static dk.mathmagicians.archie.atlassian.FileFixtures.people;
import static dk.mathmagicians.archie.atlassian.FileFixtures.quote;
import static dk.mathmagicians.archie.atlassian.FileFixtures.row;
import static dk.mathmagicians.archie.atlassian.FileFixtures.title;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.BURROW;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.CODE;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.DRAWING;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.FENCE;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.IN_COLUMNS;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.JIRA_SERVER;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.PAGE;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.SHAPE;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.THE_BURROW;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.TITLE;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.UNDER_THE_HEAD;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.cell;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.code;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.codeOf;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.imageAt;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.item;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.link;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.list;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.macro;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.ofSize;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.opens;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.pageLink;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.parameter;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.plainText;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.richText;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.rowOf;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.sized;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.smartLink;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.table;
import static dk.mathmagicians.archie.atlassian.Trench.ABOVE_GROUND;
import static dk.mathmagicians.archie.atlassian.Trench.A_HAT;
import static dk.mathmagicians.archie.atlassian.Trench.BASH;
import static dk.mathmagicians.archie.atlassian.Trench.DIG_UP;
import static dk.mathmagicians.archie.atlassian.Trench.HAT;
import static dk.mathmagicians.archie.atlassian.Trench.LG;
import static dk.mathmagicians.archie.atlassian.Trench.NO_HAT;
import static dk.mathmagicians.archie.atlassian.Trench.PNG;
import static dk.mathmagicians.archie.atlassian.Trench.SIZES;
import static dk.mathmagicians.archie.atlassian.Trench.SM;
import static dk.mathmagicians.archie.atlassian.Trench.WE_DIG;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dk.mathmagicians.archie.Burrow;
import dk.mathmagicians.archie.Gnomes;
import dk.mathmagicians.archie.Refused;
import dk.mathmagicians.archie.atlassian.Storage.Name;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class StorageTest {

    @TempDir Path pages;

    @BeforeEach
    void thePagesOfArchie() throws IOException {
        Files.writeString(pages.resolve(People.FILE), people(ARCHIE, ARCHIES_ACCOUNT));
        Files.writeString(pages.resolve(md(Gnomes.BURROW)), file(title(THE_BURROW)));
        Files.writeString(pages.resolve(HAT), PNG);
    }

    private String rendered(String markdown) throws IOException {
        return rendered("", markdown);
    }

    /// The page of the Markdown, under the header, which is empty or closes with its line `---`.
    private String rendered(String header, String markdown) throws IOException {
        Path file = pages.resolve(PAGE);
        Files.writeString(file, header + TITLE + markdown);
        return new Storage(pages, pages.resolve(People.FILE), JIRA_SERVER, null, SIZES)
                .render(file);
    }

    /// A fold as a page gets it: the macro and its title open on a line, and its lines follow.
    private static String fold(String title, String lines) {
        return macro(Name.EXPAND, title, richText("\n" + lines)) + "\n";
    }

    /// Two that a line names, with the word between them.
    private static String both(String one, String other) {
        return "%s and %s".formatted(one, other);
    }

    /// The sentence that names a page.
    private static String see(String page) {
        return "See " + page + ".";
    }

    /// The line of a file that shows the hat, with the title that names its size.
    private static String theHat(String size) {
        return image(A_HAT, ofSize(HAT, size));
    }

    /// The hat as a page shows it, as wide as the size of the name is.
    private static String theHatShown(String size) {
        return sized(ConfluenceFixtures.image(A_HAT, HAT), SIZES.get(size));
    }

    static Stream<Arguments> aPageInColumnsAndItsLayout() {
        return Stream.of(
                Arguments.of(
                        "what stands before a code block is the left column, and the code the right",
                        file(
                                        FileFixtures.heading("The ladder"),
                                        "",
                                        "One command.",
                                        "",
                                        FileFixtures.item("for all"),
                                        "")
                                + FENCE,
                        asWideAsThePage(heading("The ladder"))
                                + sideBySide(
                                        paragraph("One command.") + list(Name.UL, item("for all")),
                                        CODE)),
                Arguments.of(
                        "what no code block follows is as wide as the page",
                        file("Before.", "")
                                + FENCE
                                + file(
                                        "",
                                        "After.",
                                        "",
                                        FileFixtures.heading("No code"),
                                        "",
                                        "Text."),
                        sideBySide(paragraph("Before."), CODE)
                                + asWideAsThePage(
                                        paragraph("After.")
                                                + heading("No code")
                                                + paragraph("Text."))),
                Arguments.of(
                        "code blocks that follow each other are the right column together",
                        file("Two.", "") + FENCE + file("") + FENCE,
                        sideBySide(paragraph("Two."), CODE + CODE)),
                Arguments.of(
                        "a code block right under a heading is as wide as the page",
                        file(FileFixtures.heading("Run"), "")
                                + FENCE
                                + file("", "Then.", "")
                                + FENCE,
                        asWideAsThePage(heading("Run") + CODE)
                                + sideBySide(paragraph("Then."), CODE)));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aPageInColumnsAndItsLayout")
    void aPageWhoseHeaderAsksForColumnsIsALayout(String rule, String markdown, String sections)
            throws IOException {
        assertEquals(layout(sections), rendered(IN_COLUMNS, markdown));
    }

    @Test
    void aPageThatAsksForColumnsAndHasNoCodeBlockIsWrittenWithoutALayout() throws IOException {
        String text = "Text.";
        assertEquals(paragraph(text), rendered(IN_COLUMNS, file(text)));
    }

    @Test
    void anotherWordForTheColumnsIsRefusedWithTheWordThereIs() {
        String word = "left";
        Refused refused =
                assertThrows(
                        Refused.class, () -> rendered(file(header(Pages.COLUMNS, word)), FENCE));
        assertEquals(
                Storage.NO_COLUMNS.formatted(
                        pages.resolve(PAGE), Pages.COLUMNS, word, Storage.CODE_RIGHT),
                refused.getMessage());
    }

    static Stream<Arguments> aPageAndItsStorageFormat() {
        String sign = "Sign";
        String thePage = "The page";
        String same = "is the same";
        String status = "Status";
        String nobody = "@Nobody.Here";
        String issue = "https://gnomes.atlassian.net/browse/GN-1";
        String elsewhere = "https://example.org";
        String there = "there";
        String done = "Done";
        String green = "Green";
        String json = "json";
        String object = "{}";
        String address = "https://example.org/hat.png";
        String cut = "cut a rung";
        String pump = "pump the water";
        return Stream.of(
                Arguments.of(
                        "the title line is no part of the page",
                        file("Hello & welcome"),
                        paragraph("Hello &amp; welcome")),
                Arguments.of(
                        "the markers of a nugget are no text of the page",
                        file(nugget(Burrow.DECISION, WE_DIG)),
                        paragraph(WE_DIG)),
                Arguments.of(
                        "a heading, a paragraph, and a list are written",
                        file(
                                FileFixtures.heading("Why"),
                                "",
                                "One line",
                                "and %s and %s".formatted(bold("bold"), FileFixtures.code("a < b")),
                                "",
                                FileFixtures.item("first"),
                                nested("nested")),
                        heading("Why")
                                + paragraph(
                                        "One line and <strong>bold</strong> and"
                                                + " <code>a &lt; b</code>")
                                + list(Name.UL, item("first", list(Name.UL, item("nested"))))),
                Arguments.of(
                        "a table has a header row, and a pipe a cell escapes",
                        file(row(sign, thePage), UNDER_THE_HEAD, row("a\\|b", same)),
                        table(
                                rowOf(cell(Name.TH, sign), cell(Name.TH, thePage)),
                                rowOf(cell(Name.TD, "a|b"), cell(Name.TD, same)))),
                Arguments.of(
                        "a table with an empty header row has a header column",
                        file(emptyRow(2), UNDER_THE_HEAD, row(status, Trench.DRAFT)),
                        table(rowOf(cell(Name.TH, status), cell(Name.TD, Trench.DRAFT)))),
                Arguments.of(
                        "a quote is an info panel",
                        file(quote("Read this", "first")),
                        macro(Name.INFO, richText(paragraph("Read this first").strip())) + "\n"),
                Arguments.of(
                        "a quote over an empty line is one info panel, with its paragraphs and"
                                + " its list",
                        file(quote(WE_DIG, "", FileFixtures.item(cut), FileFixtures.item(pump))),
                        macro(
                                        Name.INFO,
                                        richText(
                                                paragraph(WE_DIG),
                                                list(Name.UL, item(cut), item(pump)).strip()))
                                + "\n"),
                Arguments.of(
                        "a code block in a quote is in the info panel",
                        file(quote(WE_DIG, "", fence(BASH, DIG_UP))),
                        macro(Name.INFO, richText(paragraph(WE_DIG), code(BASH, file(DIG_UP))))
                                + "\n"),
                Arguments.of(
                        "a fold is the expand macro, its summary the title and its lines the body",
                        file(
                                Markdown.FOLD,
                                Markdown.SUMMARY.formatted("Dig & climb"),
                                "",
                                WE_DIG,
                                "",
                                fence(BASH, DIG_UP),
                                "",
                                Markdown.FOLD_END,
                                "",
                                ABOVE_GROUND),
                        fold(
                                        parameter(Name.TITLE, "Dig &amp; climb"),
                                        paragraph(WE_DIG) + codeOf(BASH, DIG_UP))
                                + paragraph(ABOVE_GROUND)),
                Arguments.of(
                        "a fold without a summary has no title",
                        file(Markdown.FOLD, "", WE_DIG, "", Markdown.FOLD_END),
                        fold("", paragraph(WE_DIG))),
                Arguments.of(
                        "the lines of a fold in a fence are code",
                        file(fence("html", Markdown.FOLD, Markdown.FOLD_END)),
                        macro(Name.CODE, plainText(file(Markdown.FOLD, Markdown.FOLD_END))) + "\n"),
                Arguments.of(
                        "a person the people name is mentioned, and another stays text",
                        file(both(ARCHIE, nobody)),
                        paragraph(both(mention(ARCHIES_ACCOUNT), nobody))),
                Arguments.of(
                        "a page named in the text is a link to it, and in a heading stays text",
                        file(FileFixtures.heading(BURROW), "", see(BURROW)),
                        heading(BURROW) + paragraph(see(pageLink(THE_BURROW, BURROW)))),
                Arguments.of(
                        "a link to Jira is a smart link, and another keeps its label",
                        file(
                                FileFixtures.link("GN-1", issue)
                                        + " "
                                        + FileFixtures.link(there, elsewhere)),
                        paragraph(smartLink(issue) + " " + link(elsewhere, there))),
                Arguments.of(
                        "a status is a label with its colour",
                        file(label(done, green)),
                        paragraph(
                                macro(
                                        Name.STATUS,
                                        parameter(Name.TITLE, done),
                                        parameter(Name.COLOUR, green)))),
                Arguments.of("a fence is a code macro with its language", FENCE, CODE),
                Arguments.of(
                        "a fence of JSON keeps its language, as a page of Confluence has it",
                        file(fence(json, object)),
                        codeOf(json, object)),
                Arguments.of(
                        "an image is shown from its attachment",
                        file(image(A_HAT, HAT)),
                        paragraph(ConfluenceFixtures.image(A_HAT, HAT))),
                Arguments.of(
                        "an image that names its size is as wide as the settings say, and no"
                                + " height is written",
                        file(theHat(SM)),
                        paragraph(theHatShown(SM))),
                Arguments.of(
                        "one file is shown at two sizes on a page",
                        file(both(theHat(SM), theHat(LG))),
                        paragraph(both(theHatShown(SM), theHatShown(LG)))),
                Arguments.of(
                        "an image named by its URL takes a size the same way",
                        file(image(A_HAT, ofSize(address, LG))),
                        paragraph(sized(imageAt(A_HAT, address), SIZES.get(LG)))));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aPageAndItsStorageFormat")
    void aPageIsRenderedAsStorageFormat(String rule, String markdown, String storage)
            throws IOException {
        assertEquals(storage, rendered(markdown));
    }

    static Stream<Arguments> aPageAndAMacroItHolds() {
        String jql = "project = GN";
        String issues = file(Storage.FENCE_OF_JIRA, jql, Markdown.FENCE);
        return Stream.of(
                Arguments.of(
                        "the heading Pages lists the children",
                        file(FileFixtures.heading("Pages")),
                        opens(Name.CHILDREN)),
                Arguments.of(
                        "a jira fence asks the server of the settings",
                        issues,
                        parameter(Name.SERVER_ID, JIRA_SERVER)),
                Arguments.of(
                        "a jira fence shows the issues of its query",
                        issues,
                        parameter(Name.JQL, jql)));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aPageAndAMacroItHolds")
    void aPageHoldsTheMacroOfWhatItAsksFor(String rule, String markdown, String macro)
            throws IOException {
        String page = rendered(markdown);

        assertTrue(page.contains(macro), page);
    }

    @Test
    void anImageThatIsNoFileIsRefused() {
        Refused refused = assertThrows(Refused.class, () -> rendered(file(image(A_HAT, NO_HAT))));
        assertEquals(Storage.NO_IMAGE.formatted(pages.resolve(PAGE), NO_HAT), refused.getMessage());
    }

    @Test
    void anImageInACommentIsNoImageOfThePage() {
        assertEquals(
                List.of(HAT),
                Storage.namedImages(List.of(comment(image("No hat", NO_HAT)), image(A_HAT, HAT))));
    }

    @ParameterizedTest
    @ValueSource(strings = {BURROW, THE_BURROW})
    void aPageNamedInBracketsByItsWholeTitleOrItsLastPartIsALinkNamedByTheLastPart(String named)
            throws IOException {
        assertEquals(
                paragraph(see(pageLink(THE_BURROW, BURROW))),
                rendered(file(see(inBrackets(named)))));
    }

    @Test
    void anImageInACellOfATableIsShownAtItsSize() throws IOException {
        String word = " Hat";
        String page =
                rendered(
                        file(row("Term", "Means"), UNDER_THE_HEAD, row(theHat(SM) + word, "worn")));

        assertTrue(page.contains(cell(Name.TD, theHatShown(SM) + word)), page);
    }

    @Test
    void aTitleThatIsNoNameOfASizeIsRefusedWithTheSizesThereAre() {
        String width = "48";
        String sizes = LG + Storage.LISTED + SM;
        Refused refused = assertThrows(Refused.class, () -> rendered(file(theHat(width))));
        assertEquals(
                Storage.NO_SIZE.formatted(pages.resolve(PAGE), HAT, width, Confluence.SIZES, sizes),
                refused.getMessage());
    }

    @Test
    void aWidthOfTheSettingsThatIsNoWholeNumberIsRefusedWithItsSetting() {
        String width = "wide";
        Refused refused = assertThrows(Refused.class, () -> Storage.sizes(Map.of(SM, width)));
        assertEquals(Storage.NO_WIDTH.formatted(Confluence.SIZES, SM, width), refused.getMessage());
    }

    /// The line of the drawing beside the pages: its checksum, and its size with a margin of one.
    private static String theDrawing() {
        return drawn(DRAWING, checksum(SHAPE), "102", "52");
    }

    @Test
    void aDrawingIsALineWithItsChecksumAndItsSize() throws IOException {
        Files.writeString(pages.resolve(DRAWING), SHAPE);
        assertEquals(theDrawing(), rendered(file(fence("mermaid " + DRAWING, "flowchart LR"))));
    }

    @Test
    void aDrawingOfDrawioBesideThePageIsALineAsOneWithItsMermaidIs() throws IOException {
        Files.writeString(pages.resolve(DRAWING), SHAPE);
        assertEquals(theDrawing(), rendered(file(drawio(DRAWING))));
    }

    @Test
    void aDrawingOfDrawioThatIsOnThePageOnlyIsALineWithItsName() throws IOException {
        String onThePage = "The ladder-17.drawio";
        assertEquals(drawn(onThePage), rendered(file(drawio(onThePage))));
    }

    @Test
    void theChecksumIsTheOneOfCksum() {
        // cksum of the three bytes "abc": 1219131554
        assertEquals(1219131554L, Checksum.of("abc".getBytes(StandardCharsets.UTF_8)));
    }
}
