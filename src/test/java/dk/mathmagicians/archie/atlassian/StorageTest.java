package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.NuggetFixtures.nugget;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.asWideAsThePage;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.layout;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.sideBySide;
import static dk.mathmagicians.archie.atlassian.FileFixtures.fence;
import static dk.mathmagicians.archie.atlassian.FileFixtures.file;
import static dk.mathmagicians.archie.atlassian.FileFixtures.header;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dk.mathmagicians.archie.Refused;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class StorageTest {

    private static final String PEOPLE = "people.tsv";
    private static final String JIRA_SERVER = "jira-1";

    /// in the order of their names, the order a refusal lists them in
    private static final Map<String, Integer> SIZES = new TreeMap<>(Map.of("sm", 48, "lg", 640));

    @TempDir Path pages;

    @BeforeEach
    void thePagesOfArchie() throws IOException {
        Files.writeString(pages.resolve(PEOPLE), "@Archie.Diagnome\t42:abc-def\n");
        Files.writeString(pages.resolve("burrow.md"), "# Gnomes | The Burrow Platform\n");
        Files.writeString(pages.resolve("hat.png"), "png");
    }

    private String rendered(String markdown) throws IOException {
        return rendered("", markdown);
    }

    /// The page of the Markdown, under the header, which is empty or closes with its line `---`.
    private String rendered(String header, String markdown) throws IOException {
        Path file = pages.resolve("page.md");
        Files.writeString(file, header + "# Gnomes | Page\n\n" + markdown);
        return new Storage(pages, pages.resolve(PEOPLE), JIRA_SERVER, null, SIZES).render(file);
    }

    private static final String IN_COLUMNS = file(header(Pages.COLUMNS, Storage.CODE_RIGHT));
    private static final String FENCE = file(fence("bash", "make check"));
    private static final String CODE =
            "<ac:structured-macro ac:name=\"code\"><ac:parameter ac:name=\"language\">bash"
                    + "</ac:parameter><ac:plain-text-body><![CDATA[make check\n"
                    + "]]></ac:plain-text-body></ac:structured-macro>\n";

    static Stream<Arguments> aPageInColumnsAndItsLayout() {
        return Stream.of(
                Arguments.of(
                        "what stands before a code block is the left column, and the code the right",
                        "## The ladder\n\nOne command.\n\n- for all\n\n" + FENCE,
                        asWideAsThePage("<h2>The ladder</h2>\n")
                                + sideBySide(
                                        "<p>One command.</p>\n<ul>\n<li>for all\n</li></ul>\n",
                                        CODE)),
                Arguments.of(
                        "what no code block follows is as wide as the page",
                        "Before.\n\n" + FENCE + "\nAfter.\n\n## No code\n\nText.\n",
                        sideBySide("<p>Before.</p>\n", CODE)
                                + asWideAsThePage(
                                        "<p>After.</p>\n<h2>No code</h2>\n<p>Text.</p>\n")),
                Arguments.of(
                        "code blocks that follow each other are the right column together",
                        "Two.\n\n" + FENCE + "\n" + FENCE,
                        sideBySide("<p>Two.</p>\n", CODE + CODE)),
                Arguments.of(
                        "a code block right under a heading is as wide as the page",
                        "## Run\n\n" + FENCE + "\nThen.\n\n" + FENCE,
                        asWideAsThePage("<h2>Run</h2>\n" + CODE)
                                + sideBySide("<p>Then.</p>\n", CODE)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("aPageInColumnsAndItsLayout")
    void aPageWhoseHeaderAsksForColumnsIsALayout(String rule, String markdown, String sections)
            throws IOException {
        assertEquals(layout(sections), rendered(IN_COLUMNS, markdown));
    }

    @Test
    void aPageThatAsksForColumnsAndHasNoCodeBlockIsWrittenWithoutALayout() throws IOException {
        assertEquals("<p>Text.</p>\n", rendered(IN_COLUMNS, "Text.\n"));
    }

    @Test
    void anotherWordForTheColumnsIsRefusedWithTheWordThereIs() {
        Refused refused =
                assertThrows(
                        Refused.class, () -> rendered(file(header(Pages.COLUMNS, "left")), FENCE));
        assertEquals(
                Storage.NO_COLUMNS.formatted(
                        pages.resolve("page.md"), Pages.COLUMNS, "left", Storage.CODE_RIGHT),
                refused.getMessage());
    }

    static Stream<Arguments> aPageAndItsStorageFormat() {
        return Stream.of(
                Arguments.of(
                        "the title line is no part of the page",
                        "Hello & welcome\n",
                        "<p>Hello &amp; welcome</p>\n"),
                Arguments.of(
                        "the markers of a nugget are no text of the page",
                        file(nugget("the-decision", "We dig upwards.")),
                        "<p>We dig upwards.</p>\n"),
                Arguments.of(
                        "a heading, a paragraph, and a list are written",
                        "## Why\n\nOne line\nand **bold** and `a < b`\n\n- first\n  - nested\n",
                        """
                        <h2>Why</h2>
                        <p>One line and <strong>bold</strong> and <code>a &lt; b</code></p>
                        <ul>
                        <li>first
                        <ul>
                        <li>nested
                        </li></ul>
                        </li></ul>
                        """),
                Arguments.of(
                        "a table has a header row, and a pipe a cell escapes",
                        "| Sign | The page |\n|---|---|\n| a\\|b | is the same |\n",
                        """
                        <table><tbody>
                        <tr><th>Sign</th><th>The page</th></tr>
                        <tr><td>a|b</td><td>is the same</td></tr>
                        </tbody></table>
                        """),
                Arguments.of(
                        "a table with an empty header row has a header column",
                        "| | |\n|---|---|\n| Status | Draft |\n",
                        """
                        <table><tbody>
                        <tr><th>Status</th><td>Draft</td></tr>
                        </tbody></table>
                        """),
                Arguments.of(
                        "a quote is an info panel",
                        "> Read this\n> first\n",
                        "<ac:structured-macro ac:name=\"info\"><ac:rich-text-body><p>Read this"
                                + " first</p></ac:rich-text-body></ac:structured-macro>\n"),
                Arguments.of(
                        "a fold is the expand macro, its summary the title and its lines the body",
                        "<details>\n<summary>Dig & climb</summary>\n\nWe dig upwards.\n\n"
                                + "```bash\ndig up\n```\n\n</details>\n\nAbove ground.\n",
                        "<ac:structured-macro ac:name=\"expand\"><ac:parameter"
                                + " ac:name=\"title\">Dig &amp; climb</ac:parameter>"
                                + "<ac:rich-text-body>\n<p>We dig upwards.</p>\n"
                                + "<ac:structured-macro ac:name=\"code\"><ac:parameter"
                                + " ac:name=\"language\">bash</ac:parameter><ac:plain-text-body>"
                                + "<![CDATA[dig up\n]]></ac:plain-text-body>"
                                + "</ac:structured-macro>\n"
                                + "</ac:rich-text-body></ac:structured-macro>\n"
                                + "<p>Above ground.</p>\n"),
                Arguments.of(
                        "a fold without a summary has no title",
                        "<details>\n\nWe dig upwards.\n\n</details>\n",
                        "<ac:structured-macro ac:name=\"expand\"><ac:rich-text-body>\n"
                                + "<p>We dig upwards.</p>\n"
                                + "</ac:rich-text-body></ac:structured-macro>\n"),
                Arguments.of(
                        "the lines of a fold in a fence are code",
                        "```html\n<details>\n</details>\n```\n",
                        "<ac:structured-macro ac:name=\"code\"><ac:plain-text-body>"
                                + "<![CDATA[<details>\n</details>\n]]></ac:plain-text-body>"
                                + "</ac:structured-macro>\n"),
                Arguments.of(
                        "a person the people name is mentioned, and another stays text",
                        "@Archie.Diagnome and @Nobody.Here\n",
                        "<p><ac:link><ri:user ri:account-id=\"42:abc-def\"/></ac:link> and"
                                + " @Nobody.Here</p>\n"),
                Arguments.of(
                        "a page named in the text is a link to it, and in a heading stays text",
                        "## The Burrow Platform\n\nSee The Burrow Platform.\n",
                        "<h2>The Burrow Platform</h2>\n<p>See <ac:link><ri:page"
                                + " ri:content-title=\"Gnomes | The Burrow Platform\"/>"
                                + "<ac:plain-text-link-body><![CDATA[The Burrow Platform]]>"
                                + "</ac:plain-text-link-body></ac:link>.</p>\n"),
                Arguments.of(
                        "a link to Jira is a smart link, and another keeps its label",
                        "[GN-1](https://gnomes.atlassian.net/browse/GN-1)"
                                + " [there](https://example.org)\n",
                        "<p><a href=\"https://gnomes.atlassian.net/browse/GN-1\""
                                + " data-card-appearance=\"inline\">"
                                + "https://gnomes.atlassian.net/browse/GN-1</a>"
                                + " <a href=\"https://example.org\">there</a></p>\n"),
                Arguments.of(
                        "a status is a label with its colour",
                        "{status:Decided:Green}\n",
                        "<p><ac:structured-macro ac:name=\"status\"><ac:parameter"
                                + " ac:name=\"title\">Decided</ac:parameter><ac:parameter"
                                + " ac:name=\"colour\">Green</ac:parameter></ac:structured-macro>"
                                + "</p>\n"),
                Arguments.of(
                        "a fence is a code macro with its language",
                        "```bash\nmake check\n```\n",
                        "<ac:structured-macro ac:name=\"code\"><ac:parameter"
                                + " ac:name=\"language\">bash</ac:parameter><ac:plain-text-body>"
                                + "<![CDATA[make check\n]]></ac:plain-text-body>"
                                + "</ac:structured-macro>\n"),
                Arguments.of(
                        "a fence of JSON keeps its language, as a page of Confluence has it",
                        "```json\n{}\n```\n",
                        "<ac:structured-macro ac:name=\"code\"><ac:parameter"
                                + " ac:name=\"language\">json</ac:parameter><ac:plain-text-body>"
                                + "<![CDATA[{}\n]]></ac:plain-text-body>"
                                + "</ac:structured-macro>\n"),
                Arguments.of(
                        "an image is shown from its attachment",
                        "![A hat](hat.png)\n",
                        "<p><ac:image ac:alt=\"A hat\"><ri:attachment ri:filename=\"hat.png\"/>"
                                + "</ac:image></p>\n"),
                Arguments.of(
                        "an image that names its size is as wide as the settings say, and no"
                                + " height is written",
                        "![A hat](hat.png \"sm\")\n",
                        "<p><ac:image ac:alt=\"A hat\" ac:width=\"48\"><ri:attachment"
                                + " ri:filename=\"hat.png\"/></ac:image></p>\n"),
                Arguments.of(
                        "one file is shown at two sizes on a page",
                        "![A hat](hat.png \"sm\") and ![A hat](hat.png \"lg\")\n",
                        "<p><ac:image ac:alt=\"A hat\" ac:width=\"48\"><ri:attachment"
                                + " ri:filename=\"hat.png\"/></ac:image> and <ac:image"
                                + " ac:alt=\"A hat\" ac:width=\"640\"><ri:attachment"
                                + " ri:filename=\"hat.png\"/></ac:image></p>\n"),
                Arguments.of(
                        "an image named by its URL takes a size the same way",
                        "![A hat](https://example.org/hat.png \"lg\")\n",
                        "<p><ac:image ac:alt=\"A hat\" ac:width=\"640\"><ri:url"
                                + " ri:value=\"https://example.org/hat.png\"/></ac:image></p>\n"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("aPageAndItsStorageFormat")
    void aPageIsRenderedAsStorageFormat(String rule, String markdown, String storage)
            throws IOException {
        assertEquals(storage, rendered(markdown));
    }

    static Stream<Arguments> aPageAndAMacroItHolds() {
        String issues = "```jira\nproject = GN\n```\n";
        return Stream.of(
                Arguments.of(
                        "the heading Pages lists the children",
                        "## Pages\n",
                        "<ac:structured-macro ac:name=\"children\">"),
                Arguments.of(
                        "a jira fence asks the server of the settings",
                        issues,
                        "<ac:parameter ac:name=\"serverId\">" + JIRA_SERVER + "</ac:parameter>"),
                Arguments.of(
                        "a jira fence shows the issues of its query",
                        issues,
                        "<ac:parameter ac:name=\"jqlQuery\">project = GN</ac:parameter>"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("aPageAndAMacroItHolds")
    void aPageHoldsTheMacroOfWhatItAsksFor(String rule, String markdown, String macro)
            throws IOException {
        String page = rendered(markdown);

        assertTrue(page.contains(macro), page);
    }

    @Test
    void anImageThatIsNoFileIsRefused() {
        Refused refused = assertThrows(Refused.class, () -> rendered("![A hat](no-hat.png)\n"));
        assertTrue(
                refused.getMessage().endsWith("the image no-hat.png is no file"),
                refused.getMessage());
    }

    @Test
    void anImageInACommentIsNoImageOfThePage() {
        assertEquals(
                List.of("hat.png"),
                Storage.namedImages(
                        List.of("<!-- ![No hat](no-hat.png) -->", "![A hat](hat.png)")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"[[The Burrow Platform]]", "[[Gnomes | The Burrow Platform]]"})
    void aPageNamedInBracketsByItsWholeTitleOrItsLastPartIsALinkNamedByTheLastPart(String named)
            throws IOException {
        assertEquals(
                "<p>See <ac:link><ri:page ri:content-title=\"Gnomes | The Burrow Platform\"/>"
                        + "<ac:plain-text-link-body><![CDATA[The Burrow Platform]]>"
                        + "</ac:plain-text-link-body></ac:link>.</p>\n",
                rendered("See " + named + ".\n"));
    }

    @Test
    void anImageInACellOfATableIsShownAtItsSize() throws IOException {
        String page =
                rendered("| Term | Means |\n|---|---|\n| ![A hat](hat.png \"sm\") Hat | worn |\n");

        assertTrue(page.contains("<td><ac:image ac:alt=\"A hat\" ac:width=\"48\">"), page);
    }

    @Test
    void aTitleThatIsNoNameOfASizeIsRefusedWithTheSizesThereAre() {
        Refused refused = assertThrows(Refused.class, () -> rendered("![A hat](hat.png \"48\")\n"));
        assertTrue(
                refused.getMessage()
                        .endsWith(
                                "the image hat.png names the size 48, which is none of"
                                        + " confluence.sizes: lg, sm"),
                refused.getMessage());
    }

    @Test
    void aWidthOfTheSettingsThatIsNoWholeNumberIsRefusedWithItsSetting() {
        Refused refused = assertThrows(Refused.class, () -> Storage.sizes(Map.of("sm", "wide")));
        assertEquals(
                "confluence.sizes.sm is wide, and a width is a whole number", refused.getMessage());
    }

    @Test
    void aDrawingIsALineWithItsChecksumAndItsSize() throws IOException {
        String drawn =
                "<mxGeometry x=\"10\" y=\"20\" width=\"100\" height=\"50\" as=\"geometry\"/>\n";
        Files.writeString(pages.resolve("burrow.drawio"), drawn);
        assertEquals(
                "@@DRAWIO@@\tburrow.drawio\t"
                        + Checksum.of(drawn.getBytes(StandardCharsets.UTF_8))
                        + "\t102\t52\n",
                rendered("```mermaid burrow.drawio\nflowchart LR\n```\n"));
    }

    @Test
    void aDrawingOfDrawioBesideThePageIsALineAsOneWithItsMermaidIs() throws IOException {
        String drawn =
                "<mxGeometry x=\"10\" y=\"20\" width=\"100\" height=\"50\" as=\"geometry\"/>\n";
        Files.writeString(pages.resolve("burrow.drawio"), drawn);
        assertEquals(
                "@@DRAWIO@@\tburrow.drawio\t"
                        + Checksum.of(drawn.getBytes(StandardCharsets.UTF_8))
                        + "\t102\t52\n",
                rendered("```drawio burrow.drawio\n```\n"));
    }

    @Test
    void aDrawingOfDrawioThatIsOnThePageOnlyIsALineWithItsName() throws IOException {
        assertEquals(
                "@@DRAWIO@@\tThe ladder-17.drawio\n",
                rendered("```drawio The ladder-17.drawio\n```\n"));
    }

    @Test
    void theChecksumIsTheOneOfCksum() {
        // cksum of the three bytes "abc": 1219131554
        assertEquals(1219131554L, Checksum.of("abc".getBytes(StandardCharsets.UTF_8)));
    }
}
