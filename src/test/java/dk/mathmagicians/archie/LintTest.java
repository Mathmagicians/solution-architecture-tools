package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.AdrFixtures.path;
import static dk.mathmagicians.archie.AdrFixtures.twoSets;
import static dk.mathmagicians.archie.CommandFixtures.lines;
import static dk.mathmagicians.archie.Gnomes.GUILD;
import static dk.mathmagicians.archie.SettingsFixtures.ANOTHER_WIDTH;
import static dk.mathmagicians.archie.SettingsFixtures.ANYTHING;
import static dk.mathmagicians.archie.SettingsFixtures.A_FOLDER;
import static dk.mathmagicians.archie.SettingsFixtures.A_WIDTH;
import static dk.mathmagicians.archie.SettingsFixtures.HERE;
import static dk.mathmagicians.archie.SettingsFixtures.NOR_THIS;
import static dk.mathmagicians.archie.SettingsFixtures.NOWHERE;
import static dk.mathmagicians.archie.SettingsFixtures.NO_SETTING;
import static dk.mathmagicians.archie.SettingsFixtures.NO_SETTING_AT_THE_TOP;
import static dk.mathmagicians.archie.SettingsFixtures.THUMB;
import static dk.mathmagicians.archie.SettingsFixtures.aSizeOfTheTool;
import static dk.mathmagicians.archie.SettingsFixtures.named;
import static dk.mathmagicians.archie.SettingsFixtures.ofASite;
import static dk.mathmagicians.archie.SettingsFixtures.settings;
import static dk.mathmagicians.archie.SlidevFixtures.ANOTHER_PLACE;
import static dk.mathmagicians.archie.SlidevFixtures.AS_ROOT;
import static dk.mathmagicians.archie.SlidevFixtures.A_USER;
import static dk.mathmagicians.archie.SlidevFixtures.DOCKERFILE;
import static dk.mathmagicians.archie.SlidevFixtures.ITS_BASE;
import static dk.mathmagicians.archie.SlidevFixtures.NAMED_BY_THE_BUILD;
import static dk.mathmagicians.archie.SlidevFixtures.dockerfile;
import static dk.mathmagicians.archie.SlidevFixtures.user;
import static dk.mathmagicians.archie.SourcesFixtures.A_MARK;
import static dk.mathmagicians.archie.SourcesFixtures.A_NUMBER;
import static dk.mathmagicians.archie.SourcesFixtures.ITS_TWO_FACTS;
import static dk.mathmagicians.archie.SourcesFixtures.LADDER;
import static dk.mathmagicians.archie.SourcesFixtures.NO_FACTS;
import static dk.mathmagicians.archie.SourcesFixtures.SHOVEL;
import static dk.mathmagicians.archie.SourcesFixtures.SOURCES;
import static dk.mathmagicians.archie.SourcesFixtures.THE_WAY_OUT;
import static dk.mathmagicians.archie.SourcesFixtures.naming;
import static dk.mathmagicians.archie.SourcesFixtures.remark;
import static dk.mathmagicians.archie.SourcesFixtures.theTwoFacts;
import static dk.mathmagicians.archie.SourcesFixtures.twoFacts;
import static dk.mathmagicians.archie.SourcesFixtures.typed;
import static dk.mathmagicians.archie.SourcesFixtures.typing;
import static dk.mathmagicians.archie.SourcesFixtures.typingABlock;
import static dk.mathmagicians.archie.SourcesFixtures.written;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dk.mathmagicians.archie.atlassian.Anchors;
import dk.mathmagicians.archie.atlassian.Confluence;
import dk.mathmagicians.archie.atlassian.FileFixtures;
import dk.mathmagicians.archie.atlassian.Jira;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class LintTest {

    @TempDir Path folder;

    private final Printed out = new Printed();
    private final Printed err = new Printed();

    private int lint(SettingsFixtures settings) throws IOException {
        return lint(settings.text());
    }

    private int lint(String settings) throws IOException {
        Files.writeString(folder.resolve(Init.SETTINGS), settings);
        return tool().run(Archie.LINT);
    }

    private Archie tool() {
        return new Archie(out.stream(), err.stream(), false, folder, AccountTest.of(folder));
    }

    /// The sources of the folder are linted: the setting names their folder.
    private int lintTheSources() throws IOException {
        return lint(settings().with(Lint.SOURCES, SOURCES));
    }

    /// A finding as it is printed: its line of the settings, the setting, and what fails.
    private static String finding(int line, String setting, String fails) {
        return finding(Init.SETTINGS, line, setting, fails);
    }

    /// A finding of a file: its line, what it is about, and what fails.
    private static String finding(String file, int line, String about, String fails) {
        return lines(Lint.FINDING.formatted(file, line, about, fails));
    }

    /// The settings with what each says, which no test reads: a setting, what it says, and the next
    /// setting.
    private static String[] sayingAnything(String... settings) {
        return Stream.of(settings)
                .flatMap(setting -> Stream.of(setting, ANYTHING))
                .toArray(String[]::new);
    }

    @Test
    void theSettingsAsInitWritesThemHaveNoFinding() {
        Archie tool = tool();
        tool.run(Init.COMMAND);
        out.reset();
        err.reset();

        assertEquals(Archie.OK, tool.run(Archie.LINT), err.text());
        assertEquals("", out.text() + err.text());
    }

    /// The settings the template or the defaults name, a section each.
    static Stream<String> theSettingsOfASection() {
        return Stream.of(
                        ofASite(),
                        settings()
                                .on(
                                        Confluence.COMMAND,
                                        Confluence.ROOT_PAGE,
                                        ANYTHING,
                                        Confluence.DEFAULT_STATUS,
                                        ANYTHING,
                                        Confluence.JIRA_SERVER,
                                        ANYTHING,
                                        Confluence.DRAWIO_MACRO,
                                        ANYTHING,
                                        Confluence.MIRRORED_FILES,
                                        HERE),
                        settings()
                                .section(
                                        Adr.COMMAND,
                                        sayingAnything(
                                                Adr.RECORDS,
                                                Adr.DRAFT,
                                                Adr.IN_REVIEW,
                                                Adr.DECIDED)),
                        settings()
                                .on(
                                        Slidev.SECTION,
                                        sayingAnything(
                                                Slidev.DECKS,
                                                Slidev.PORT,
                                                Slidev.SITE,
                                                Slidev.BASE,
                                                Slidev.EXPORTS)),
                        settings()
                                .on(
                                        Diagrams.SECTION,
                                        sayingAnything(
                                                Diagrams.SOURCES,
                                                Diagrams.DRAWINGS,
                                                Diagrams.PORT,
                                                Diagrams.IMAGE,
                                                Diagrams.MERMAID_IMAGE)),
                        settings().off(Jira.COMMAND, sayingAnything(Jira.PROJECT)),
                        settings()
                                .on(
                                        Brief.SECTION,
                                        sayingAnything(Brief.PROGRAM, Brief.SIZE, Brief.DETAIL)),
                        settings().with(Lint.SOURCES, HERE))
                .map(SettingsFixtures::text);
    }

    @ParameterizedTest
    @MethodSource("theSettingsOfASection")
    void aSettingTheTemplateOrTheDefaultsNameIsKnown(String settings) throws IOException {
        assertEquals(Archie.OK, lint(settings), err.text());
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                Confluence.PAGES,
                Confluence.MIRRORED_FILES,
                Jira.ISSUES,
                Adr.OWN_TEMPLATE,
                Slidev.DOCKERFILE,
                Brief.AI_PROMPT,
                Lint.SOURCES
            })
    void eachSettingThatNamesAFolderOrAFileIsAFindingWhereItIsNotThere(String setting)
            throws IOException {
        assertEquals(Archie.REFUSED, lint(settings().with(setting, NOWHERE)));

        assertEquals(finding(2, setting, Lint.NOT_THERE.formatted(NOWHERE)), err.portable());
    }

    @Test
    void theNamesOfTheFoldersOfTheRecordsAreTheRepositorysOwnAndNoFinding() throws IOException {
        assertEquals(Archie.OK, lint(twoSets()), err.text());
    }

    /// The settings with one set of pages, the guild's, in the folder of its name.
    private static SettingsFixtures aSetOfPages() {
        return settings()
                .section(Confluence.COMMAND)
                .set(
                        Confluence.PAGES,
                        GUILD,
                        Settings.FOLDER,
                        GUILD,
                        Confluence.ROOT_PAGE,
                        ANYTHING);
    }

    @Test
    void theNamesOfTheSetsOfPagesAreTheRepositorysOwnAndNoFinding() throws IOException {
        assertEquals(Archie.OK, lint(aSetOfPages()), err.text());
    }

    @Test
    void theNamesOfTheSizesOfAnImageAreTheRepositorysOwnAndNoFinding() throws IOException {
        SettingsFixtures sizes =
                settings()
                        .section(Confluence.COMMAND)
                        .entries(Confluence.SIZES, aSizeOfTheTool(), A_WIDTH, THUMB, ANOTHER_WIDTH);

        assertEquals(Archie.OK, lint(sizes), err.text());
    }

    @Test
    void thePlacesADeckGetsAFolderAtAreTheRepositorysOwnAndNoFinding() throws IOException {
        SettingsFixtures mounts =
                settings().section(Slidev.SECTION).entries(Slidev.MOUNTS, ANOTHER_PLACE, A_FOLDER);

        assertEquals(Archie.OK, lint(mounts), err.text());
    }

    @Test
    void theRecordsHaveNoLineThatTurnsThemOff() throws IOException {
        assertEquals(Archie.REFUSED, lint(settings().off(Adr.COMMAND)));

        assertEquals(
                finding(2, named(Adr.COMMAND, Settings.ENABLED), Lint.UNKNOWN), err.portable());
    }

    @Test
    void aSettingTheToolDoesNotKnowIsAFindingWithItsLine() throws IOException {
        assertEquals(
                Archie.REFUSED, lint(ofASite().section(Confluence.COMMAND, NO_SETTING, ANYTHING)));

        assertEquals(
                finding(3, named(Confluence.COMMAND, NO_SETTING), Lint.UNKNOWN), err.portable());
    }

    @Test
    void aFolderOrAFileASettingNamesThatIsNotThereIsAFinding() throws IOException {
        Files.createDirectories(folder.resolve(A_FOLDER));
        String under = path(A_FOLDER, NOWHERE);

        assertEquals(
                Archie.REFUSED,
                lint(
                        settings()
                                .section(
                                        Confluence.COMMAND,
                                        Confluence.PAGES,
                                        A_FOLDER,
                                        Confluence.MIRRORED_FILES,
                                        under)
                                .section(Jira.COMMAND, Jira.ISSUES, NOWHERE)));

        assertEquals(
                finding(3, Confluence.MIRRORED_FILES, Lint.NOT_THERE.formatted(under))
                        + finding(5, Jira.ISSUES, Lint.NOT_THERE.formatted(NOWHERE)),
                err.portable());
    }

    /// A page of the folder whose link leads to an anchor no file places: it answers the finding.
    private String aLinkToAnAnchorNoFilePlacesIn(String pages) throws IOException {
        String page = FileFixtures.md(GUILD);
        String leadsTo = FileFixtures.anchorOf("", NOWHERE);
        Files.writeString(
                Files.createDirectories(folder.resolve(pages)).resolve(page),
                FileFixtures.file(
                        FileFixtures.title(GUILD), "", FileFixtures.link(ANYTHING, leadsTo)));
        return finding(path(pages, page), 3, leadsTo, Anchors.NOT_PLACED);
    }

    @Test
    void aLinkOfAPageToAnAnchorNoFilePlacesIsAFindingWithItsFileAndItsLine() throws IOException {
        String finding = aLinkToAnAnchorNoFilePlacesIn(A_FOLDER);

        assertEquals(
                Archie.REFUSED,
                lint(settings().section(Confluence.COMMAND, Confluence.PAGES, A_FOLDER)));

        assertEquals(finding, err.portable());
    }

    @Test
    void aLinkOfAPageOfASetToAnAnchorNoFilePlacesIsAFinding() throws IOException {
        String finding = aLinkToAnAnchorNoFilePlacesIn(GUILD);

        assertEquals(Archie.REFUSED, lint(aSetOfPages()));

        assertEquals(finding, err.portable());
    }

    @Test
    void everyFindingIsPrintedInOneRun() throws IOException {
        assertEquals(
                Archie.REFUSED,
                lint(
                        settings()
                                .top(NO_SETTING_AT_THE_TOP, ANYTHING)
                                .section(
                                        Slidev.SECTION,
                                        Slidev.DOCKERFILE,
                                        NOWHERE,
                                        NOR_THIS,
                                        ANYTHING)));

        assertEquals(3, err.text().lines().count(), err.text());
    }

    /// The Dockerfile of the decks, with these lines after its base, is linted: the setting names
    /// it.
    private int lintTheDockerfile(String... afterItsBase) throws IOException {
        Path file = folder.resolve(DOCKERFILE);
        Files.createDirectories(file.getParent());
        Files.writeString(file, dockerfile(afterItsBase));
        return lint(settings().section(Slidev.SECTION, Slidev.DOCKERFILE, DOCKERFILE));
    }

    @Test
    void aDockerfileOfTheDecksThatNamesNoUserIsAFindingAtItsBase() throws IOException {
        assertEquals(Archie.REFUSED, lintTheDockerfile());

        assertEquals(finding(DOCKERFILE, 1, Dockerfile.FROM, Dockerfile.NO_USER), err.portable());
    }

    static Stream<String> root() {
        return AS_ROOT.stream();
    }

    @ParameterizedTest
    @MethodSource("root")
    void aDockerfileOfTheDecksWhoseLastUserIsRootIsAFindingAtItsLine(String root)
            throws IOException {
        assertEquals(Archie.REFUSED, lintTheDockerfile(user(A_USER), user(root)));

        assertEquals(finding(DOCKERFILE, 3, user(root), Dockerfile.AS_ROOT), err.portable());
    }

    @Test
    void aDockerfileOfTheDecksWhoseLastUserIsAnotherThanRootHasNoFinding() throws IOException {
        assertEquals(Archie.OK, lintTheDockerfile(user(Dockerfile.ROOT), user(A_USER)), err.text());
    }

    @Test
    void aUserTheBuildNamesIsNoFinding() throws IOException {
        assertEquals(Archie.OK, lintTheDockerfile(user(NAMED_BY_THE_BUILD)), err.text());
    }

    @Test
    void aUserOfAStageBeforeTheLastIsNotTheOneAContainerPlaysAs() throws IOException {
        assertEquals(Archie.REFUSED, lintTheDockerfile(user(A_USER), ITS_BASE));

        assertEquals(finding(DOCKERFILE, 3, Dockerfile.FROM, Dockerfile.NO_USER), err.portable());
    }

    @Test
    void anInstructionInSmallLettersIsReadAsInCapitals() throws IOException {
        String user = user(Dockerfile.ROOT).toLowerCase(Locale.ROOT);

        assertEquals(Archie.REFUSED, lintTheDockerfile(user));

        assertEquals(finding(DOCKERFILE, 2, user, Dockerfile.AS_ROOT), err.portable());
    }

    @Test
    void aTextTwoClassesTypeIsAFindingAtTheFirstThatNamesTheSecond() throws IOException {
        String ladder = written(folder, LADDER, typing(LADDER, THE_WAY_OUT));
        String shovel = written(folder, SHOVEL, typing(SHOVEL, A_MARK, THE_WAY_OUT));

        assertEquals(Archie.REFUSED, lintTheSources());

        assertEquals(
                finding(
                        ladder,
                        2,
                        typed(THE_WAY_OUT),
                        Sources.AGAIN.formatted(Sources.PLACE.formatted(shovel, 3))),
                err.portable());
    }

    /// What a class types that says no fact, by the class that types it: a mark, a number, a block,
    /// and what an annotation names.
    static Stream<UnaryOperator<String>> whatSaysNoFact() {
        return Stream.of(
                name -> typing(name, A_MARK),
                name -> typing(name, A_NUMBER),
                name -> typingABlock(name, THE_WAY_OUT),
                name -> naming(name, THE_WAY_OUT));
    }

    @ParameterizedTest
    @MethodSource("whatSaysNoFact")
    void whatSaysNoFactIsNoFindingWhereTwoClassesTypeIt(UnaryOperator<String> typed)
            throws IOException {
        written(folder, LADDER, typed.apply(LADDER));
        written(folder, SHOVEL, typed.apply(SHOVEL));

        assertEquals(Archie.OK, lintTheSources(), err.text());
    }

    @Test
    void aTextTheFileOfTheTwoFactsNamesIsNoFinding() throws IOException {
        written(folder, LADDER, typing(LADDER, THE_WAY_OUT));
        written(folder, SHOVEL, typing(SHOVEL, THE_WAY_OUT));
        theTwoFacts(folder, remark(ANYTHING), twoFacts(THE_WAY_OUT, ITS_TWO_FACTS));

        assertEquals(Archie.OK, lintTheSources(), err.text());
    }

    @Test
    void aLineOfTheTwoFactsWhoseTextStandsInOnePlaceIsAFinding() throws IOException {
        written(folder, LADDER, typing(LADDER, THE_WAY_OUT));
        String twoFacts =
                theTwoFacts(folder, remark(ANYTHING), twoFacts(THE_WAY_OUT, ITS_TWO_FACTS));

        assertEquals(Archie.REFUSED, lintTheSources());

        assertEquals(finding(twoFacts, 2, typed(THE_WAY_OUT), Sources.ONCE), err.portable());
    }

    @Test
    void aLineOfTheTwoFactsThatSaysNoFactsIsAFinding() throws IOException {
        written(folder, LADDER, typing(LADDER, THE_WAY_OUT));
        written(folder, SHOVEL, typing(SHOVEL, THE_WAY_OUT));
        String twoFacts = theTwoFacts(folder, twoFacts(THE_WAY_OUT, NO_FACTS));

        assertEquals(Archie.REFUSED, lintTheSources());

        assertEquals(finding(twoFacts, 1, typed(THE_WAY_OUT), Sources.NO_FACTS), err.portable());
    }

    @Test
    void onAJavaWithoutACompilerTheRefusalSaysSo() {
        Refused refused = assertThrows(Refused.class, () -> Sources.findings(folder, folder, null));

        assertEquals(Sources.NO_COMPILER, refused.getMessage());
    }

    @Test
    void withoutTheFileOfSettingsTheRefusalNamesIt() {
        int code = tool().run(Archie.LINT);

        assertEquals(Archie.REFUSED, code);
        assertTrue(err.text().contains(Init.SETTINGS), err.text());
    }
}
