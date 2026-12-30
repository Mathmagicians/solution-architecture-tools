package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.Cases.BY_ITS_RULE;
import static dk.mathmagicians.archie.Gnomes.GRETA;
import static dk.mathmagicians.archie.SettingsFixtures.ofASite;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.mention;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.paragraph;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.theSiteNames;
import static dk.mathmagicians.archie.atlassian.FileFixtures.comes;
import static dk.mathmagicians.archie.atlassian.FileFixtures.file;
import static dk.mathmagicians.archie.atlassian.FileFixtures.goes;
import static dk.mathmagicians.archie.atlassian.FileFixtures.image;
import static dk.mathmagicians.archie.atlassian.FileFixtures.item;
import static dk.mathmagicians.archie.atlassian.FileFixtures.lines;
import static dk.mathmagicians.archie.atlassian.FileFixtures.md;
import static dk.mathmagicians.archie.atlassian.FileFixtures.quote;
import static dk.mathmagicians.archie.atlassian.FileFixtures.title;
import static dk.mathmagicians.archie.atlassian.Trench.BROKEN_IN_TWO;
import static dk.mathmagicians.archie.atlassian.Trench.CUT;
import static dk.mathmagicians.archie.atlassian.Trench.DEEP;
import static dk.mathmagicians.archie.atlassian.Trench.DEEPER;
import static dk.mathmagicians.archie.atlassian.Trench.DRAWN;
import static dk.mathmagicians.archie.atlassian.Trench.EVERY_RUNG;
import static dk.mathmagicians.archie.atlassian.Trench.EXAMPLE;
import static dk.mathmagicians.archie.atlassian.Trench.LADDER;
import static dk.mathmagicians.archie.atlassian.Trench.PAGES;
import static dk.mathmagicians.archie.atlassian.Trench.PUMP;
import static dk.mathmagicians.archie.atlassian.Trench.ROOT;
import static dk.mathmagicians.archie.atlassian.Trench.RUNGS;
import static dk.mathmagicians.archie.atlassian.Trench.THE_HASH_OF_ANOTHER_TEXT;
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
import org.junit.jupiter.params.provider.ValueSource;

/// The invariant of a round trip: a page a push wrote, which nobody edited in Confluence, is pulled
/// as its file, character by character.
class RoundTripTest {

    @TempDir Path folder;

    /// The Markdown a pull reads of the page, as a push of the file wrote it.
    private static String pulledAsPushed(Path repository, Path file) {
        return pulled(repository, file, UnaryOperator.identity());
    }

    /// The Markdown a pull reads of the page a push of the file wrote, and a colleague edited in
    /// Confluence since.
    private static String pulled(Path repository, Path file, UnaryOperator<String> edited) {
        return thePullOf(repository, file, edited).markdown(LADDER.id(), file);
    }

    /// What `diff` prints of the page a push of the file wrote, and a colleague edited in
    /// Confluence since: nothing where the page says what its file says.
    private String diffed(Path repository, Path file, UnaryOperator<String> edited)
            throws IOException {
        Path sides = Files.createTempDirectory(folder, null);
        Printed out = new Printed();

        thePullOf(repository, file, edited)
                .sideBySide(LADDER.id(), file, file.getFileName(), sides);
        Pull.difference(sides, out.stream());

        return out.text();
    }

    /// The pull of the pages of the repository, on a site that holds the page of the file as a push
    /// wrote it, and a colleague edited it since.
    private static Pull thePullOf(Path repository, Path file, UnaryOperator<String> edited) {
        Settings settings = Settings.of(repository);
        StandInSite confluence = new StandInSite();
        ConfluenceFixtures there = new ConfluenceFixtures(confluence);
        Storage storage = Confluence.storage(repository, settings.path(Confluence.PAGES));
        String pushed =
                Plan.stamped(storage.render(file), ConfluenceFixtures.WRITTEN_ON.format(Plan.DAY));
        ConfluenceFixtures.There page = there.has(LADDER.atTheTop());
        page.title = Pages.title(file);
        page.storage = edited.apply(pushed);
        there.answer();
        Pull pull =
                new Pull(
                        confluence,
                        Confluence.people(repository),
                        settings.value(Confluence.HOST),
                        Storage.sizes(settings.byName(Confluence.SIZES)));
        return pull.of(storage);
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
                        Trench.STILL_TO_FILL_IN),
                Arguments.of(
                        "an anchor keeps its place, after the words of its heading",
                        FileFixtures.heading(Trench.WHY + FileFixtures.anchor(Trench.THE_RUNG))),
                Arguments.of(
                        "a link to an anchor keeps its line",
                        FileFixtures.link(
                                Trench.THE_WAY_OUT, FileFixtures.anchorOf("", Trench.THE_RUNG))),
                Arguments.of(
                        "a fence in a fold names its file, and holds nothing",
                        lines(
                                Markdown.FOLD,
                                Markdown.SUMMARY.formatted(LADDER.name()),
                                "",
                                FileFixtures.naming(Trench.YAML, RUNGS),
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
        Files.writeString(pages.resolve(RUNGS), file(Trench.OF_THE_RUNGS));
        Files.writeString(pages.resolve(DRAWN), file(Trench.OF_AN_SVG));
        return Files.writeString(
                pages.resolve(md(LADDER.folder())), file(title(LADDER.title()), "", holds));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("whatAFileHoldsAndTheRuleThatKeepsIt")
    void whatAFileHoldsIsPulledAsTheFileHoldsIt(String rule, Object holds) throws IOException {
        Path ladder = theLadder(holds);

        assertEquals(page(ladder), pulledAsPushed(folder, ladder));
    }

    @ParameterizedTest
    @MethodSource("thePagesOfTheExample")
    void aPageOfTheExampleHasNoLineInADiffAfterAPush(Path file) throws IOException {
        assertEquals("", diffed(EXAMPLE, file, UnaryOperator.identity()));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("whatAFileHoldsAndTheRuleThatKeepsIt")
    void whatAFileHoldsHasNoLineInADiffAfterAPush(String rule, Object holds) throws IOException {
        Path ladder = theLadder(holds);

        assertEquals("", diffed(folder, ladder, UnaryOperator.identity()));
    }

    @Test
    void aDiffOfAPageWhoseFileChangedShowsTheLinesThatChangedAndNoOther() throws IOException {
        Path ladder = theLadder(lines(BROKEN_IN_TWO, "", DEEPER));

        String diff = diffed(folder, ladder, pushed -> pushed.replace(DEEPER, DEEP));

        assertEquals(List.of(goes(DEEP), comes(DEEPER)), FileFixtures.changed(diff));
    }

    @Test
    void aPullChangesTheBlockAColleagueEditedAndLeavesTheOthersAsTheFileWritesThem()
            throws IOException {
        Path ladder = theLadder(lines(BROKEN_IN_TWO, "", DEEP));

        String pulled = pulled(folder, ladder, pushed -> pushed.replace(DEEP, DEEPER));

        assertEquals(file(title(LADDER.title()), "", BROKEN_IN_TWO, "", DEEPER), pulled);
    }

    @Test
    void aPullOfAQuoteAColleagueEditedKeepsItOneQuoteWithItsEmptyLineAndItsList()
            throws IOException {
        List<String> theSteps = List.of("", item(CUT), item(PUMP));
        Path ladder = theLadder(quote(DEEP, theSteps));

        String pulled = pulled(folder, ladder, pushed -> pushed.replace(DEEP, DEEPER));

        assertEquals(file(title(LADDER.title()), "", quote(DEEPER, theSteps)), pulled);
    }

    /// The marks, typed here: that a paragraph a colleague opens with one is pushed back as that
    /// paragraph is what the test proves, with the backslash a colleague typed before one.
    @ParameterizedTest
    @ValueSource(strings = {"-", "2.", "#", ">", "|", "\\-", "2\\."})
    void aParagraphAColleagueOpensWithWhatOpensABlockIsPushedBackAsThatParagraph(String mark)
            throws IOException {
        Path ladder = theLadder(DEEP);
        String theirs = StorageFixtures.escaped(String.join(" ", mark, DEEP));
        Storage storage = Confluence.storage(folder, Settings.of(folder).path(Confluence.PAGES));

        Files.writeString(ladder, pulled(folder, ladder, pushed -> pushed.replace(DEEP, theirs)));

        assertEquals(paragraph(theirs), storage.render(ladder));
    }

    @Test
    void aPushFromARepositoryWithoutACacheLeavesAMentionOfThePageAMention() throws IOException {
        theLadder(Trench.digsDeeper(GRETA.name()));
        StandInSite confluence = new StandInSite();
        ConfluenceFixtures there = new ConfluenceFixtures(confluence);
        String greta = mention(GRETA.account());
        ConfluenceFixtures.There page = there.has(LADDER.numbered(ROOT).atTheTop());
        page.hash = THE_HASH_OF_ANOTHER_TEXT;
        page.storage = paragraph(Trench.digs(greta));
        there.answer();
        confluence.answersTo(Site.POST, Pull.USERS, theSiteNames(GRETA.shown()));

        Confluence.sync(folder, confluence, new Printed().stream(), false, null, Confluence.PUSH);

        String written =
                confluence.sent.stream()
                        .filter(one -> one.path().equals(Plan.PAGE.formatted(ROOT)))
                        .map(ConfluenceFixtures::storageOf)
                        .findFirst()
                        .orElse("");
        assertTrue(written.contains(greta), written);
        assertEquals(Map.of(GRETA.name(), GRETA.account()), People.of(folder.resolve(Cache.FILE)));
    }
}
