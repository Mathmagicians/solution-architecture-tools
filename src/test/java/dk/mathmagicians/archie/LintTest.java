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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dk.mathmagicians.archie.atlassian.Confluence;
import dk.mathmagicians.archie.atlassian.Jira;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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

    /// A finding as it is printed: its line of the settings, the setting, and what fails.
    private static String finding(int line, String setting, String fails) {
        return lines(Lint.FINDING.formatted(Init.SETTINGS, line, setting, fails));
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
                                        sayingAnything(Brief.PROGRAM, Brief.SIZE, Brief.DETAIL)))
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
                Brief.AI_PROMPT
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

    @Test
    void theNamesOfTheSetsOfPagesAreTheRepositorysOwnAndNoFinding() throws IOException {
        SettingsFixtures sets =
                settings()
                        .section(Confluence.COMMAND)
                        .set(
                                Confluence.PAGES,
                                GUILD,
                                Settings.FOLDER,
                                GUILD,
                                Confluence.ROOT_PAGE,
                                ANYTHING);

        assertEquals(Archie.OK, lint(sets), err.text());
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

    @Test
    void withoutTheFileOfSettingsTheRefusalNamesIt() {
        int code = tool().run(Archie.LINT);

        assertEquals(Archie.REFUSED, code);
        assertTrue(err.text().contains(Init.SETTINGS), err.text());
    }
}
