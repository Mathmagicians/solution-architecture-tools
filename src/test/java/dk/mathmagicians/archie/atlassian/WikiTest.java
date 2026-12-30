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
import static dk.mathmagicians.archie.atlassian.FileFixtures.onOneLine;
import static dk.mathmagicians.archie.atlassian.FileFixtures.row;
import static dk.mathmagicians.archie.atlassian.FileFixtures.separator;
import static dk.mathmagicians.archie.atlassian.FileFixtures.title;
import static dk.mathmagicians.archie.atlassian.Trench.AND_THEN_WE_REST;
import static dk.mathmagicians.archie.atlassian.Trench.BASH;
import static dk.mathmagicians.archie.atlassian.Trench.BROKEN_IN_TWO;
import static dk.mathmagicians.archie.atlassian.Trench.DOWN;
import static dk.mathmagicians.archie.atlassian.Trench.MAKE_CHECK;
import static dk.mathmagicians.archie.atlassian.Trench.MEANS;
import static dk.mathmagicians.archie.atlassian.Trench.SIGN;
import static dk.mathmagicians.archie.atlassian.Trench.THERE;
import static dk.mathmagicians.archie.atlassian.Trench.UP;
import static dk.mathmagicians.archie.atlassian.Trench.WE_DIG;
import static dk.mathmagicians.archie.atlassian.Trench.WE_DIG_A_WAY;
import static dk.mathmagicians.archie.atlassian.Trench.WHY;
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

import dk.mathmagicians.archie.Burrow;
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
        Path file = issues.resolve(IssueFixtures.WATER.file());
        Files.writeString(file, markdown);
        return Wiki.render(file);
    }

    /// The space of an empty cell, typed here: that a cell without a text is one is what the test
    /// proves.
    static Stream<Arguments> anIssueAndItsDescription() {
        String summary = title(Trench.DIG);
        String burrow = Trench.AN_ADDRESS;
        return Stream.of(
                Arguments.of(
                        "the header and the summary are no part of the description",
                        file(header(Issues.TYPE, Trench.STORY), summary, "", BROKEN_IN_TWO),
                        description(onOneLine(BROKEN_IN_TWO.toArray(String[]::new)))),
                Arguments.of(
                        "the markers of a nugget are no text of the description",
                        file(summary, "", nugget(Burrow.DECISION, WE_DIG)),
                        description(WE_DIG)),
                Arguments.of(
                        "a heading, a list, and marks are wiki markup",
                        file(
                                summary,
                                "",
                                heading(WHY),
                                "",
                                item(WE_DIG_A_WAY.formatted(bold(UP))),
                                nested(AND_THEN_WE_REST.formatted(code(DOWN))),
                                numbered(link(THERE, burrow))),
                        description(
                                h(2, WHY),
                                List.of(
                                        bullet(1, WE_DIG_A_WAY.formatted(strong(UP))),
                                        bullet(2, AND_THEN_WE_REST.formatted(monospace(DOWN))),
                                        number(linked(THERE, burrow))))),
                Arguments.of(
                        "a table has a header row, and an empty cell is a space",
                        file(summary, "", row(SIGN, MEANS), separator(2), row(UP, "")),
                        description(List.of(headerRow(SIGN, MEANS), cells(UP, " ")))),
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
