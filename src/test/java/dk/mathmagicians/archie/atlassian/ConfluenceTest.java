package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.SettingsFixtures.ofASite;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.created;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.logged;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.ofTheSet;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.paragraph;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.version;
import static dk.mathmagicians.archie.atlassian.FileFixtures.betweenTheMarks;
import static dk.mathmagicians.archie.atlassian.FileFixtures.file;
import static dk.mathmagicians.archie.atlassian.FileFixtures.md;
import static dk.mathmagicians.archie.atlassian.FileFixtures.printed;
import static dk.mathmagicians.archie.atlassian.FileFixtures.title;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.results;
import static dk.mathmagicians.archie.atlassian.StandInSite.call;
import static dk.mathmagicians.archie.atlassian.Trench.DEEP;
import static dk.mathmagicians.archie.atlassian.Trench.DEEPER;
import static dk.mathmagicians.archie.atlassian.Trench.DRAFT;
import static dk.mathmagicians.archie.atlassian.Trench.FIVE_RUNGS;
import static dk.mathmagicians.archie.atlassian.Trench.FOUR_RUNGS;
import static dk.mathmagicians.archie.atlassian.Trench.GRETA;
import static dk.mathmagicians.archie.atlassian.Trench.GRETAS_ACCOUNT;
import static dk.mathmagicians.archie.atlassian.Trench.LADDER;
import static dk.mathmagicians.archie.atlassian.Trench.OLAVS_ACCOUNT;
import static dk.mathmagicians.archie.atlassian.Trench.ROOT;
import static dk.mathmagicians.archie.atlassian.Trench.SIX_RUNGS;
import static dk.mathmagicians.archie.atlassian.Trench.THE_LADDER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dk.mathmagicians.archie.Cache;
import dk.mathmagicians.archie.Printed;
import dk.mathmagicians.archie.Refused;
import dk.mathmagicians.archie.Settings;
import dk.mathmagicians.archie.SettingsFixtures;
import dk.mathmagicians.archie.atlassian.Confluence.Tree;
import dk.mathmagicians.archie.atlassian.ConfluenceFixtures.There;
import dk.mathmagicians.archie.atlassian.Plan.Sign;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/// The pages of a repository as sets: what `archie.yaml` names, and what a command of the sync does
/// with each on a site a test stands in for.
class ConfluenceTest {

    /// the two sets of the repository, each named as its folder, and a name no set has
    private static final String BURROW = "burrow";

    private static final String GUILD = "guild";
    private static final String MOLES = "moles";

    /// the page the guild hangs under, the hall under it, and the titles of the three
    private static final String THE_GUILD = "500";

    private static final String THE_HALL = "600";
    private static final String OF_THE_BURROW = "Burrow";
    private static final String OF_THE_GUILD = "Guild";

    /// the hall as a text names it, by the last part of its title
    private static final String THE_HALL_IN_A_TEXT = "The Hall";

    private static final String OF_THE_HALL = OF_THE_GUILD + " | " + THE_HALL_IN_A_TEXT;

    /// the folders of the two pages a set has under its own
    private static final String A_LADDER = "ladder";

    private static final String A_HALL = "hall";

    /// the version a push wrote, and the one of a colleague who edited the page in Confluence since
    private static final String THE_PUSHED_VERSION = "3";

    private static final String A_LATER_VERSION = "4";

    /// what a push left on a page whose file a pull changed since
    private static final String THE_HASH_BEFORE_THE_PULL = "the hash before the pull";

    /// The file of a page that is a folder of its set.
    private static String under(String set, String page) {
        return md(set, page, page);
    }

    @TempDir Path folder;

    private final Printed out = new Printed();
    private final StandInSite confluence = new StandInSite();
    private final ConfluenceFixtures there = new ConfluenceFixtures(confluence);

    /// The settings of a site with its pages on.
    private static SettingsFixtures pagesOn(String... keysAndValues) {
        return ofASite().on(Confluence.COMMAND, keysAndValues);
    }

    /// A set of pages as `archie.yaml` names it: its folder, and its page.
    private static SettingsFixtures set(SettingsFixtures settings, String name, String page) {
        return settings.set(
                Confluence.PAGES, name, Settings.FOLDER, name, Confluence.ROOT_PAGE, page);
    }

    private static SettingsFixtures theBurrowAndTheGuild() {
        return set(set(pagesOn(), BURROW, ROOT), GUILD, THE_GUILD);
    }

    private Settings written(SettingsFixtures settings) throws IOException {
        return settings.in(folder);
    }

    private Tree tree(String name, String page) {
        return new Tree(name, name, folder.resolve(name), page);
    }

    private Path page(String name, String heading) throws IOException {
        Path file = folder.resolve(name);
        Files.createDirectories(file.getParent());
        return Files.writeString(file, file(title(heading)));
    }

    /// Confluence has the page under the parent, as a push of the file of the set left it.
    private There pushed(Tree tree, String id, String parent, Path file) {
        Settings settings = Settings.of(folder);
        Storage storage =
                new Storage(
                        tree.folder(),
                        Confluence.people(folder),
                        "",
                        null,
                        Storage.sizes(settings.byName(Confluence.SIZES)));
        Plan plan =
                new Plan(confluence, storage, tree.folder(), tree.page(), DRAFT, null, null, false);
        return there.has(id, parent, Pages.title(file), plan.hash(file, Plan.images(file)));
    }

    /// The burrow and the guild in their folders, each with its page as a push left it, and under
    /// it a page Confluence does not have: the ladder, and the hall.
    private Path twoSetsWithAPageToCreateEach() throws IOException {
        written(theBurrowAndTheGuild());
        Path burrow = page(md(BURROW, BURROW), OF_THE_BURROW);
        page(under(BURROW, A_LADDER), THE_LADDER);
        Path guild = page(md(GUILD, GUILD), OF_THE_GUILD);
        Path hall = page(under(GUILD, A_HALL), OF_THE_HALL);
        pushed(tree(BURROW, ROOT), ROOT, "", burrow);
        pushed(tree(GUILD, THE_GUILD), THE_GUILD, "", guild);
        there.answer();
        return hall;
    }

    private void sync(boolean force, String named, String... args) {
        Confluence.sync(folder, confluence, out.stream(), force, named, args);
    }

    /// The list of the tree Confluence has: of every set, or of the one named.
    private void listed(String named) {
        sync(false, named, Confluence.LIST);
    }

    private void render(String file) {
        Confluence.run(folder, null, out.stream(), false, null, Confluence.RENDER, file);
    }

    @Test
    void oneFolderIsOneSetOfPagesWithoutAName() throws IOException {
        Settings settings = written(pagesOn(Confluence.PAGES, BURROW, Confluence.ROOT_PAGE, ROOT));

        assertEquals(
                List.of(new Tree(null, BURROW, folder.resolve(BURROW), ROOT)),
                Confluence.trees(settings, null));
    }

    @Test
    void theEntriesOfThePagesAreSetsInTheOrderOfTheFile() throws IOException {
        Settings settings = written(theBurrowAndTheGuild());

        assertEquals(
                List.of(tree(BURROW, ROOT), tree(GUILD, THE_GUILD)),
                Confluence.trees(settings, null));
    }

    @Test
    void aSetWithoutItsPageIsRefusedByTheNameOfItsSetting() throws IOException {
        Settings settings =
                written(
                        set(pagesOn(), BURROW, ROOT)
                                .set(Confluence.PAGES, GUILD, Settings.FOLDER, GUILD));

        Refused refused = assertThrows(Refused.class, () -> Confluence.trees(settings, null));

        String setting = Settings.own(Confluence.PAGES, GUILD, Confluence.ROOT_PAGE);
        assertTrue(refused.getMessage().contains(setting), refused.getMessage());
    }

    @Test
    void theRootPageOfOneFolderBesideTheSetsIsRefused() throws IOException {
        Settings settings =
                written(set(set(pagesOn(Confluence.ROOT_PAGE, ROOT), BURROW, ROOT), GUILD, ROOT));

        Refused refused = assertThrows(Refused.class, () -> Confluence.trees(settings, null));

        assertEquals(
                Confluence.ITS_OWN_PAGE.formatted(Confluence.ROOT_PAGE, Confluence.PAGES),
                refused.getMessage());
    }

    @Test
    void theFlagNamesTheOneSetACommandWorksOn() throws IOException {
        Settings settings = written(theBurrowAndTheGuild());

        assertEquals(List.of(tree(GUILD, THE_GUILD)), Confluence.trees(settings, GUILD));
    }

    @Test
    void aNameNoSetHasIsRefusedWithTheNamesThereAre() throws IOException {
        Settings settings = written(theBurrowAndTheGuild());

        Refused refused = assertThrows(Refused.class, () -> Confluence.trees(settings, MOLES));

        assertEquals(
                Confluence.NO_SET.formatted(
                        MOLES, Confluence.PAGES, String.join(Issues.AND, BURROW, GUILD)),
                refused.getMessage());
    }

    @Test
    void aNameWhereThePagesAreOneFolderIsRefused() throws IOException {
        Settings settings = written(pagesOn(Confluence.PAGES, BURROW, Confluence.ROOT_PAGE, ROOT));

        Refused refused = assertThrows(Refused.class, () -> Confluence.trees(settings, GUILD));

        assertEquals(
                Confluence.NOT_NAMED.formatted(BURROW, Confluence.PAGES_FLAG, Confluence.PAGES),
                refused.getMessage());
    }

    @Test
    void aCheckAsksForThePageOfEachSet() throws IOException {
        Settings settings = written(theBurrowAndTheGuild());

        assertEquals(List.of(ROOT, THE_GUILD), Confluence.rootPages(settings));
    }

    @Test
    void aRenderTakesTheNamesOfTheSetWhoseFolderHoldsTheFile() throws IOException {
        written(theBurrowAndTheGuild());
        page(under(GUILD, A_HALL), OF_THE_HALL);
        String guild = md(GUILD, GUILD);
        Files.writeString(
                folder.resolve(guild),
                file(title(OF_THE_GUILD), "", "We meet in %s.".formatted(THE_HALL_IN_A_TEXT)));

        render(guild);

        assertTrue(out.text().contains(OF_THE_HALL), out.text());
    }

    @Test
    void aRenderOfAFileInNoFolderOfASetIsRefused() throws IOException {
        written(theBurrowAndTheGuild());
        String elsewhere = page(md(MOLES, MOLES), MOLES).toString();

        Refused refused = assertThrows(Refused.class, () -> render(elsewhere));

        assertEquals(
                Confluence.IN_NO_SET.formatted(elsewhere, Confluence.PAGES), refused.getMessage());
    }

    @Test
    void aListPrintsTheTreeOfEachSetUnderItsNameAndSendsNothing() throws IOException {
        twoSetsWithAPageToCreateEach();
        // a page of a colleague under the guild, which no file names
        String theCellar = OF_THE_GUILD + " | The Cellar";
        there.has(THE_HALL, THE_GUILD, theCellar, null);
        there.answer();

        listed(null);

        assertEquals(
                ofTheSet(BURROW)
                        + printed(ConfluenceFixtures.listed(Sign.SAME, 0, ROOT, OF_THE_BURROW))
                        + ofTheSet(GUILD)
                        + printed(
                                ConfluenceFixtures.listed(Sign.SAME, 0, THE_GUILD, OF_THE_GUILD),
                                ConfluenceFixtures.listed(Sign.NOT_OURS, 1, THE_HALL, theCellar)),
                out.text());
        assertEquals(List.of(), confluence.sent);
    }

    @Test
    void thePeopleOfEverySetAreTheCacheBesideTheSettings() throws IOException {
        written(theBurrowAndTheGuild());

        assertEquals(folder.resolve(Cache.FILE), Confluence.people(folder));
    }

    @Test
    void aStatusPrintsTheLinesOfEachSetUnderItsNameInTheOrderOfTheFile() throws IOException {
        twoSetsWithAPageToCreateEach();

        sync(false, null, Confluence.STATUS);

        assertEquals(
                ofTheSet(BURROW) + created(THE_LADDER) + ofTheSet(GUILD) + created(OF_THE_HALL),
                out.text());
    }

    @Test
    void aStatusOfOneSetAsksNothingOfAnother() throws IOException {
        twoSetsWithAPageToCreateEach();

        sync(false, GUILD, Confluence.STATUS);

        assertEquals(ofTheSet(GUILD) + created(OF_THE_HALL), out.text());
        assertFalse(
                confluence.asked.contains(Plan.PAGE.formatted(ROOT)), confluence.asked::toString);
    }

    @Test
    void aStatusOfAFileIsOfThePageInTheSetWhoseFolderHoldsIt() throws IOException {
        twoSetsWithAPageToCreateEach();

        sync(false, null, Confluence.STATUS, under(GUILD, A_HALL));

        assertEquals(ofTheSet(GUILD) + created(OF_THE_HALL), out.text());
    }

    @Test
    void aFileInNoFolderOfASetIsRefused() throws IOException {
        twoSetsWithAPageToCreateEach();
        String elsewhere = md(MOLES, MOLES);

        Refused refused =
                assertThrows(Refused.class, () -> sync(false, null, Confluence.STATUS, elsewhere));

        assertEquals(
                Confluence.IN_NO_SET.formatted(folder.resolve(elsewhere), Confluence.PAGES),
                refused.getMessage());
    }

    @Test
    void aPushWritesNothingInAnySetWhereAPageOfOneWasEditedInConfluence() throws IOException {
        Path hall = twoSetsWithAPageToCreateEach();
        // the hall as a push left it, and edited in Confluence since
        pushed(tree(GUILD, THE_GUILD), THE_HALL, THE_GUILD, hall).version = A_LATER_VERSION;
        there.answer();

        assertThrows(Refused.class, () -> sync(false, null, Confluence.PUSH));

        assertEquals(List.of(), confluence.sent);
    }

    @Test
    void aPushOfOneSetIsNotStoppedByAPageOfAnotherThatWasEditedInConfluence() throws IOException {
        Path hall = twoSetsWithAPageToCreateEach();
        pushed(tree(GUILD, THE_GUILD), THE_HALL, THE_GUILD, hall);
        // the ladder of the burrow as a push left it, and edited in Confluence since
        Path ladder = folder.resolve(under(BURROW, A_LADDER));
        pushed(tree(BURROW, ROOT), LADDER, ROOT, ladder).version = A_LATER_VERSION;
        there.answer();

        sync(false, GUILD, Confluence.PUSH);

        assertEquals(List.of(), confluence.sent);
        assertFalse(
                confluence.asked.contains(Plan.PAGE.formatted(ROOT)), confluence.asked::toString);
    }

    @Test
    void aPullOfOneSetPrintsUnderItsNameThatNoPageWasEdited() throws IOException {
        Path hall = twoSetsWithAPageToCreateEach();
        pushed(tree(GUILD, THE_GUILD), THE_HALL, THE_GUILD, hall);
        there.answer();

        sync(false, GUILD, Confluence.PULL);

        assertEquals(ofTheSet(GUILD) + printed(Plan.NOTHING_TO_PULL), out.text());
    }

    /// The file of the burrow with the lines under its title, in the repository of the two sets.
    private Path theBurrowSays(Object... lines) throws IOException {
        written(theBurrowAndTheGuild());
        Path burrow = page(md(BURROW, BURROW), OF_THE_BURROW);
        return Files.writeString(burrow, file(title(OF_THE_BURROW), "", List.of(lines)));
    }

    /// What a command is refused with over the file a pull left a mark in.
    private static String settled(String refusal, Path file) {
        return refusal.formatted(Markdown.OURS_MARK, Markdown.THEIRS_MARK, file);
    }

    @Test
    void aPullThatLeavesAMarkInAFileEndsRedAndNamesTheFile() throws IOException {
        Path burrow = theBurrowSays(FOUR_RUNGS);
        There page = pushed(tree(BURROW, ROOT), ROOT, "", burrow);
        page.version = A_LATER_VERSION;
        page.storage = paragraph(SIX_RUNGS);
        there.atVersion(ROOT, THE_PUSHED_VERSION, paragraph(FIVE_RUNGS));
        there.answer();

        Refused refused = assertThrows(Refused.class, () -> sync(false, BURROW, Confluence.PULL));

        assertEquals(settled(Confluence.CONFLICT, burrow), refused.getMessage());
        assertEquals(
                file(title(OF_THE_BURROW), "", betweenTheMarks(FOUR_RUNGS, SIX_RUNGS)),
                Files.readString(burrow));
    }

    @Test
    void aPushOfAFileAPullLeftAMarkInIsRefusedAndWritesNothing() throws IOException {
        Path burrow = theBurrowSays(betweenTheMarks(FOUR_RUNGS, SIX_RUNGS));
        pushed(tree(BURROW, ROOT), ROOT, "", burrow).hash = THE_HASH_BEFORE_THE_PULL;
        there.answer();

        Refused refused = assertThrows(Refused.class, () -> sync(false, BURROW, Confluence.PUSH));

        assertEquals(settled(Confluence.MARKED, burrow), refused.getMessage());
        assertEquals(List.of(), confluence.sent);
    }

    /// The burrow, the page its set hangs under, as a push of its file left it; it answers the name
    /// of the file.
    private String theBurrowAsAPushLeftIt() throws IOException {
        written(theBurrowAndTheGuild());
        String burrow = md(BURROW, BURROW);
        pushed(tree(BURROW, ROOT), ROOT, "", page(burrow, OF_THE_BURROW));
        there.answer();
        return burrow;
    }

    @Test
    void aLogPrintsTheVersionsOfAPageTheLatestFirstAndWritesNoPage() throws IOException {
        String burrow = theBurrowAsAPushLeftIt();
        Files.writeString(folder.resolve(Cache.FILE), Trench.people());
        // the site does not say who Olav is
        confluence.answers(
                Plan.VERSIONS.formatted(ROOT),
                results(
                        version(THE_PUSHED_VERSION, OLAVS_ACCOUNT, Trench.MESSAGE),
                        version(A_LATER_VERSION, GRETAS_ACCOUNT, "")));

        sync(false, null, Confluence.LOG, burrow);

        assertEquals(
                ofTheSet(BURROW)
                        + printed(
                                logged(A_LATER_VERSION, GRETA, ""),
                                logged(
                                        THE_PUSHED_VERSION,
                                        People.AT + OLAVS_ACCOUNT,
                                        Trench.MESSAGE)),
                out.text());
        assertEquals(List.of(call(Site.POST, Pull.USERS)), confluence.sentTo());
    }

    @Test
    void aDiffOfTwoVersionsShowsWhatChangedFromTheOneToTheOther() throws IOException {
        String burrow = theBurrowAsAPushLeftIt();
        there.atVersion(ROOT, THE_PUSHED_VERSION, paragraph(DEEP));
        there.atVersion(ROOT, A_LATER_VERSION, paragraph(DEEPER));

        sync(false, null, Confluence.DIFF, THE_PUSHED_VERSION, A_LATER_VERSION, burrow);

        assertTrue(out.text().contains("-" + DEEP), out.text());
        assertTrue(out.text().contains("+" + DEEPER), out.text());
        assertEquals(List.of(), confluence.sent);
    }

    @Test
    void aDiffOfOneVersionShowsItBesideTheFile() throws IOException {
        String burrow = theBurrowAsAPushLeftIt();
        there.atVersion(ROOT, THE_PUSHED_VERSION, paragraph(DEEP));

        sync(false, null, Confluence.DIFF, THE_PUSHED_VERSION, burrow);

        assertTrue(out.text().contains("-" + DEEP), out.text());
        assertEquals(List.of(), confluence.sent);
    }
}
