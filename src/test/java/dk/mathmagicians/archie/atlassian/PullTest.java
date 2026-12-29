package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.Cases.BY_ITS_RULE;
import static dk.mathmagicians.archie.Gnomes.GRETA;
import static dk.mathmagicians.archie.Gnomes.OLAV;
import static dk.mathmagicians.archie.Gnomes.OLAV_OHILL;
import static dk.mathmagicians.archie.NuggetFixtures.nugget;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.drawing;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.mention;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.paragraph;
import static dk.mathmagicians.archie.atlassian.FileFixtures.drawio;
import static dk.mathmagicians.archie.atlassian.FileFixtures.file;
import static dk.mathmagicians.archie.atlassian.FileFixtures.header;
import static dk.mathmagicians.archie.atlassian.FileFixtures.image;
import static dk.mathmagicians.archie.atlassian.FileFixtures.md;
import static dk.mathmagicians.archie.atlassian.FileFixtures.people;
import static dk.mathmagicians.archie.atlassian.FileFixtures.title;
import static dk.mathmagicians.archie.atlassian.StandInSite.POST;
import static dk.mathmagicians.archie.atlassian.Trench.A_HAT;
import static dk.mathmagicians.archie.atlassian.Trench.FIVE_RUNGS;
import static dk.mathmagicians.archie.atlassian.Trench.FLOW;
import static dk.mathmagicians.archie.atlassian.Trench.FOUR_RUNGS;
import static dk.mathmagicians.archie.atlassian.Trench.HAT;
import static dk.mathmagicians.archie.atlassian.Trench.IN_ITS_FOLDER;
import static dk.mathmagicians.archie.atlassian.Trench.LADDER;
import static dk.mathmagicians.archie.atlassian.Trench.THEIR_DRAWING;
import static dk.mathmagicians.archie.atlassian.Trench.digs;
import static org.junit.jupiter.api.Assertions.assertEquals;

import dk.mathmagicians.archie.Burrow;
import dk.mathmagicians.archie.Gnomes;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class PullTest {

    @TempDir Path folder;

    private final StandInSite confluence = new StandInSite();
    private final ConfluenceFixtures there = new ConfluenceFixtures(confluence);
    private Path people;
    private Path ladder;

    @BeforeEach
    void theFileOfThePeople() throws IOException {
        people = Files.writeString(folder.resolve(People.FILE), Trench.people());
        ladder = folder.resolve(md(LADDER.folder()));
    }

    private Pull pull() {
        return new Pull(confluence, people, Trench.SITE, Trench.SIZES);
    }

    /// Confluence has the page of the ladder with the storage format as its body.
    private void inConfluence(String storage) {
        there.has(LADDER.atTheTop()).storage = storage;
        there.answer();
    }

    /// The file of the ladder, and the page as it is pulled: its title, and what stands under it.
    private static String theLadder(Object... parts) {
        return parts.length == 0
                ? file(title(LADDER.title()))
                : file(title(LADDER.title()), "", List.of(parts));
    }

    static Stream<Arguments> aPageOfConfluenceAndItsMarkdown() {
        String hat = image(A_HAT, IN_ITS_FOLDER);
        List<String> flow = FileFixtures.mermaid(FLOW.file(), Trench.OF_MERMAID);
        return Stream.of(
                Arguments.of(
                        "the title of the page is the first line, and its text follows",
                        file(title(Trench.STAIRS.title()), "", Trench.FOUR_STEPS),
                        paragraph(FIVE_RUNGS),
                        theLadder(FIVE_RUNGS)),
                Arguments.of(
                        "an image is named by the path the file names it by",
                        theLadder(hat),
                        paragraph(ConfluenceFixtures.image(A_HAT, HAT)),
                        theLadder(hat)),
                Arguments.of(
                        "a person the file of the people names is named, and the site is not asked",
                        theLadder(),
                        paragraph(digs(mention(GRETA.account()))),
                        theLadder(digs(GRETA.name()))),
                Arguments.of(
                        "a fence that names a drawing holds the text the file has in it",
                        theLadder(flow),
                        drawing(FLOW.file()),
                        theLadder(flow)),
                Arguments.of(
                        "a drawing the file has no Mermaid of is the fence of draw.io, by its name",
                        theLadder(FIVE_RUNGS),
                        drawing(THEIR_DRAWING),
                        theLadder(drawio(THEIR_DRAWING))));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aPageOfConfluenceAndItsMarkdown")
    void aPageOfConfluenceIsReadAsTheMarkdownOfItsFile(
            String rule, String file, String storage, String markdown) throws IOException {
        Files.writeString(ladder, file);
        inConfluence(storage);

        assertEquals(markdown, pull().markdown(LADDER.id(), ladder));
        assertEquals(List.of(), confluence.sent);
    }

    /// The names as a site says them, typed here: what a name is taken as is what the test proves.
    static Stream<Arguments> aPersonThePeopleDoNotNameAndWhatIsLearned() {
        String greta = Trench.people();
        String gretaAndOlav = people(GRETA.name(), GRETA.account(), OLAV.name(), OLAV.account());
        String another = people(OLAV.name(), Gnomes.ANOTHER_ACCOUNT);
        String byAccount = People.AT + OLAV.account();
        return Stream.of(
                Arguments.of(
                        "the name the site says is a line of the file, and the page names it",
                        Gnomes.OLAV.shown(),
                        greta,
                        gretaAndOlav,
                        OLAV.name()),
                Arguments.of(
                        "of a name of several words, the first and the last are taken",
                        "Olav of the Underhill",
                        greta,
                        gretaAndOlav,
                        OLAV.name()),
                Arguments.of(
                        "of a word, its letters are taken",
                        "Olav O'Hill",
                        greta,
                        people(GRETA.name(), GRETA.account(), OLAV_OHILL, OLAV.account()),
                        OLAV_OHILL),
                Arguments.of(
                        "a name of one word leaves the mention as its account id",
                        "Olav",
                        greta,
                        greta,
                        byAccount),
                Arguments.of(
                        "a site that refuses the people leaves the mention as its account id",
                        null,
                        greta,
                        greta,
                        byAccount),
                Arguments.of(
                        "a name the file has for another person is not written twice",
                        Gnomes.OLAV.shown(),
                        another,
                        another,
                        byAccount));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aPersonThePeopleDoNotNameAndWhatIsLearned")
    void aPersonAPageMentionsIsLearnedFromTheSite(
            String rule, String name, String known, String learned, String named)
            throws IOException {
        Files.writeString(people, known);
        Files.writeString(ladder, theLadder());
        inConfluence(paragraph(digs(mention(OLAV.account()))));
        if (name == null) {
            confluence.refuses(POST, Pull.USERS);
        } else {
            confluence.answersTo(POST, Pull.USERS, ConfluenceFixtures.theSiteNames(name));
        }

        String pulled = pull().markdown(LADDER.id(), ladder);

        assertEquals(
                List.of(
                        StandInSite.sent(
                                POST, Pull.USERS, ConfluenceFixtures.whoIs(OLAV.account()))),
                confluence.sent);
        assertEquals(learned, Files.readString(people));
        assertEquals(theLadder(digs(named)), pulled);
    }

    @Test
    void aPullWritesThePageIntoItsFileUnderTheHeaderTheFileHas() throws IOException {
        String header = file(header(Pages.ID, LADDER.id(), Pages.WIDTH, Trench.NARROW));
        Files.writeString(ladder, header + theLadder(FOUR_RUNGS));
        inConfluence(paragraph(FIVE_RUNGS));

        pull().write(LADDER.id(), ladder);

        assertEquals(header + theLadder(FIVE_RUNGS), Files.readString(ladder));
    }

    @Test
    void aPullKeepsTheCommentsOfTheFileAroundTheTextThatWasEdited() throws IOException {
        Files.writeString(ladder, theLadder(nugget(Burrow.LADDER, FOUR_RUNGS)));
        inConfluence(paragraph(FIVE_RUNGS));

        pull().write(LADDER.id(), ladder);

        assertEquals(theLadder(nugget(Burrow.LADDER, FIVE_RUNGS)), Files.readString(ladder));
    }

    @Test
    void thePageAndTheFileStandSideBySideWithoutTheHeader() throws IOException {
        Files.writeString(ladder, file(header(Pages.ID, LADDER.id())) + theLadder(FOUR_RUNGS));
        inConfluence(paragraph(FIVE_RUNGS));
        Path sides = Files.createDirectory(folder.resolve(Trench.PAGES));
        Path named = Path.of(Trench.TRENCH.folder(), LADDER.file());

        pull().sideBySide(LADDER.id(), ladder, named, sides);

        assertEquals(
                theLadder(FIVE_RUNGS), Files.readString(sides.resolve(Pull.THEIRS).resolve(named)));
        assertEquals(
                theLadder(FOUR_RUNGS), Files.readString(sides.resolve(Pull.OURS).resolve(named)));
    }
}
