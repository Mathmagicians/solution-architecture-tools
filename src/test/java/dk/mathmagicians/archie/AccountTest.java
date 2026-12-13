package dk.mathmagicians.archie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/// What is a person's own, read from `.archie` of the folder and of the home folder, and from the
/// environment.
class AccountTest {

    private static final String NAME = "ADR_APPROVER";
    private static final String USER = "JIRA_USER";
    private static final String OTHER = "other";

    @TempDir Path folder;
    @TempDir Path home;

    /// Writes `.archie` into a folder, for its owner only where the machine has such permissions.
    static Path own(Path folder, String content) throws IOException {
        Path file = Files.writeString(folder.resolve(Account.FILE), content);
        if (Files.getFileAttributeView(file, PosixFileAttributeView.class) != null) {
            Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-------"));
        }
        return file;
    }

    /// An invented person, home folder and all: a test reads no file of the one who runs it.
    static Account of(Path folder) {
        return of(folder, Map.of());
    }

    static Account of(Path folder, Map<String, String> environment) {
        return new Account(folder, home(folder), environment::get);
    }

    static Path home(Path folder) {
        return folder.resolve("home");
    }

    private Account account(Map<String, String> environment) {
        return new Account(folder, home, environment::get);
    }

    /// A name, what the environment, the file of the folder, and the file of the home folder hold,
    /// and the value the account gives for the name; `other` where no place has one.
    static Stream<Arguments> aNameAndWhereItsValueComesFrom() {
        String inFolder = NAME + "=@Folder\n";
        String inHome = NAME + "=@Home\n" + USER + "=greta\n";
        return Stream.of(
                Arguments.of(
                        "a value is read from the file of the folder, past comments and empty"
                                + " lines",
                        NAME,
                        Map.of(),
                        "# the approver\n\n" + inFolder,
                        "",
                        "@Folder"),
                Arguments.of(
                        "a name without a value has none", USER, Map.of(), USER + "=\n", "", OTHER),
                Arguments.of(
                        "the file of the folder wins over the one of the home folder",
                        NAME,
                        Map.of(),
                        inFolder,
                        inHome,
                        "@Folder"),
                Arguments.of(
                        "the file of the home folder gives what the one of the folder has not",
                        USER,
                        Map.of(),
                        inFolder,
                        inHome,
                        "greta"),
                Arguments.of(
                        "a variable of the environment wins over both files",
                        NAME,
                        Map.of(NAME, "@Pipeline"),
                        inFolder,
                        inHome,
                        "@Pipeline"),
                Arguments.of(
                        "a name no place has gives the other value",
                        NAME,
                        Map.of(),
                        "",
                        "",
                        OTHER));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("aNameAndWhereItsValueComesFrom")
    void aValueComesFromTheEnvironmentElseTheFolderElseTheHomeFolder(
            String rule,
            String name,
            Map<String, String> environment,
            String ofTheFolder,
            String ofTheHomeFolder,
            String value)
            throws IOException {
        if (!ofTheFolder.isEmpty()) {
            own(folder, ofTheFolder);
        }
        if (!ofTheHomeFolder.isEmpty()) {
            own(home, ofTheHomeFolder);
        }

        assertEquals(value, account(environment).valueOr(name, OTHER));
    }

    @Test
    void thePlaceThatGivesANameItsValueIsNamed() throws IOException {
        own(folder, USER + "=greta\n");
        own(home, NAME + "=@Home\n");
        Account account = account(Map.of("JIRA_ENABLED", "false"));

        assertEquals("the environment", account.placeOf("JIRA_ENABLED"));
        assertEquals(".archie", account.placeOf(USER));
        assertEquals("~/.archie", account.placeOf(NAME));
        assertNull(account.placeOf("JIRA_API_TOKEN"));
    }

    @Test
    void aLineIsAddedToTheFileOfTheFolderAndEveryOtherLineStays() throws IOException {
        Path file = own(folder, "# mine\n" + USER + "=greta\n");

        assertTrue(account(Map.of()).put(false, "JIRA_ENABLED", "false"));

        assertEquals("# mine\n" + USER + "=greta\nJIRA_ENABLED=false\n", Files.readString(file));
    }

    @Test
    void aLineThatIsThereGetsTheNewValueAndASecondWriteChangesNothing() throws IOException {
        Path file = own(home, "JIRA_ENABLED=true\n" + USER + "=greta\n");
        Account account = account(Map.of());

        assertTrue(account.put(true, "JIRA_ENABLED", "false"));
        assertFalse(account.put(true, "JIRA_ENABLED", "false"));

        assertEquals("JIRA_ENABLED=false\n" + USER + "=greta\n", Files.readString(file));
        assertFalse(Files.exists(folder.resolve(Account.FILE)));
    }

    @Test
    void aFileThatIsNotThereIsWrittenForItsOwnerOnly() throws IOException {
        assertTrue(account(Map.of()).put(true, "JIRA_ENABLED", "false"));

        Path file = home.resolve(Account.FILE);
        assertEquals("JIRA_ENABLED=false\n", Files.readString(file));
        assumeTrue(Files.getFileAttributeView(file, PosixFileAttributeView.class) != null);
        assertEquals(
                "rw-------", PosixFilePermissions.toString(Files.getPosixFilePermissions(file)));
    }

    @Test
    void aLineIsTakenOutOfTheFileOfTheHomeFolderToo() throws IOException {
        Path file = own(home, "JIRA_ENABLED=false\n" + NAME + "=@Home\n");

        assertTrue(account(Map.of()).forget(true, "JIRA_ENABLED"));

        assertEquals(NAME + "=@Home\n", Files.readString(file));
    }

    @Test
    void aFileGitTracksIsRefusedSinceItIsInTheRepository() throws IOException {
        Path file = own(folder, NAME + "=@Folder\n");
        Account tracked = new Account(folder, home, name -> null, file::equals);

        Refused refused = assertThrows(Refused.class, () -> tracked.valueOr(NAME, null));

        assertTrue(refused.getMessage().contains("git rm --cached"), refused.getMessage());
    }

    @Test
    void aFileOthersOnTheMachineCanReadIsRefused() throws IOException {
        Path file = own(folder, NAME + "=@Folder\n");
        assumeTrue(Files.getFileAttributeView(file, PosixFileAttributeView.class) != null);
        Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-r--r--"));

        Refused refused = assertThrows(Refused.class, () -> account(Map.of()).valueOr(NAME, null));

        assertTrue(refused.getMessage().contains("chmod 600"), refused.getMessage());
    }
}
