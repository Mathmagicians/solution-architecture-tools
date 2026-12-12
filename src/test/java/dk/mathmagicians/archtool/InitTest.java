package dk.mathmagicians.archtool;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/// `arch-tool init`, in the folder of a repository: the file of settings it writes, and what it
/// leaves alone.
class InitTest {

    @TempDir Path repository;

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();

    private int init() {
        return new ArchTool(
                        new PrintStream(out, true, StandardCharsets.UTF_8),
                        new PrintStream(err, true, StandardCharsets.UTF_8),
                        false,
                        repository)
                .run("init");
    }

    @Test
    void initWritesTheFileOfSettingsAndPrintsItsName() {
        int code = init();

        assertEquals(ArchTool.OK, code);
        assertTrue(Files.isRegularFile(repository.resolve("arch-tool.yaml")));
        assertEquals("arch-tool.yaml\n", printed(out).replace("\r\n", "\n"));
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

        var lines = Files.readAllLines(repository.resolve("arch-tool.yaml"));
        int at = indexOfSetting(lines, setting);
        assertTrue(at > 0, setting + " is not in the file");
        assertTrue(lines.get(at - 1).strip().startsWith("#"), setting + " has no comment");
    }

    @Test
    void initSaysWhatComesNextAsAHintNotAsOutput() {
        init();

        assertTrue(printed(err).contains(".arch-tool"), printed(err));
        assertTrue(printed(err).contains("chmod 600"), printed(err));
    }

    @Test
    void theNameGivenAtTheTerminalIsWrittenIntoTheFileOfThePersonAndNotIntoTheSettings()
            throws IOException {
        Init.run(repository, stream(out), stream(err), " @Archie.Diagnome ");

        assertEquals(
                "@Archie.Diagnome",
                new Account(repository, repository.resolve("home"), name -> null)
                        .valueOr("ADR_APPROVER", null));
        assertFalse(Files.readString(repository.resolve("arch-tool.yaml")).contains("Diagnome"));
    }

    @Test
    void aFileOfThePersonThatIsThereStaysAsItIsAndTheHintNamesTheLineToAdd() throws IOException {
        Path own = AccountTest.own(repository, "JIRA_USER=greta\n");

        Init.run(repository, stream(out), stream(err), "@Archie.Diagnome");

        assertEquals("JIRA_USER=greta\n", Files.readString(own));
        assertTrue(printed(err).contains("ADR_APPROVER=@Archie.Diagnome"), printed(err));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void withoutANameNoFileOfThePersonIsWritten(String name) {
        Init.run(repository, stream(out), stream(err), name);

        assertFalse(Files.exists(repository.resolve(".arch-tool")));
    }

    private static PrintStream stream(ByteArrayOutputStream bytes) {
        return new PrintStream(bytes, true, StandardCharsets.UTF_8);
    }

    @Test
    void initWritesNoToken() {
        init();

        assertFalse(Files.exists(repository.resolve(".arch-tool")));
    }

    @Test
    void initWhereTheFileIsThereWritesNothingAndEndsRed() throws IOException {
        Path settings = repository.resolve("arch-tool.yaml");
        Files.writeString(settings, "host: https://example.atlassian.net\n");
        byte[] before = Files.readAllBytes(settings);

        int code = init();

        assertEquals(ArchTool.REFUSED, code);
        assertArrayEquals(before, Files.readAllBytes(settings));
        assertTrue(printed(err).contains("arch-tool.yaml is there"), printed(err));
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

    private static String printed(ByteArrayOutputStream stream) {
        return stream.toString(StandardCharsets.UTF_8);
    }
}
