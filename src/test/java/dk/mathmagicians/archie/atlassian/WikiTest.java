package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.NuggetFixtures.nugget;
import static dk.mathmagicians.archie.atlassian.FileFixtures.file;
import static dk.mathmagicians.archie.atlassian.FileFixtures.header;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class WikiTest {

    private static final String SUMMARY = "# Polish the hat\n\n";

    @TempDir Path issues;

    private String rendered(String markdown) throws IOException {
        Path file = issues.resolve("issue.md");
        Files.writeString(file, markdown);
        return Wiki.render(file);
    }

    static Stream<Arguments> anIssueAndItsDescription() {
        return Stream.of(
                Arguments.of(
                        "the header and the summary are no part of the description",
                        file(header(Issues.TYPE, "Story"))
                                + SUMMARY
                                + "Archie polishes\nthe hat.\n",
                        "Archie polishes the hat.\n\n"),
                Arguments.of(
                        "the markers of a nugget are no text of the description",
                        SUMMARY + file(nugget("the-polish", "Archie polishes.")),
                        "Archie polishes.\n\n"),
                Arguments.of(
                        "a heading, a list, and marks are wiki markup",
                        SUMMARY
                                + "## Done when\n\n- the hat **shines**\n  - on `both` sides\n"
                                + "1. [the burrow](https://example.org)\n",
                        """
                        h2. Done when

                        * the hat *shines*
                        ** on {{both}} sides
                        # [the burrow|https://example.org]

                        """),
                Arguments.of(
                        "a table has a header row, and an empty cell is a space",
                        SUMMARY + "| Who | What |\n|---|---|\n| Archie | |\n",
                        "||Who||What||\n|Archie| |\n\n"),
                Arguments.of(
                        "a fence is code with its language",
                        SUMMARY + "```bash\nmake check\n```\n",
                        "{code:bash}\nmake check\n{code}\n\n"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("anIssueAndItsDescription")
    void anIssueIsRenderedAsWikiMarkup(String rule, String markdown, String description)
            throws IOException {
        assertEquals(description, rendered(markdown));
    }
}
