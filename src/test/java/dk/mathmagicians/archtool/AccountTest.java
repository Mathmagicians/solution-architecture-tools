package dk.mathmagicians.archtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/// What is a person's own, read from `.arch-tool` of the folder and of the home folder, and from
/// the environment.
class AccountTest {

    @TempDir Path folder;
    @TempDir Path home;

    /// Writes `.arch-tool` into a folder, for its owner only where the machine has such
    /// permissions.
    static Path own(Path folder, String content) throws IOException {
        Path file = Files.writeString(folder.resolve(Account.FILE), content);
        if (Files.getFileAttributeView(file, java.nio.file.attribute.PosixFileAttributeView.class)
                != null) {
            Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-------"));
        }
        return file;
    }

    private Account account(Map<String, String> environment) {
        return new Account(folder, home, environment::get);
    }

    @Test
    void aValueIsReadFromTheFileOfTheFolderPastCommentsAndEmptyLines() throws IOException {
        own(folder, "# the approver\n\nADR_APPROVER=@Archie.Diagnome\nJIRA_USER=\n");

        assertEquals("@Archie.Diagnome", account(Map.of()).valueOr("ADR_APPROVER", null));
        assertEquals("nobody", account(Map.of()).valueOr("JIRA_USER", "nobody"));
    }

    @Test
    void theFileOfTheFolderWinsOverTheOneOfTheHomeFolder() throws IOException {
        own(home, "ADR_APPROVER=@Home\nJIRA_USER=greta\n");
        own(folder, "ADR_APPROVER=@Folder\n");

        assertEquals("@Folder", account(Map.of()).valueOr("ADR_APPROVER", null));
        assertEquals("greta", account(Map.of()).valueOr("JIRA_USER", null));
    }

    @Test
    void aVariableOfTheEnvironmentWinsOverBothFiles() throws IOException {
        own(home, "ADR_APPROVER=@Home\n");
        own(folder, "ADR_APPROVER=@Folder\n");

        assertEquals(
                "@Pipeline",
                account(Map.of("ADR_APPROVER", "@Pipeline")).valueOr("ADR_APPROVER", null));
    }

    @Test
    void aNameNoPlaceHasGivesTheOtherValue() {
        assertEquals("other", account(Map.of()).valueOr("ADR_APPROVER", "other"));
    }

    @Test
    void aFileOthersOnTheMachineCanReadIsRefused() throws IOException {
        Path file = own(folder, "ADR_APPROVER=@Folder\n");
        assumeTrue(
                Files.getFileAttributeView(
                                file, java.nio.file.attribute.PosixFileAttributeView.class)
                        != null);
        Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-r--r--"));

        Refused refused =
                assertThrows(Refused.class, () -> account(Map.of()).valueOr("ADR_APPROVER", null));

        assertTrue(refused.getMessage().contains("chmod 600"), refused.getMessage());
    }
}
