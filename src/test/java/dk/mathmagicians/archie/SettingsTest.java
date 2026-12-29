package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.AccountFixtures.A_USER;
import static dk.mathmagicians.archie.AccountFixtures.OFF;
import static dk.mathmagicians.archie.AccountFixtures.ON;
import static dk.mathmagicians.archie.AccountFixtures.TURNS_THE_ISSUES;
import static dk.mathmagicians.archie.AdrFixtures.line;
import static dk.mathmagicians.archie.AdrFixtures.lines;
import static dk.mathmagicians.archie.DiagramsFixtures.PINNED;
import static dk.mathmagicians.archie.SettingsFixtures.ANOTHER_WIDTH;
import static dk.mathmagicians.archie.SettingsFixtures.A_PORT;
import static dk.mathmagicians.archie.SettingsFixtures.A_WIDTH;
import static dk.mathmagicians.archie.SettingsFixtures.THUMB;
import static dk.mathmagicians.archie.SettingsFixtures.aSizeOfTheTool;
import static dk.mathmagicians.archie.SettingsFixtures.settings;
import static dk.mathmagicians.archie.SettingsFixtures.sizesOfTheTool;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dk.mathmagicians.archie.atlassian.Confluence;
import dk.mathmagicians.archie.atlassian.Jira;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class SettingsTest {

    @TempDir Path folder;

    /// The sections that need something outside the tool.
    static List<String> sections() {
        return InitTest.sections();
    }

    @ParameterizedTest
    @MethodSource("sections")
    void aSectionThatNeedsSomethingOutsideTheToolIsOffAsTheToolComes(String section) {
        assertFalse(Settings.ofOrDefaults(folder).on(section));
    }

    @ParameterizedTest
    @ValueSource(strings = {Diagrams.IMAGE, Diagrams.MERMAID_IMAGE})
    void anImageTheToolPullsIsNamedByItsTagAndTheDigestOfThatTag(String setting) {
        String image = Settings.ofOrDefaults(folder).value(setting);

        assertTrue(image.matches(PINNED), image);
    }

    @Test
    void theValuesASettingNamesAreTheToolsWithTheOnesOfTheFileOverThem() throws IOException {
        Map<String, String> sizes = new HashMap<>(sizesOfTheTool());
        String ofTheTool = aSizeOfTheTool();
        sizes.put(ofTheTool, A_WIDTH);
        sizes.put(THUMB, ANOTHER_WIDTH);

        Settings settings =
                settings()
                        .section(Confluence.COMMAND)
                        .entries(Confluence.SIZES, ofTheTool, A_WIDTH, THUMB, ANOTHER_WIDTH)
                        .in(folder);

        assertEquals(sizes, settings.byName(Confluence.SIZES));
    }

    @Test
    void aSectionIsOnWithItsLine() throws IOException {
        Settings settings = settings().on(Slidev.SECTION).in(folder);

        assertTrue(settings.on(Slidev.SECTION));
        assertFalse(settings.on(Diagrams.SECTION));
        assertDoesNotThrow(() -> settings.needs(Slidev.SECTION));
    }

    @Test
    void aSectionThatIsNamedWithoutItsLineIsOff() throws IOException {
        assertFalse(settings().with(Slidev.PORT, A_PORT).in(folder).on(Slidev.SECTION));
    }

    @Test
    void theRefusalOfASectionThatIsOffNamesTheCommandThatTurnsItOn() throws IOException {
        Settings settings = settings().off(Slidev.SECTION).in(folder);

        Refused refused = assertThrows(Refused.class, () -> settings.needs(Slidev.SECTION));

        assertEquals(Settings.OFF.formatted(Slidev.SECTION), refused.getMessage());
    }

    /// The line goes into `.archie` of the invented home folder.
    private Settings withTheLine(SettingsFixtures ofTheRepository, String line) throws IOException {
        ofTheRepository.in(folder);
        AccountTest.own(Files.createDirectories(AccountTest.home(folder)), lines(line));
        return Settings.of(folder, AccountTest.of(folder));
    }

    @Test
    void aLineOfThePersonTurnsOffASectionTheRepositoryHasOn() throws IOException {
        Settings settings = withTheLine(settings().on(Jira.COMMAND), line(TURNS_THE_ISSUES, OFF));

        assertFalse(settings.on(Jira.COMMAND));
        assertEquals(
                Settings.LINE.formatted(TURNS_THE_ISSUES, OFF, Account.OF_THE_HOME_FOLDER),
                settings.person(Jira.COMMAND));
    }

    @Test
    void aLineOfThePersonTurnsOnASectionTheRepositoryHasOff() throws IOException {
        Settings settings = withTheLine(settings().off(Jira.COMMAND), line(TURNS_THE_ISSUES, ON));

        assertTrue(settings.on(Jira.COMMAND));
        assertDoesNotThrow(() -> settings.needs(Jira.COMMAND));
    }

    @Test
    void withoutALineOfThePersonTheRepositorySaysIt() throws IOException {
        Settings settings = withTheLine(settings().on(Jira.COMMAND), line(Jira.USER, A_USER));

        assertTrue(settings.on(Jira.COMMAND));
        assertNull(settings.person(Jira.COMMAND));
    }

    @Test
    void theRefusalOfASectionThePersonTurnedOffNamesTheLineAndItsPlace() throws IOException {
        Settings settings = withTheLine(settings().on(Jira.COMMAND), line(TURNS_THE_ISSUES, OFF));

        Refused refused = assertThrows(Refused.class, () -> settings.needs(Jira.COMMAND));

        assertEquals(
                Settings.OFF_HERE.formatted(
                        Jira.COMMAND,
                        Settings.LINE.formatted(TURNS_THE_ISSUES, OFF, Account.OF_THE_HOME_FOLDER)),
                refused.getMessage());
    }
}
