package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.SettingsFixtures.ofASite;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.mention;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.paragraph;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.theSiteNames;
import static dk.mathmagicians.archie.atlassian.FileFixtures.fence;
import static dk.mathmagicians.archie.atlassian.FileFixtures.file;
import static dk.mathmagicians.archie.atlassian.FileFixtures.image;
import static dk.mathmagicians.archie.atlassian.FileFixtures.item;
import static dk.mathmagicians.archie.atlassian.FileFixtures.lines;
import static dk.mathmagicians.archie.atlassian.FileFixtures.md;
import static dk.mathmagicians.archie.atlassian.FileFixtures.quote;
import static dk.mathmagicians.archie.atlassian.FileFixtures.title;
import static dk.mathmagicians.archie.atlassian.Trench.CUT;
import static dk.mathmagicians.archie.atlassian.Trench.DEEP;
import static dk.mathmagicians.archie.atlassian.Trench.DEEPER;
import static dk.mathmagicians.archie.atlassian.Trench.GRETA;
import static dk.mathmagicians.archie.atlassian.Trench.GRETAS_ACCOUNT;
import static dk.mathmagicians.archie.atlassian.Trench.GRETA_GNOME;
import static dk.mathmagicians.archie.atlassian.Trench.LADDER;
import static dk.mathmagicians.archie.atlassian.Trench.PUMP;
import static dk.mathmagicians.archie.atlassian.Trench.ROOT;
import static dk.mathmagicians.archie.atlassian.Trench.THE_LADDER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dk.mathmagicians.archie.Cache;
import dk.mathmagicians.archie.Printed;
import dk.mathmagicians.archie.Settings;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/// The invariant of a round trip: a page a push wrote, which nobody edited in Confluence, is pulled
/// as its file, character by character.
class RoundTripTest {

    /// the example, from the folder the tests run in, the top of the repository
    private static final Path EXAMPLE = Path.of("example");

    /// the folder of the pages a test writes, its page, and the file a fence of it names
    private static final String PAGES = "pages";

    private static final String A_LADDER = "ladder";
    private static final String RUNGS = "rungs.yaml";

    /// the image beside the page
    private static final String DRAWN = "ladder.svg";

    /// a paragraph the file breaks where a pull would not
    private static final List<String> BROKEN_IN_TWO =
            List.of("We dig upwards,", "because the way out is up.");

    /// an alt text longer than a line of a paragraph
    private static final String EVERY_RUNG = "rung ".repeat(30).strip();

    /// what a push left on a page whose file changed since
    private static final String THE_HASH_OF_ANOTHER_TEXT = "the hash of another text";

    @TempDir Path folder;

    /// The Markdown a pull reads of the page, as a push of the file wrote it.
    private static String pulledAsPushed(Path repository, Path file) {
        return pulled(repository, file, UnaryOperator.identity());
    }

    /// The Markdown a pull reads of the page a push of the file wrote, and a colleague edited in
    /// Confluence since.
    private static String pulled(Path repository, Path file, UnaryOperator<String> edited) {
        Settings settings = Settings.of(repository);
        StandInSite confluence = new StandInSite();
        ConfluenceFixtures there = new ConfluenceFixtures(confluence);
        Storage storage = Confluence.storage(repository, settings.path(Confluence.PAGES));
        String pushed =
                Plan.stamped(storage.render(file), ConfluenceFixtures.WRITTEN_ON.format(Plan.DAY));
        there.has(LADDER, "", Pages.title(file), null).storage = edited.apply(pushed);
        there.answer();
        Pull pull =
                new Pull(
                        confluence,
                        Confluence.people(repository),
                        settings.value(Confluence.HOST),
                        Storage.sizes(settings.byName(Confluence.SIZES)));
        return pull.of(storage).markdown(LADDER, file);
    }

    /// The page of a file: what stands under its header.
    private static String page(Path file) {
        List<String> all = Text.lines(file);
        return file(all.subList(Pages.body(all), all.size()));
    }

    static List<Path> thePagesOfTheExample() throws IOException {
        try (Stream<Path> files = Files.walk(Settings.of(EXAMPLE).path(Confluence.PAGES))) {
            return files.filter(Pages::isPage).sorted().toList();
        }
    }

    static Stream<Arguments> whatAFileHoldsAndTheRuleThatKeepsIt() {
        return Stream.of(
                Arguments.of("a paragraph keeps the lines it is broken into", BROKEN_IN_TWO),
                Arguments.of(
                        "an image keeps its line, however long its alt text, and gets no size",
                        image(EVERY_RUNG, DRAWN)),
                Arguments.of(
                        "a link keeps a target that is still to be filled in",
                        "[how a rung is asked for](<URL of the request>)"),
                Arguments.of(
                        "a fence in a fold names its file, and holds nothing",
                        lines(
                                Markdown.FOLD,
                                Markdown.SUMMARY.formatted("The rungs"),
                                "",
                                fence("yaml " + RUNGS),
                                "",
                                Markdown.FOLD_END)));
    }

    @ParameterizedTest
    @MethodSource("thePagesOfTheExample")
    void aPageOfTheExampleIsPulledAsItsFileCharacterByCharacter(Path file) {
        assertEquals(page(file), pulledAsPushed(EXAMPLE, file));
    }

    /// The file of the ladder, the one page of a repository that keeps no cache, with what it holds
    /// under its title, and beside it the file a fence names and an image.
    private Path theLadder(Object holds) throws IOException {
        ofASite()
                .on(Confluence.COMMAND, Confluence.PAGES, PAGES, Confluence.ROOT_PAGE, ROOT)
                .in(folder);
        Path pages = Files.createDirectories(folder.resolve(PAGES));
        Files.writeString(pages.resolve(RUNGS), file("rungs: 5"));
        Files.writeString(pages.resolve(DRAWN), file("<svg/>"));
        return Files.writeString(pages.resolve(md(A_LADDER)), file(title(THE_LADDER), "", holds));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("whatAFileHoldsAndTheRuleThatKeepsIt")
    void whatAFileHoldsIsPulledAsTheFileHoldsIt(String rule, Object holds) throws IOException {
        Path ladder = theLadder(holds);

        assertEquals(page(ladder), pulledAsPushed(folder, ladder));
    }

    @Test
    void aPullChangesTheBlockAColleagueEditedAndLeavesTheOthersAsTheFileWritesThem()
            throws IOException {
        Path ladder = theLadder(lines(BROKEN_IN_TWO, "", DEEP));

        String pulled = pulled(folder, ladder, pushed -> pushed.replace(DEEP, DEEPER));

        assertEquals(file(title(THE_LADDER), "", BROKEN_IN_TWO, "", DEEPER), pulled);
    }

    @Test
    void aPullOfAQuoteAColleagueEditedKeepsItOneQuoteWithItsEmptyLineAndItsList()
            throws IOException {
        List<String> theSteps = List.of("", item(CUT), item(PUMP));
        Path ladder = theLadder(quote(DEEP, theSteps));

        String pulled = pulled(folder, ladder, pushed -> pushed.replace(DEEP, DEEPER));

        assertEquals(file(title(THE_LADDER), "", quote(DEEPER, theSteps)), pulled);
    }

    @Test
    void aPushFromARepositoryWithoutACacheLeavesAMentionOfThePageAMention() throws IOException {
        theLadder(GRETA + " digs deeper.");
        StandInSite confluence = new StandInSite();
        ConfluenceFixtures there = new ConfluenceFixtures(confluence);
        String greta = mention(GRETAS_ACCOUNT);
        there.has(ROOT, "", THE_LADDER, THE_HASH_OF_ANOTHER_TEXT).storage =
                paragraph(greta + " digs.");
        there.answer();
        confluence.answersTo(Site.POST, Pull.USERS, theSiteNames(GRETA_GNOME));

        Confluence.sync(folder, confluence, new Printed().stream(), false, null, Confluence.PUSH);

        String written =
                confluence.sent.stream()
                        .filter(one -> one.path().equals(Plan.PAGE.formatted(ROOT)))
                        .map(one -> Site.text(one.body().path("body").path("value")))
                        .findFirst()
                        .orElse("");
        assertTrue(written.contains(greta), written);
        assertEquals(Map.of(GRETA, GRETAS_ACCOUNT), People.of(folder.resolve(Cache.FILE)));
    }
}
