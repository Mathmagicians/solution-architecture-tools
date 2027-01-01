package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.Cases.BY_ITS_RULE;
import static dk.mathmagicians.archie.Gnomes.ARCHIE;
import static dk.mathmagicians.archie.NuggetFixtures.nugget;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.asWideAsThePage;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.checksum;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.drawn;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.expand;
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
import static dk.mathmagicians.archie.atlassian.FileFixtures.onOneLine;
import static dk.mathmagicians.archie.atlassian.FileFixtures.people;
import static dk.mathmagicians.archie.atlassian.FileFixtures.quote;
import static dk.mathmagicians.archie.atlassian.FileFixtures.row;
import static dk.mathmagicians.archie.atlassian.FileFixtures.title;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.BURROW;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.CODE;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.DRAWING;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.FENCE;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.IN_COLUMNS;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.ITS_HEIGHT;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.ITS_WIDTH;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.JIRA_SERVER;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.OF_THE_CHILDREN;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.PAGE;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.SHAPE;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.THE_BURROW;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.TITLE;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.UNDER_THE_HEAD;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.cell;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.code;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.codeOf;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.escaped;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.imageAt;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.inlineCode;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.item;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.link;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.list;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.macro;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.ofSize;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.onItsLine;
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
import static dk.mathmagicians.archie.atlassian.Trench.AFTER;
import static dk.mathmagicians.archie.atlassian.Trench.A_HAT;
import static dk.mathmagicians.archie.atlassian.Trench.BASH;
import static dk.mathmagicians.archie.atlassian.Trench.BEFORE;
import static dk.mathmagicians.archie.atlassian.Trench.CUT;
import static dk.mathmagicians.archie.atlassian.Trench.DEEP;
import static dk.mathmagicians.archie.atlassian.Trench.DIG_AND_CLIMB;
import static dk.mathmagicians.archie.atlassian.Trench.DIG_UP;
import static dk.mathmagicians.archie.atlassian.Trench.HAT;
import static dk.mathmagicians.archie.atlassian.Trench.LADDER;
import static dk.mathmagicians.archie.atlassian.Trench.LG;
import static dk.mathmagicians.archie.atlassian.Trench.MEANS;
import static dk.mathmagicians.archie.atlassian.Trench.NO_CODE;
import static dk.mathmagicians.archie.atlassian.Trench.NO_HAT;
import static dk.mathmagicians.archie.atlassian.Trench.PNG;
import static dk.mathmagicians.archie.atlassian.Trench.PUMP;
import static dk.mathmagicians.archie.atlassian.Trench.SIGN;
import static dk.mathmagicians.archie.atlassian.Trench.SIZES;
import static dk.mathmagicians.archie.atlassian.Trench.SM;
import static dk.mathmagicians.archie.atlassian.Trench.THE_WAY_OUT;
import static dk.mathmagicians.archie.atlassian.Trench.UP;
import static dk.mathmagicians.archie.atlassian.Trench.WE_DIG;
import static dk.mathmagicians.archie.atlassian.Trench.WHY;
import static dk.mathmagicians.archie.atlassian.Trench.both;
import static dk.mathmagicians.archie.atlassian.Trench.see;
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
import java.util.Locale;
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
        Files.writeString(pages.resolve(People.FILE), people(ARCHIE.name(), ARCHIE.account()));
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
                                        FileFixtures.heading(LADDER.name()),
                                        "",
                                        WE_DIG,
                                        "",
                                        FileFixtures.item(CUT),
                                        "")
                                + FENCE,
                        asWideAsThePage(heading(LADDER.name()))
                                + sideBySide(paragraph(WE_DIG) + list(Name.UL, item(CUT)), CODE)),
                Arguments.of(
                        "what no code block follows is as wide as the page",
                        file(BEFORE, "")
                                + FENCE
                                + file("", AFTER, "", FileFixtures.heading(NO_CODE), "", WE_DIG),
                        sideBySide(paragraph(BEFORE), CODE)
                                + asWideAsThePage(
                                        paragraph(AFTER) + heading(NO_CODE) + paragraph(WE_DIG))),
                Arguments.of(
                        "code blocks that follow each other are the right column together",
                        file(BEFORE, "") + FENCE + file("") + FENCE,
                        sideBySide(paragraph(BEFORE), CODE + CODE)),
                Arguments.of(
                        "a code block right under a heading is as wide as the page",
                        file(FileFixtures.heading(WHY), "") + FENCE + file("", AFTER, "") + FENCE,
                        asWideAsThePage(heading(WHY) + CODE) + sideBySide(paragraph(AFTER), CODE)));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aPageInColumnsAndItsLayout")
    void aPageWhoseHeaderAsksForColumnsIsALayout(String rule, String markdown, String sections)
            throws IOException {
        assertEquals(layout(sections), rendered(IN_COLUMNS, markdown));
    }

    @Test
    void aPageThatAsksForColumnsAndHasNoCodeBlockIsWrittenWithoutALayout() throws IOException {
        assertEquals(paragraph(WE_DIG), rendered(IN_COLUMNS, file(WE_DIG)));
    }

    @Test
    void anotherWordForTheColumnsIsRefusedWithTheWordThereIs() {
        String word = Trench.NARROW;
        Refused refused =
                assertThrows(
                        Refused.class, () -> rendered(file(header(Pages.COLUMNS, word)), FENCE));
        assertEquals(
                Storage.NO_COLUMNS.formatted(
                        pages.resolve(PAGE), Pages.COLUMNS, word, Storage.CODE_RIGHT),
                refused.getMessage());
    }

    /// The pipe a cell escapes, typed here: that it is written as a pipe is what the test proves.
    static Stream<Arguments> aPageAndItsStorageFormat() {
        String issue = Trench.IN_A_BROWSER;
        String elsewhere = Trench.AN_ADDRESS;
        String address = FileFixtures.path(elsewhere, HAT);
        String rung = Trench.THE_RUNG;
        String placed = FileFixtures.anchor(rung);
        String anchor = StorageFixtures.anchor(rung);
        String notAPage = FileFixtures.anchorOf(md(Trench.THERE), rung);
        String ofTheWeb = FileFixtures.anchorOf(elsewhere, rung);
        String ofTheHat = FileFixtures.anchorOf(HAT, rung);
        String fromTheTop = FileFixtures.anchorOf(FileFixtures.path("", Trench.THERE), rung);
        String fromAbove = FileFixtures.anchorOf(FileFixtures.path("..", Trench.THERE), rung);
        String fromHere =
                FileFixtures.anchorOf(FileFixtures.path(Trench.THERE, Trench.THERE), rung);
        String halfway = Trench.HALFWAY.title();
        String theBurrow = pageLink(THE_BURROW, THE_BURROW);
        String inCapitals = FileFixtures.anchorOf(elsewhere.toUpperCase(Locale.ROOT), rung);
        return Stream.of(
                Arguments.of(
                        "the title line is no part of the page",
                        file(DIG_AND_CLIMB),
                        paragraph(escaped(DIG_AND_CLIMB))),
                Arguments.of(
                        "the markers of a nugget are no text of the page",
                        file(nugget(Burrow.DECISION, WE_DIG)),
                        paragraph(WE_DIG)),
                Arguments.of(
                        "a heading, a paragraph, and a list are written",
                        file(
                                FileFixtures.heading(WHY),
                                "",
                                DEEP,
                                both(bold(UP), FileFixtures.code(Trench.LESS)),
                                "",
                                FileFixtures.item(CUT),
                                nested(PUMP)),
                        heading(WHY)
                                + paragraph(
                                        onOneLine(
                                                DEEP,
                                                both(
                                                        ConfluenceFixtures.strong(UP),
                                                        inlineCode(escaped(Trench.LESS)))))
                                + list(Name.UL, item(CUT, list(Name.UL, item(PUMP))))),
                Arguments.of(
                        "a table has a header row, and a pipe a cell escapes",
                        file(row(SIGN, MEANS), UNDER_THE_HEAD, row("a\\|b", THE_WAY_OUT)),
                        table(
                                rowOf(cell(Name.TH, SIGN), cell(Name.TH, MEANS)),
                                rowOf(cell(Name.TD, "a|b"), cell(Name.TD, THE_WAY_OUT)))),
                Arguments.of(
                        "a table with an empty header row has a header column",
                        file(emptyRow(2), UNDER_THE_HEAD, row(Trench.STATUS_ROW, Trench.DRAFT)),
                        table(
                                rowOf(
                                        cell(Name.TH, Trench.STATUS_ROW),
                                        cell(Name.TD, Trench.DRAFT)))),
                Arguments.of(
                        "a quote is an info panel",
                        file(quote(DEEP, WE_DIG)),
                        onItsLine(
                                macro(
                                        Name.INFO,
                                        richText(paragraph(onOneLine(DEEP, WE_DIG)).strip())))),
                Arguments.of(
                        "a quote over an empty line is one info panel, with its paragraphs and"
                                + " its list",
                        file(quote(WE_DIG, "", FileFixtures.item(CUT), FileFixtures.item(PUMP))),
                        onItsLine(
                                macro(
                                        Name.INFO,
                                        richText(
                                                paragraph(WE_DIG),
                                                list(Name.UL, item(CUT), item(PUMP)).strip())))),
                Arguments.of(
                        "a code block in a quote is in the info panel",
                        file(quote(WE_DIG, "", fence(BASH, DIG_UP))),
                        onItsLine(
                                macro(
                                        Name.INFO,
                                        richText(paragraph(WE_DIG), code(BASH, file(DIG_UP)))))),
                Arguments.of(
                        "a fold is the expand macro, its summary the title and its lines the body",
                        file(
                                Markdown.FOLD,
                                Markdown.SUMMARY.formatted(DIG_AND_CLIMB),
                                "",
                                WE_DIG,
                                "",
                                fence(BASH, DIG_UP),
                                "",
                                Markdown.FOLD_END,
                                "",
                                ABOVE_GROUND),
                        expand(escaped(DIG_AND_CLIMB), paragraph(WE_DIG), codeOf(BASH, DIG_UP))
                                + paragraph(ABOVE_GROUND)),
                Arguments.of(
                        "a fold without a summary has no title",
                        file(Markdown.FOLD, "", WE_DIG, "", Markdown.FOLD_END),
                        expand("", paragraph(WE_DIG))),
                Arguments.of(
                        "the lines of a fold in a fence are code",
                        file(fence(Trench.HTML, Markdown.FOLD, Markdown.FOLD_END)),
                        onItsLine(
                                macro(
                                        Name.CODE,
                                        plainText(file(Markdown.FOLD, Markdown.FOLD_END))))),
                Arguments.of(
                        "a person the people name is mentioned, and another stays text",
                        file(both(ARCHIE.name(), Gnomes.NOBODY)),
                        paragraph(both(mention(ARCHIE.account()), Gnomes.NOBODY))),
                Arguments.of(
                        "a page named in the text is a link to it, and in a heading stays text",
                        file(FileFixtures.heading(BURROW), "", see(BURROW)),
                        heading(BURROW) + paragraph(see(pageLink(THE_BURROW, BURROW)))),
                Arguments.of(
                        "a whole title is one link to its page, in a cell of a table too",
                        file(
                                row(SIGN, MEANS),
                                UNDER_THE_HEAD,
                                row(Markdown.inACell(THE_BURROW), UP)),
                        table(
                                rowOf(cell(Name.TH, SIGN), cell(Name.TH, MEANS)),
                                rowOf(cell(Name.TD, theBurrow), cell(Name.TD, UP)))),
                Arguments.of(
                        "a link to Jira is a smart link, and another keeps its label",
                        file(
                                onOneLine(
                                        FileFixtures.link(Gnomes.AN_ISSUE, issue),
                                        FileFixtures.link(Trench.THERE, elsewhere))),
                        paragraph(onOneLine(smartLink(issue), link(elsewhere, Trench.THERE)))),
                Arguments.of(
                        "a link whose words hold square brackets is a link, as GitHub reads it",
                        file(FileFixtures.link(Trench.THE_FIRST_NOTE, elsewhere)),
                        paragraph(link(elsewhere, Trench.THE_FIRST_NOTE))),
                Arguments.of(
                        "a status is a label with its colour",
                        file(label(Trench.DONE, Trench.GREEN)),
                        paragraph(
                                macro(
                                        Name.STATUS,
                                        parameter(Name.TITLE, Trench.DONE),
                                        parameter(Name.COLOUR, Trench.GREEN)))),
                Arguments.of(
                        "an anchor of a heading is the macro of an anchor, after its words",
                        file(FileFixtures.heading(WHY + placed)),
                        heading(WHY + anchor)),
                Arguments.of(
                        "an anchor in a cell of a table is the macro in that cell",
                        file(row(SIGN, MEANS), UNDER_THE_HEAD, row(UP + placed, THE_WAY_OUT)),
                        table(
                                rowOf(cell(Name.TH, SIGN), cell(Name.TH, MEANS)),
                                rowOf(cell(Name.TD, UP + anchor), cell(Name.TD, THE_WAY_OUT)))),
                Arguments.of(
                        "an anchor on a line of a paragraph is the macro in its place",
                        file(placed + WE_DIG),
                        paragraph(anchor + WE_DIG)),
                Arguments.of(
                        "a link to an anchor of the page itself is a link to that anchor, with its"
                                + " words",
                        file(FileFixtures.link(THE_WAY_OUT, FileFixtures.anchorOf("", rung))),
                        paragraph(StorageFixtures.anchorLink(rung, THE_WAY_OUT))),
                Arguments.of(
                        "a link to an anchor of another page names that page by its whole title",
                        file(
                                FileFixtures.link(
                                        THE_WAY_OUT,
                                        FileFixtures.anchorOf(md(Gnomes.BURROW), rung))),
                        paragraph(StorageFixtures.anchorLink(rung, THE_BURROW, THE_WAY_OUT))),
                Arguments.of(
                        "a link to an anchor of a page no file names, by the title a pull gives"
                                + " it, is a link to that page",
                        file(
                                FileFixtures.link(
                                        THE_WAY_OUT,
                                        FileFixtures.anchorOf(Trench.STAIRS.title(), rung))),
                        paragraph(
                                StorageFixtures.anchorLink(
                                        rung, Trench.STAIRS.title(), THE_WAY_OUT))),
                Arguments.of(
                        "a title a link names, with a bracket, a hash, a slash, and a percent as"
                                + " a pull writes them, is the title of the page",
                        file(
                                FileFixtures.link(
                                        THE_WAY_OUT,
                                        FileFixtures.anchorOf(
                                                Markdown.asALinkNamesIt(halfway), rung))),
                        paragraph(StorageFixtures.anchorLink(rung, halfway, THE_WAY_OUT))),
                Arguments.of(
                        "a link to an anchor of a path from the folder of the page stays a link"
                                + " as typed",
                        file(FileFixtures.link(THE_WAY_OUT, fromHere)),
                        paragraph(link(fromHere, THE_WAY_OUT))),
                Arguments.of(
                        "a link to an anchor of a file that is no page stays a link as typed",
                        file(FileFixtures.link(THE_WAY_OUT, notAPage)),
                        paragraph(link(notAPage, THE_WAY_OUT))),
                Arguments.of(
                        "a link to an anchor of an address of the web stays a link as typed",
                        file(FileFixtures.link(THE_WAY_OUT, ofTheWeb)),
                        paragraph(link(ofTheWeb, THE_WAY_OUT))),
                Arguments.of(
                        "a link to an anchor of a file beside the page that is no page stays a"
                                + " link as typed",
                        file(FileFixtures.link(THE_WAY_OUT, ofTheHat)),
                        paragraph(link(ofTheHat, THE_WAY_OUT))),
                Arguments.of(
                        "a link to an anchor of a path from the top of the site stays a link as"
                                + " typed",
                        file(FileFixtures.link(THE_WAY_OUT, fromTheTop)),
                        paragraph(link(fromTheTop, THE_WAY_OUT))),
                Arguments.of(
                        "a link to an anchor of a path from the folder above stays a link as typed",
                        file(FileFixtures.link(THE_WAY_OUT, fromAbove)),
                        paragraph(link(fromAbove, THE_WAY_OUT))),
                Arguments.of(
                        "a link to an anchor of an address whose scheme is in capitals stays a"
                                + " link as typed",
                        file(FileFixtures.link(THE_WAY_OUT, inCapitals)),
                        paragraph(link(inCapitals, THE_WAY_OUT))),
                Arguments.of("a fence is a code macro with its language", FENCE, CODE),
                Arguments.of(
                        "a fence of JSON keeps its language, as a page of Confluence has it",
                        file(fence(Trench.JSON, Trench.AN_OBJECT)),
                        codeOf(Trench.JSON, Trench.AN_OBJECT)),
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
        String jql = IssueFixtures.A_JQL;
        String issues = file(Storage.FENCE_OF_JIRA, jql, Markdown.FENCE);
        return Stream.of(
                Arguments.of(
                        "the heading Pages lists the children",
                        file(FileFixtures.heading(OF_THE_CHILDREN)),
                        opens(Name.CHILDREN)),
                Arguments.of(
                        "the heading Pages lists the children with an anchor after its words too",
                        file(
                                FileFixtures.heading(
                                        OF_THE_CHILDREN + FileFixtures.anchor(Trench.THE_RUNG))),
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
    void aLinkToAnAnchorNamesItsPageByTheFileAsTypedAndTheTitleAsThePageHoldsIt()
            throws IOException {
        String climb = md(DIG_AND_CLIMB);
        Files.writeString(pages.resolve(climb), file(title(DIG_AND_CLIMB)));
        String toTheRung = FileFixtures.anchorOf(climb, Trench.THE_RUNG);

        assertEquals(
                paragraph(
                        StorageFixtures.anchorLink(
                                Trench.THE_RUNG, escaped(DIG_AND_CLIMB), THE_WAY_OUT)),
                rendered(file(FileFixtures.link(THE_WAY_OUT, toTheRung))));
    }

    @Test
    void aTitleThatHoldsAQuoteIsWrittenWithTheQuoteAsAnEntityWhereALinkLeadsToItsPage()
            throws IOException {
        String deepEnd = md(Trench.DEEP_END);
        Files.writeString(pages.resolve(deepEnd), file(title(Trench.THE_DEEP_END)));
        String title = StorageFixtures.inAnAttribute(Trench.THE_DEEP_END);
        String toTheRung = FileFixtures.anchorOf(deepEnd, Trench.THE_RUNG);

        assertEquals(
                paragraph(see(pageLink(title, Trench.THE_DEEP_END)))
                        + paragraph(
                                StorageFixtures.anchorLink(Trench.THE_RUNG, title, THE_WAY_OUT)),
                rendered(
                        file(
                                see(Trench.THE_DEEP_END),
                                "",
                                FileFixtures.link(THE_WAY_OUT, toTheRung))));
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
                Storage.namedImages(List.of(comment(image(A_HAT, NO_HAT)), image(A_HAT, HAT))));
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
        String page =
                rendered(
                        file(
                                row(SIGN, MEANS),
                                UNDER_THE_HEAD,
                                row(onOneLine(theHat(SM), UP), THE_WAY_OUT)));

        assertTrue(page.contains(cell(Name.TD, onOneLine(theHatShown(SM), UP))), page);
    }

    @Test
    void aTitleThatIsNoNameOfASizeIsRefusedWithTheSizesThereAre() {
        String width = ITS_WIDTH;
        String sizes = Refused.listed(List.of(LG, SM));
        Refused refused = assertThrows(Refused.class, () -> rendered(file(theHat(width))));
        assertEquals(
                Storage.NO_SIZE.formatted(pages.resolve(PAGE), HAT, width, Confluence.SIZES, sizes),
                refused.getMessage());
    }

    @Test
    void aWidthOfTheSettingsThatIsNoWholeNumberIsRefusedWithItsSetting() {
        String width = LG;
        Refused refused = assertThrows(Refused.class, () -> Storage.sizes(Map.of(SM, width)));
        assertEquals(Storage.NO_WIDTH.formatted(Confluence.SIZES, SM, width), refused.getMessage());
    }

    /// The line of the drawing beside the pages: its checksum, and its size with a margin of one.
    private static String theDrawing() {
        return drawn(DRAWING, checksum(SHAPE), ITS_WIDTH, ITS_HEIGHT);
    }

    @Test
    void aDrawingIsALineWithItsChecksumAndItsSize() throws IOException {
        Files.writeString(pages.resolve(DRAWING), SHAPE);
        assertEquals(
                theDrawing(), rendered(file(FileFixtures.mermaid(DRAWING, Trench.OF_MERMAID))));
    }

    @Test
    void aDrawingOfDrawioBesideThePageIsALineAsOneWithItsMermaidIs() throws IOException {
        Files.writeString(pages.resolve(DRAWING), SHAPE);
        assertEquals(theDrawing(), rendered(file(drawio(DRAWING))));
    }

    @Test
    void aDrawingOfDrawioThatIsOnThePageOnlyIsALineWithItsName() throws IOException {
        String onThePage = Trench.THEIR_DRAWING;
        assertEquals(drawn(onThePage), rendered(file(drawio(onThePage))));
    }

    @Test
    void theChecksumIsTheOneOfCksum() {
        // cksum of the three bytes "abc": 1219131554
        assertEquals(1219131554L, Checksum.of("abc".getBytes(StandardCharsets.UTF_8)));
    }
}
