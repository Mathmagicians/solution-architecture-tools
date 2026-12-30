package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.Cases.BY_ITS_RULE;
import static dk.mathmagicians.archie.atlassian.FileFixtures.anchor;
import static dk.mathmagicians.archie.atlassian.FileFixtures.anchorOf;
import static dk.mathmagicians.archie.atlassian.FileFixtures.code;
import static dk.mathmagicians.archie.atlassian.FileFixtures.comment;
import static dk.mathmagicians.archie.atlassian.FileFixtures.fence;
import static dk.mathmagicians.archie.atlassian.FileFixtures.file;
import static dk.mathmagicians.archie.atlassian.FileFixtures.header;
import static dk.mathmagicians.archie.atlassian.FileFixtures.heading;
import static dk.mathmagicians.archie.atlassian.FileFixtures.lines;
import static dk.mathmagicians.archie.atlassian.FileFixtures.link;
import static dk.mathmagicians.archie.atlassian.FileFixtures.md;
import static dk.mathmagicians.archie.atlassian.FileFixtures.title;
import static dk.mathmagicians.archie.atlassian.Trench.BASH;
import static dk.mathmagicians.archie.atlassian.Trench.LADDER;
import static dk.mathmagicians.archie.atlassian.Trench.RUNG;
import static dk.mathmagicians.archie.atlassian.Trench.THE_RUNG;
import static dk.mathmagicians.archie.atlassian.Trench.THE_WAY_OUT;
import static dk.mathmagicians.archie.atlassian.Trench.TRENCH;
import static dk.mathmagicians.archie.atlassian.Trench.UP;
import static dk.mathmagicians.archie.atlassian.Trench.WHY;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class AnchorsTest {

    @TempDir Path pages;

    /// The links that lead to an anchor no file places, where the file of the ladder holds the
    /// lines under its title, beside the file of the trench, whose heading places the rung.
    private List<Anchors.Astray> astray(Object holds) throws IOException {
        Files.writeString(
                pages.resolve(TRENCH.file()),
                file(title(TRENCH.title()), "", heading(WHY + anchor(THE_RUNG))));
        Files.writeString(pages.resolve(LADDER.file()), file(title(LADDER.title()), "", holds));
        return Anchors.astray(pages);
    }

    /// A link with its words, to where it leads.
    private static String to(String leadsTo) {
        return link(THE_WAY_OUT, leadsTo);
    }

    static Stream<Arguments> aPageWhoseLinksLeadToAnAnchorThatIsPlaced() {
        String ofTheTrench = anchorOf(TRENCH.file(), THE_RUNG);
        return Stream.of(
                Arguments.of(
                        "a link to an anchor the page itself places",
                        lines(to(anchorOf("", UP)), "", heading(WHY + anchor(UP)))),
                Arguments.of("a link to an anchor another page places", to(ofTheTrench)),
                Arguments.of(
                        "a link in code, in a fence, and in a comment is no link of the page",
                        lines(
                                code(to(anchorOf("", UP))),
                                "",
                                fence(BASH, to(anchorOf("", UP))),
                                "",
                                comment(to(anchorOf("", UP))))),
                Arguments.of(
                        "a link in a fence of a quote is no link of the page",
                        FileFixtures.quote(fence(BASH, to(anchorOf("", UP))))),
                Arguments.of(
                        "a link to an anchor of a file that is no page, and of an address",
                        lines(
                                to(anchorOf(md(Trench.THERE), UP)),
                                to(anchorOf(Trench.AN_ADDRESS, UP)))));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aPageWhoseLinksLeadToAnAnchorThatIsPlaced")
    void aLinkToAnAnchorThatIsPlacedIsNotAstray(String rule, Object holds) throws IOException {
        assertEquals(List.of(), astray(holds));
    }

    static Stream<Arguments> aLinkThatLeadsToAnAnchorNoFilePlaces() {
        return Stream.of(
                Arguments.of(
                        "an anchor another page places is not placed on the page that links",
                        anchorOf("", THE_RUNG),
                        List.of()),
                Arguments.of(
                        "an anchor the page it names does not place",
                        anchorOf(TRENCH.file(), UP),
                        List.of()),
                Arguments.of(
                        "an anchor that stands in code is not placed",
                        anchorOf("", UP),
                        List.of("", code(anchor(UP)))));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aLinkThatLeadsToAnAnchorNoFilePlaces")
    void aLinkToAnAnchorNoFilePlacesIsAstrayWithItsFileAndItsLine(
            String rule, String leadsTo, List<String> follows) throws IOException {
        Path ladder = pages.resolve(LADDER.file());

        assertEquals(
                List.of(new Anchors.Astray(ladder, 3, leadsTo)),
                astray(lines(to(leadsTo), follows)));
    }

    @Test
    void aLinkThatStandsOverTwoLinesIsAstrayAtTheLineItOpensOn() throws IOException {
        Path ladder = pages.resolve(LADDER.file());
        String notPlaced = anchorOf("", UP);
        List<String> overTwoLines = List.of(to(notPlaced).split(" ", 2));

        assertEquals(List.of(new Anchors.Astray(ladder, 3, notPlaced)), astray(overTwoLines));
    }

    @Test
    void aLinkNamesItsPageFromTheFolderOfTheFileThatLinks() throws IOException {
        Path ladder = pages.resolve(LADDER.inItsFolder());
        Files.createDirectories(ladder.getParent());
        Files.writeString(
                pages.resolve(LADDER.over(RUNG)),
                file(title(RUNG.title()), "", heading(WHY + anchor(THE_RUNG))));
        String notPlaced = anchorOf(RUNG.file(), UP);
        Files.writeString(
                ladder,
                file(
                        title(LADDER.title()),
                        "",
                        to(anchorOf(RUNG.file(), THE_RUNG)),
                        "",
                        to(notPlaced)));

        assertEquals(List.of(new Anchors.Astray(ladder, 5, notPlaced)), Anchors.astray(pages));
    }

    @Test
    void theLineOfALinkCountsTheHeaderOfItsFile() throws IOException {
        Path ladder = pages.resolve(LADDER.file());
        List<String> header = header(Pages.ID, LADDER.id());
        String notPlaced = anchorOf("", UP);
        Files.writeString(ladder, file(header, title(LADDER.title()), "", to(notPlaced)));

        assertEquals(
                List.of(new Anchors.Astray(ladder, header.size() + 3, notPlaced)),
                Anchors.astray(pages));
    }
}
