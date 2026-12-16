package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.atlassian.Jira.USER;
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
    /// the other value, and the value the account gives for the name: the other one where no place
    /// has one.
    static Stream<Arguments> aNameAndWhereItsValueComesFrom() {
        String inFolder = Adr.APPROVER + "=@Folder\n";
        String inHome = Adr.APPROVER + "=@Home\n" + USER + "=greta\n";
        String other = "other";
        return Stream.of(
                Arguments.of(
                        "a value is read from the file of the folder, past comments and empty"
                                + " lines",
                        Adr.APPROVER,
                        Map.of(),
                        "# the approver\n\n" + inFolder,
                        "",
                        other,
                        "@Folder"),
                Arguments.of(
                        "a name without a value has none",
                        USER,
                        Map.of(),
                        USER + "=\n",
                        "",
                        other,
                        other),
                Arguments.of(
                        "the file of the folder wins over the one of the home folder",
                        Adr.APPROVER,
                        Map.of(),
                        inFolder,
                        inHome,
                        other,
                        "@Folder"),
                Arguments.of(
                        "the file of the home folder gives what the one of the folder has not",
                        USER,
                        Map.of(),
                        inFolder,
                        inHome,
                        other,
                        "greta"),
                Arguments.of(
                        "a variable of the environment wins over both files",
                        Adr.APPROVER,
                        Map.of(Adr.APPROVER, "@Pipeline"),
                        inFolder,
                        inHome,
                        other,
                        "@Pipeline"),
                Arguments.of(
                        "a name no place has gives the other value",
                        Adr.APPROVER,
                        Map.of(),
                        "",
                        "",
                        other,
                        other));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("aNameAndWhereItsValueComesFrom")
    void aValueComesFromTheEnvironmentElseTheFolderElseTheHomeFolder(
            String rule,
            String name,
            Map<String, String> environment,
            String ofTheFolder,
            String ofTheHomeFolder,
            String other,
            String value)
            throws IOException {
        if (!ofTheFolder.isEmpty()) {
            own(folder, ofTheFolder);
        }
        if (!ofTheHomeFolder.isEmpty()) {
            own(home, ofTheHomeFolder);
        }

        assertEquals(value, account(environment).valueOr(name, other));
    }

    @Test
    void thePlaceThatGivesANameItsValueIsNamed() throws IOException {
        own(folder, USER + "=greta\n");
        own(home, Adr.APPROVER + "=@Home\n");
        Account account = account(Map.of("JIRA_ENABLED", "false"));

        assertEquals("the environment", account.placeOf("JIRA_ENABLED"));
        assertEquals(".archie", account.placeOf(USER));
        assertEquals("~/.archie", account.placeOf(Adr.APPROVER));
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
        Path file = own(home, "JIRA_ENABLED=false\n" + Adr.APPROVER + "=@Home\n");

        assertTrue(account(Map.of()).forget(true, "JIRA_ENABLED"));

        assertEquals(Adr.APPROVER + "=@Home\n", Files.readString(file));
    }

    @Test
    void aFileGitTracksIsRefusedSinceItIsInTheRepository() throws IOException {
        Path file = own(folder, Adr.APPROVER + "=@Folder\n");
        Account tracked = new Account(folder, home, name -> null, file::equals);

        Refused refused = assertThrows(Refused.class, () -> tracked.valueOr(Adr.APPROVER, null));

        assertEquals(Account.TRACKED.formatted(file, Account.FILE), refused.getMessage());
    }

    @Test
    void aFileOthersOnTheMachineCanReadIsRefused() throws IOException {
        Path file = own(folder, Adr.APPROVER + "=@Folder\n");
        assumeTrue(Files.getFileAttributeView(file, PosixFileAttributeView.class) != null);
        Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-r--r--"));

        Refused refused =
                assertThrows(Refused.class, () -> account(Map.of()).valueOr(Adr.APPROVER, null));

        assertEquals(Account.READ_BY_OTHERS.formatted(file), refused.getMessage());
    }
}
