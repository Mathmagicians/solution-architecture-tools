package dk.mathmagicians.archie;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SettingsTest {

    @TempDir Path folder;

    private Settings settings(String yaml) throws IOException {
        Files.writeString(folder.resolve(Init.SETTINGS), yaml);
        return Settings.of(folder);
    }

    @ParameterizedTest
    @ValueSource(strings = {"confluence", "jira", "slidev", "diagrams", "brief"})
    void aSectionThatNeedsSomethingOutsideTheToolIsOffAsTheToolComes(String section) {
        assertFalse(Settings.ofOrDefaults(folder).on(section));
    }

    @ParameterizedTest
    @ValueSource(strings = {"diagrams.image", "diagrams.mermaid-image"})
    void anImageTheToolPullsIsNamedByItsTagAndTheDigestOfThatTag(String setting) {
        String image = Settings.ofOrDefaults(folder).value(setting);

        assertTrue(image.matches("[a-z0-9./-]+:[\\w.-]+@sha256:[0-9a-f]{64}"), image);
    }

    @Test
    void theValuesASettingNamesAreTheToolsWithTheOnesOfTheFileOverThem() throws IOException {
        Settings settings = settings("confluence:\n  sizes:\n    sm: 32\n    thumb: 24\n");

        assertEquals(
                Map.of("sm", "32", "md", "320", "lg", "640", "thumb", "24"),
                settings.byName("confluence.sizes"));
    }

    @Test
    void aSectionIsOnWithItsLine() throws IOException {
        Settings settings = settings("slidev:\n  enabled: true\n");

        assertTrue(settings.on("slidev"));
        assertFalse(settings.on("diagrams"));
        assertDoesNotThrow(() -> settings.needs("slidev"));
    }

    @Test
    void aSectionThatIsNamedWithoutItsLineIsOff() throws IOException {
        assertFalse(settings("slidev:\n  port: 4000\n").on("slidev"));
    }

    @Test
    void theRefusalOfASectionThatIsOffNamesTheCommandThatTurnsItOn() throws IOException {
        Settings settings = settings("slidev:\n  enabled: false\n");

        Refused refused = assertThrows(Refused.class, () -> settings.needs("slidev"));

        assertEquals(Settings.OFF.formatted("slidev"), refused.getMessage());
    }

    /// The line goes into `.archie` of the invented home folder.
    private Settings settings(String yaml, String line) throws IOException {
        Files.writeString(folder.resolve(Init.SETTINGS), yaml);
        AccountTest.own(Files.createDirectories(AccountTest.home(folder)), line);
        return Settings.of(folder, AccountTest.of(folder));
    }

    @Test
    void aLineOfThePersonTurnsOffASectionTheRepositoryHasOn() throws IOException {
        Settings settings = settings("jira:\n  enabled: true\n", "JIRA_ENABLED=false\n");

        assertFalse(settings.on("jira"));
        assertEquals(
                Settings.LINE.formatted("JIRA_ENABLED", "false", Account.OF_THE_HOME_FOLDER),
                settings.person("jira"));
    }

    @Test
    void aLineOfThePersonTurnsOnASectionTheRepositoryHasOff() throws IOException {
        Settings settings = settings("jira:\n  enabled: false\n", "JIRA_ENABLED=true\n");

        assertTrue(settings.on("jira"));
        assertDoesNotThrow(() -> settings.needs("jira"));
    }

    @Test
    void withoutALineOfThePersonTheRepositorySaysIt() throws IOException {
        Settings settings = settings("jira:\n  enabled: true\n", "JIRA_USER=greta\n");

        assertTrue(settings.on("jira"));
        assertNull(settings.person("jira"));
    }

    @Test
    void theRefusalOfASectionThePersonTurnedOffNamesTheLineAndItsPlace() throws IOException {
        Settings settings = settings("jira:\n  enabled: true\n", "JIRA_ENABLED=false\n");

        Refused refused = assertThrows(Refused.class, () -> settings.needs("jira"));

        assertEquals(
                Settings.OFF_HERE.formatted(
                        "jira",
                        Settings.LINE.formatted(
                                "JIRA_ENABLED", "false", Account.OF_THE_HOME_FOLDER)),
                refused.getMessage());
    }
}
