package dk.mathmagicians.archtool.atlassian;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dk.mathmagicians.archtool.Refused;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StorageTest {

    @TempDir Path pages;

    @BeforeEach
    void thePagesOfArchie() throws IOException {
        Files.writeString(pages.resolve("people.tsv"), "@Archie.Diagnome\t42:abc-def\n");
        Files.writeString(pages.resolve("burrow.md"), "# Gnomes | The Burrow Platform\n");
    }

    private String rendered(String markdown) throws IOException {
        Path file = pages.resolve("page.md");
        Files.writeString(file, "# Gnomes | Page\n\n" + markdown);
        return new Storage(pages, pages.resolve("people.tsv"), "jira-1", null).render(file);
    }

    @Test
    void theTitleLineIsNoPartOfThePage() throws IOException {
        assertEquals("<p>Hello &amp; welcome</p>\n", rendered("Hello & welcome\n"));
    }

    @Test
    void aHeadingAParagraphAndAListAreWritten() throws IOException {
        assertEquals(
                """
                <h2>Why</h2>
                <p>One line and <strong>bold</strong> and <code>a &lt; b</code></p>
                <ul>
                <li>first
                <ul>
                <li>nested
                </li></ul>
                </li></ul>
                """,
                rendered("## Why\n\nOne line\nand **bold** and `a < b`\n\n- first\n  - nested\n"));
    }

    @Test
    void aTableHasAHeaderRowAndAPipeACellEscapes() throws IOException {
        assertEquals(
                """
                <table><tbody>
                <tr><th>Sign</th><th>The page</th></tr>
                <tr><td>a|b</td><td>is the same</td></tr>
                </tbody></table>
                """,
                rendered("| Sign | The page |\n|---|---|\n| a\\|b | is the same |\n"));
    }

    @Test
    void aTableWithAnEmptyHeaderRowHasAHeaderColumn() throws IOException {
        assertEquals(
                """
                <table><tbody>
                <tr><th>Status</th><td>Draft</td></tr>
                </tbody></table>
                """,
                rendered("| | |\n|---|---|\n| Status | Draft |\n"));
    }

    @Test
    void aQuoteIsAnInfoPanel() throws IOException {
        assertEquals(
                "<ac:structured-macro ac:name=\"info\"><ac:rich-text-body><p>Read this"
                        + " first</p></ac:rich-text-body></ac:structured-macro>\n",
                rendered("> Read this\n> first\n"));
    }

    @Test
    void aPersonThePeopleNameIsMentionedAndAnotherStaysText() throws IOException {
        assertEquals(
                "<p><ac:link><ri:user ri:account-id=\"42:abc-def\"/></ac:link> and @Nobody.Here</p>\n",
                rendered("@Archie.Diagnome and @Nobody.Here\n"));
    }

    @Test
    void aPageNamedInTheTextIsALinkToItAndInAHeadingStaysText() throws IOException {
        String link =
                "<ac:link><ri:page ri:content-title=\"Gnomes | The Burrow Platform\"/>"
                        + "<ac:plain-text-link-body><![CDATA[The Burrow Platform]]>"
                        + "</ac:plain-text-link-body></ac:link>";
        assertEquals(
                "<h2>The Burrow Platform</h2>\n<p>See " + link + ".</p>\n",
                rendered("## The Burrow Platform\n\nSee The Burrow Platform.\n"));
    }

    @Test
    void aLinkToJiraIsASmartLinkAndAnotherKeepsItsLabel() throws IOException {
        assertEquals(
                "<p><a href=\"https://gnomes.atlassian.net/browse/GN-1\""
                        + " data-card-appearance=\"inline\">https://gnomes.atlassian.net/browse/GN-1</a>"
                        + " <a href=\"https://example.org\">there</a></p>\n",
                rendered(
                        "[GN-1](https://gnomes.atlassian.net/browse/GN-1) [there](https://example.org)\n"));
    }

    @Test
    void aStatusIsALabelWithItsColour() throws IOException {
        assertEquals(
                "<p><ac:structured-macro ac:name=\"status\"><ac:parameter"
                        + " ac:name=\"title\">Decided</ac:parameter><ac:parameter"
                        + " ac:name=\"colour\">Green</ac:parameter></ac:structured-macro></p>\n",
                rendered("{status:Decided:Green}\n"));
    }

    @Test
    void aFenceIsACodeMacroWithItsLanguage() throws IOException {
        assertEquals(
                "<ac:structured-macro ac:name=\"code\"><ac:parameter"
                        + " ac:name=\"language\">bash</ac:parameter><ac:plain-text-body><![CDATA[make"
                        + " check\n]]></ac:plain-text-body></ac:structured-macro>\n",
                rendered("```bash\nmake check\n```\n"));
    }

    @Test
    void theHeadingPagesListsTheChildren() throws IOException {
        assertTrue(rendered("## Pages\n").contains("<ac:structured-macro ac:name=\"children\">"));
    }

    @Test
    void aJiraFenceShowsTheIssuesOfItsQuery() throws IOException {
        String page = rendered("```jira\nproject = GN\n```\n");
        assertTrue(page.contains("<ac:parameter ac:name=\"serverId\">jira-1</ac:parameter>"), page);
        assertTrue(
                page.contains("<ac:parameter ac:name=\"jqlQuery\">project = GN</ac:parameter>"),
                page);
    }

    @Test
    void anImageIsShownFromItsAttachment() throws IOException {
        Files.writeString(pages.resolve("hat.png"), "png");
        assertEquals(
                "<p><ac:image ac:alt=\"A hat\"><ri:attachment ri:filename=\"hat.png\"/></ac:image></p>\n",
                rendered("![A hat](hat.png)\n"));
    }

    @Test
    void anImageThatIsNoFileIsRefused() {
        Refused refused = assertThrows(Refused.class, () -> rendered("![A hat](no-hat.png)\n"));
        assertTrue(
                refused.getMessage().endsWith("the image no-hat.png is no file"),
                refused.getMessage());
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
    void theChecksumIsTheOneOfCksum() {
        // cksum of the three bytes "abc": 1219131554
        assertEquals(1219131554L, Checksum.of("abc".getBytes(StandardCharsets.UTF_8)));
    }
}
