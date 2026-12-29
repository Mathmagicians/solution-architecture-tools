package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.AccountFixtures.A_USER;
import static dk.mathmagicians.archie.AccountFixtures.FOR_ITS_OWNER;
import static dk.mathmagicians.archie.AccountFixtures.HOME;
import static dk.mathmagicians.archie.AccountFixtures.MINE;
import static dk.mathmagicians.archie.AccountFixtures.NAMED_AT_HOME;
import static dk.mathmagicians.archie.AccountFixtures.NAMED_BY_A_PIPELINE;
import static dk.mathmagicians.archie.AccountFixtures.NAMED_IN_THE_FOLDER;
import static dk.mathmagicians.archie.AccountFixtures.OFF;
import static dk.mathmagicians.archie.AccountFixtures.ON;
import static dk.mathmagicians.archie.AccountFixtures.OTHER;
import static dk.mathmagicians.archie.AccountFixtures.READ_BY_OTHERS;
import static dk.mathmagicians.archie.AccountFixtures.TURNS_THE_ISSUES;
import static dk.mathmagicians.archie.AccountFixtures.comment;
import static dk.mathmagicians.archie.AdrFixtures.line;
import static dk.mathmagicians.archie.AdrFixtures.lines;
import static dk.mathmagicians.archie.atlassian.Jira.TOKEN;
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
            Files.setPosixFilePermissions(file, PosixFilePermissions.fromString(FOR_ITS_OWNER));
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
        return folder.resolve(HOME);
    }

    private Account account(Map<String, String> environment) {
        return new Account(folder, home, environment::get);
    }

    /// A name, what the environment, the file of the folder, and the file of the home folder hold,
    /// the other value, and the value the account gives for the name: the other one where no place
    /// has one.
    static Stream<Arguments> aNameAndWhereItsValueComesFrom() {
        String inFolder = lines(line(Adr.APPROVER, NAMED_IN_THE_FOLDER));
        String inHome = lines(line(Adr.APPROVER, NAMED_AT_HOME), line(USER, A_USER));
        return Stream.of(
                Arguments.of(
                        "a value is read from the file of the folder, past comments and empty"
                                + " lines",
                        Adr.APPROVER,
                        Map.of(),
                        lines(comment(MINE), "") + inFolder,
                        "",
                        OTHER,
                        NAMED_IN_THE_FOLDER),
                Arguments.of(
                        "a name without a value has none",
                        USER,
                        Map.of(),
                        lines(line(USER, "")),
                        "",
                        OTHER,
                        OTHER),
                Arguments.of(
                        "the file of the folder wins over the one of the home folder",
                        Adr.APPROVER,
                        Map.of(),
                        inFolder,
                        inHome,
                        OTHER,
                        NAMED_IN_THE_FOLDER),
                Arguments.of(
                        "the file of the home folder gives what the one of the folder has not",
                        USER,
                        Map.of(),
                        inFolder,
                        inHome,
                        OTHER,
                        A_USER),
                Arguments.of(
                        "a variable of the environment wins over both files",
                        Adr.APPROVER,
                        Map.of(Adr.APPROVER, NAMED_BY_A_PIPELINE),
                        inFolder,
                        inHome,
                        OTHER,
                        NAMED_BY_A_PIPELINE),
                Arguments.of(
                        "a name no place has gives the other value",
                        Adr.APPROVER,
                        Map.of(),
                        "",
                        "",
                        OTHER,
                        OTHER));
    }

    @ParameterizedTest(name = Cases.BY_ITS_RULE)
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
        own(folder, lines(line(USER, A_USER)));
        own(home, lines(line(Adr.APPROVER, NAMED_AT_HOME)));
        Account account = account(Map.of(TURNS_THE_ISSUES, OFF));

        assertEquals(Account.ENVIRONMENT, account.placeOf(TURNS_THE_ISSUES));
        assertEquals(Account.FILE, account.placeOf(USER));
        assertEquals(Account.OF_THE_HOME_FOLDER, account.placeOf(Adr.APPROVER));
        assertNull(account.placeOf(TOKEN));
    }

    @Test
    void aLineIsAddedToTheFileOfTheFolderAndEveryOtherLineStays() throws IOException {
        Path file = own(folder, lines(comment(MINE), line(USER, A_USER)));

        assertTrue(account(Map.of()).put(false, TURNS_THE_ISSUES, OFF));

        assertEquals(
                lines(comment(MINE), line(USER, A_USER), line(TURNS_THE_ISSUES, OFF)),
                Files.readString(file));
    }

    @Test
    void aLineThatIsThereGetsTheNewValueAndASecondWriteChangesNothing() throws IOException {
        Path file = own(home, lines(line(TURNS_THE_ISSUES, ON), line(USER, A_USER)));
        Account account = account(Map.of());

        assertTrue(account.put(true, TURNS_THE_ISSUES, OFF));
        assertFalse(account.put(true, TURNS_THE_ISSUES, OFF));

        assertEquals(
                lines(line(TURNS_THE_ISSUES, OFF), line(USER, A_USER)), Files.readString(file));
        assertFalse(Files.exists(folder.resolve(Account.FILE)));
    }

    @Test
    void aFileThatIsNotThereIsWrittenForItsOwnerOnly() throws IOException {
        assertTrue(account(Map.of()).put(true, TURNS_THE_ISSUES, OFF));

        Path file = home.resolve(Account.FILE);
        assertEquals(lines(line(TURNS_THE_ISSUES, OFF)), Files.readString(file));
        assumeTrue(Files.getFileAttributeView(file, PosixFileAttributeView.class) != null);
        assertEquals(
                FOR_ITS_OWNER, PosixFilePermissions.toString(Files.getPosixFilePermissions(file)));
    }

    @Test
    void aLineIsTakenOutOfTheFileOfTheHomeFolderToo() throws IOException {
        Path file =
                own(home, lines(line(TURNS_THE_ISSUES, OFF), line(Adr.APPROVER, NAMED_AT_HOME)));

        assertTrue(account(Map.of()).forget(true, TURNS_THE_ISSUES));

        assertEquals(lines(line(Adr.APPROVER, NAMED_AT_HOME)), Files.readString(file));
    }

    @Test
    void aFileGitTracksIsRefusedSinceItIsInTheRepository() throws IOException {
        Path file = own(folder, lines(line(Adr.APPROVER, NAMED_IN_THE_FOLDER)));
        Account tracked = new Account(folder, home, name -> null, file::equals);

        Refused refused = assertThrows(Refused.class, () -> tracked.valueOr(Adr.APPROVER, null));

        assertEquals(Account.TRACKED.formatted(file, Account.FILE), refused.getMessage());
    }

    @Test
    void aFileOthersOnTheMachineCanReadIsRefused() throws IOException {
        Path file = own(folder, lines(line(Adr.APPROVER, NAMED_IN_THE_FOLDER)));
        assumeTrue(Files.getFileAttributeView(file, PosixFileAttributeView.class) != null);
        Files.setPosixFilePermissions(file, PosixFilePermissions.fromString(READ_BY_OTHERS));

        Refused refused =
                assertThrows(Refused.class, () -> account(Map.of()).valueOr(Adr.APPROVER, null));

        assertEquals(Account.READ_BY_OTHERS.formatted(file), refused.getMessage());
    }
}
