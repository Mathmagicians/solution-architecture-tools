package dk.mathmagicians.archtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/// `archie init`, in the folder of a repository: the file of settings it writes, and what it leaves
/// alone.
class InitTest {

    @TempDir Path repository;

    private static final String SETTINGS = "archie.yaml";
    private static final String SETTINGS_THAT_ARE_THERE = "host: https://example.atlassian.net\n";
    private static final String APPROVER = "ADR_APPROVER";

    private final Printed out = new Printed();
    private final Printed err = new Printed();

    private int init() {
        return new ArchTool(out.stream(), err.stream(), false, repository).run("init");
    }

    private int init(String named) {
        return Init.run(repository, out.stream(), err.stream(), named);
    }

    /// How the person's name is spelled in an approval, as their own file of the repository says.
    private String approver() {
        return new Account(repository, repository.resolve("home"), name -> null)
                .valueOr(APPROVER, null);
    }

    @Test
    void initWritesTheFileOfSettingsAndPrintsItsName() {
        int code = init();

        assertEquals(ArchTool.OK, code);
        assertTrue(Files.isRegularFile(repository.resolve(SETTINGS)));
        assertEquals(SETTINGS + "\n", out.portable());
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "host:",
                "root-page:",
                "pages:",
                "people:",
                "default-status:",
                "jira-server:",
                "drawio-macro:",
                "project:",
                "issues:"
            })
    void theFileNamesEachSettingUnderACommentThatSaysWhatItIs(String setting) throws IOException {
        init();

        var lines = Files.readAllLines(repository.resolve(SETTINGS));
        int at = indexOfSetting(lines, setting);
        assertTrue(at > 0, setting + " is not in the file");
        assertTrue(lines.get(at - 1).strip().startsWith("#"), setting + " has no comment");
    }

    @Test
    void initSaysWhatComesNextAsAHintNotAsOutput() {
        init();

        assertTrue(printed(err).contains(".archie"), printed(err));
        assertTrue(printed(err).contains("chmod 600"), printed(err));
    }

    @Test
    void theNameGivenAtTheTerminalIsWrittenIntoTheFileOfThePersonAndNotIntoTheSettings()
            throws IOException {
        init(" @Archie.Diagnome ");

        assertEquals("@Archie.Diagnome", approver());
        assertFalse(Files.readString(repository.resolve(SETTINGS)).contains("Diagnome"));
    }

    @Test
    void inARepositoryThatHasItsSettingsAColleagueStillGetsTheFileOfTheirOwn() throws IOException {
        Path settings = repository.resolve(SETTINGS);
        Files.writeString(settings, SETTINGS_THAT_ARE_THERE);

        int code = init("@Greta.Gnome");

        assertEquals(ArchTool.OK, code);
        assertEquals(SETTINGS_THAT_ARE_THERE, Files.readString(settings));
        assertEquals("@Greta.Gnome", approver());
        assertEquals(Account.FILE + "\n", printed(out));
    }

    @Test
    void aFileOfThePersonThatIsThereStaysAsItIsAndTheHintNamesTheLineToAdd() throws IOException {
        Path own = AccountTest.own(repository, "JIRA_USER=greta\n");

        init("@Archie.Diagnome");

        assertEquals("JIRA_USER=greta\n", Files.readString(own));
        assertTrue(printed(err).contains(APPROVER + "=@Archie.Diagnome"), printed(err));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void withoutANameNoFileOfThePersonIsWritten(String name) {
        init(name);

        assertFalse(Files.exists(repository.resolve(Account.FILE)));
    }

    @Test
    void initWritesNoToken() {
        init();

        assertFalse(Files.exists(repository.resolve(Account.FILE)));
    }

    @Test
    void initWhereTheFileIsThereWritesNothingAndEndsRed() throws IOException {
        Path settings = repository.resolve(SETTINGS);
        Files.writeString(settings, SETTINGS_THAT_ARE_THERE);

        int code = init();

        assertEquals(ArchTool.REFUSED, code);
        assertEquals(SETTINGS_THAT_ARE_THERE, Files.readString(settings));
        assertTrue(printed(err).contains(SETTINGS + " is there"), printed(err));
        assertEquals("", printed(out));
    }

    private static int indexOfSetting(java.util.List<String> lines, String setting) {
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).strip().startsWith(setting)) {
                return i;
            }
        }
        return -1;
    }

    private static String printed(Printed printed) {
        return printed.text();
    }
}
