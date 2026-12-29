package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.Cases.BY_ITS_RULE;
import static dk.mathmagicians.archie.NuggetFixtures.nugget;
import static dk.mathmagicians.archie.atlassian.FileFixtures.bold;
import static dk.mathmagicians.archie.atlassian.FileFixtures.code;
import static dk.mathmagicians.archie.atlassian.FileFixtures.fence;
import static dk.mathmagicians.archie.atlassian.FileFixtures.file;
import static dk.mathmagicians.archie.atlassian.FileFixtures.header;
import static dk.mathmagicians.archie.atlassian.FileFixtures.heading;
import static dk.mathmagicians.archie.atlassian.FileFixtures.item;
import static dk.mathmagicians.archie.atlassian.FileFixtures.link;
import static dk.mathmagicians.archie.atlassian.FileFixtures.nested;
import static dk.mathmagicians.archie.atlassian.FileFixtures.numbered;
import static dk.mathmagicians.archie.atlassian.FileFixtures.row;
import static dk.mathmagicians.archie.atlassian.FileFixtures.separator;
import static dk.mathmagicians.archie.atlassian.FileFixtures.title;
import static dk.mathmagicians.archie.atlassian.Trench.BASH;
import static dk.mathmagicians.archie.atlassian.Trench.MAKE_CHECK;
import static dk.mathmagicians.archie.atlassian.WikiFixtures.bullet;
import static dk.mathmagicians.archie.atlassian.WikiFixtures.cells;
import static dk.mathmagicians.archie.atlassian.WikiFixtures.codeBlock;
import static dk.mathmagicians.archie.atlassian.WikiFixtures.description;
import static dk.mathmagicians.archie.atlassian.WikiFixtures.h;
import static dk.mathmagicians.archie.atlassian.WikiFixtures.headerRow;
import static dk.mathmagicians.archie.atlassian.WikiFixtures.linked;
import static dk.mathmagicians.archie.atlassian.WikiFixtures.monospace;
import static dk.mathmagicians.archie.atlassian.WikiFixtures.number;
import static dk.mathmagicians.archie.atlassian.WikiFixtures.strong;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class WikiTest {

    @TempDir Path issues;

    private String rendered(String markdown) throws IOException {
        Path file = issues.resolve("issue.md");
        Files.writeString(file, markdown);
        return Wiki.render(file);
    }

    static Stream<Arguments> anIssueAndItsDescription() {
        String summary = title("Polish the hat");
        String burrow = "https://example.org";
        return Stream.of(
                Arguments.of(
                        "the header and the summary are no part of the description",
                        file(
                                header(Issues.TYPE, "Story"),
                                summary,
                                "",
                                "Archie polishes",
                                "the hat."),
                        description("Archie polishes the hat.")),
                Arguments.of(
                        "the markers of a nugget are no text of the description",
                        file(summary, "", nugget("the-polish", "Archie polishes.")),
                        description("Archie polishes.")),
                Arguments.of(
                        "a heading, a list, and marks are wiki markup",
                        file(
                                summary,
                                "",
                                heading("Done when"),
                                "",
                                item("the hat " + bold("shines")),
                                nested("on " + code("both") + " sides"),
                                numbered(link("the burrow", burrow))),
                        description(
                                h(2, "Done when"),
                                List.of(
                                        bullet(1, "the hat " + strong("shines")),
                                        bullet(2, "on " + monospace("both") + " sides"),
                                        number(linked("the burrow", burrow))))),
                Arguments.of(
                        "a table has a header row, and an empty cell is a space",
                        file(summary, "", row("Who", "What"), separator(2), row("Archie", "")),
                        description(List.of(headerRow("Who", "What"), cells("Archie", " ")))),
                Arguments.of(
                        "a fence is code with its language",
                        file(summary, "", fence(BASH, MAKE_CHECK)),
                        description(codeBlock(BASH, MAKE_CHECK))));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("anIssueAndItsDescription")
    void anIssueIsRenderedAsWikiMarkup(String rule, String markdown, String description)
            throws IOException {
        assertEquals(description, rendered(markdown));
    }
}
