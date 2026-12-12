package dk.mathmagicians.archtool.atlassian;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class WikiTest {

    @TempDir Path issues;

    private String rendered(String markdown) throws IOException {
        Path file = issues.resolve("issue.md");
        Files.writeString(file, markdown);
        return Wiki.render(file);
    }

    @Test
    void theHeaderAndTheSummaryAreNoPartOfTheDescription() throws IOException {
        assertEquals(
                "Archie polishes the hat.\n\n",
                rendered("---\ntype: Story\n---\n# Polish the hat\n\nArchie polishes\nthe hat.\n"));
    }

    @Test
    void aHeadingAListAndMarksAreWikiMarkup() throws IOException {
        assertEquals(
                """
                h2. Done when

                * the hat *shines*
                ** on {{both}} sides
                # [the burrow|https://example.org]

                """,
                rendered(
                        "# Polish the hat\n\n## Done when\n\n- the hat **shines**\n  - on `both` sides\n"
                                + "1. [the burrow](https://example.org)\n"));
    }

    @Test
    void aTableHasAHeaderRowAndAnEmptyCellIsASpace() throws IOException {
        assertEquals(
                "||Who||What||\n|Archie| |\n\n",
                rendered("# Polish the hat\n\n| Who | What |\n|---|---|\n| Archie | |\n"));
    }

    @Test
    void aFenceIsCodeWithItsLanguage() throws IOException {
        assertEquals(
                "{code:bash}\nmake check\n{code}\n\n",
                rendered("# Polish the hat\n\n```bash\nmake check\n```\n"));
    }
}
