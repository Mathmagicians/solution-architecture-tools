package dk.mathmagicians.archtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/// The command line as a user runs it: what it prints, where, and the code it ends with.
class ArchToolTest {

    private static final String USAGE = "arch-tool <command> <subcommand> [flags] [--] [<file>...]";

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();
    private final ArchTool tool = tool(true);

    private ArchTool tool(boolean onATerminal) {
        return new ArchTool(
                new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8),
                onATerminal,
                Path.of(""));
    }

    @ParameterizedTest
    @ValueSource(strings = {"help", "--help", "-h"})
    void theHelpPrintsTheLogoTheVersionHowToStartAndTheCommands(String spelling) {
        int code = tool.run(spelling);

        assertEquals(ArchTool.OK, code);
        assertTrue(printed(out).startsWith(ArchTool.logo()), printed(out));
        assertTrue(printed(out).contains("arch-tool " + ArchTool.version()), printed(out));
        assertTrue(printed(out).contains("To start"), printed(out));
        assertTrue(printed(out).contains(USAGE), printed(out));
        assertEquals("", printed(err));
    }

    @ParameterizedTest
    @ValueSource(strings = {"help atlassian", "atlassian --help", "atlassian confluence render -h"})
    void theHelpOfACommandSaysItsUsageAndRunsNothing(String line) {
        int code = tool.run(line.split(" "));

        assertEquals(ArchTool.OK, code);
        assertTrue(
                printed(out).contains("arch-tool atlassian <subcommand> [flags] [--] <file>..."),
                printed(out));
        assertEquals("", printed(err));
    }

    @Test
    void aFlagTheToolDoesNotKnowPrintsTheUsageAsAnErrorAndEndsRed() {
        int code = tool.run("atlassian", "confluence", "render", "--fly", "page.md");

        assertEquals(ArchTool.UNKNOWN_COMMAND, code);
        assertTrue(printed(err).startsWith("arch-tool: unknown flag: --fly"), printed(err));
        assertEquals("", printed(out));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "adr edit 999 --approver @Archie.Diagnome",
                "adr edit --approver=@Archie.Diagnome 999"
            })
    void aFlagWithAValueIsNoWordOfTheCommand(String line) {
        int code = tool.run(line.split(" "));

        // the flag is read and the command runs: it is refused for the record no folder has
        assertEquals(ArchTool.REFUSED, code);
        assertEquals("arch-tool: no record has the number 999\n", printed(err));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "slidev up",
                "slidev check",
                "slidev down",
                "slidev export",
                "slidev build",
                "atlassian confluence status",
                "atlassian confluence pull",
                "atlassian confluence push",
                "atlassian jira status",
                "atlassian jira push"
            })
    void aCommandThatIsNotBuiltYetSaysSoAndEndsRed(String line) {
        int code = tool.run(line.split(" "));

        assertEquals(ArchTool.REFUSED, code);
        assertEquals(
                "arch-tool: Archie is too busy digging an IT project out of a trench to have"
                        + " finished `arch-tool "
                        + line
                        + "`. It is on the roadmap.\n",
                printed(err));
        assertEquals("", printed(out));
    }

    @Test
    void theHelpOfSlidesSaysThatDockerIsNeededAndWhereTheImageComesFrom() {
        int code = tool.run("slidev", "--help");

        assertEquals(ArchTool.OK, code);
        assertTrue(printed(out).contains("you need Docker installed"), printed(out));
        assertTrue(printed(out).contains("slidev.dockerfile"), printed(out));
        assertTrue(printed(out).contains("up <deck>:"), printed(out));
    }

    @Test
    void afterTwoDashesAWordIsAFileEvenWhenItStartsWithADash() {
        int code = tool.run("atlassian", "jira", "render", "--", "--help");

        assertEquals(ArchTool.REFUSED, code);
        assertEquals("arch-tool: --help is no file\n", printed(err));
    }

    @Test
    void theLogoSaysWhatTheToolBrings() {
        assertTrue(
                ArchTool.logo()
                        .contains(
                                "Hello, I am Archie Diagnome, a command line for a solution architect."),
                ArchTool.logo());
        for (String line :
                new String[] {
                    "I support you to graciously navigate your stakeholders:",
                    "- the developers and their Jira tickets",
                    "- the architecture decision records, that document your wisdom over time",
                    "- documentation kept fresh in Confluence",
                    "- slideware for those approval meetings with IT boards",
                    "all with a unix style command line and a git based flow."
                }) {
            assertTrue(ArchTool.logo().contains(line), ArchTool.logo());
        }
    }

    @Test
    void theHelpThatIsPipedStartsWithTheNameAndTheVersionAndHoldsNoLogo() {
        int code = tool(false).run("help");

        assertEquals(ArchTool.OK, code);
        assertTrue(printed(out).startsWith("arch-tool " + ArchTool.version()), printed(out));
        assertTrue(printed(out).contains("Navigate your stakeholders graciously"), printed(out));
        assertTrue(printed(out).contains(USAGE), printed(out));
    }

    @Test
    void noCommandPrintsTheHelp() {
        int code = tool.run();
        String none = printed(out);
        out.reset();
        tool.run("help");

        assertEquals(ArchTool.OK, code);
        assertEquals(printed(out), none);
    }

    @ParameterizedTest
    @ValueSource(strings = {"--version", "version"})
    void versionPrintsTheNameAndTheVersionOfTheBuild(String spelling) {
        int code = tool.run(spelling);

        assertEquals(ArchTool.OK, code);
        assertTrue(
                printed(out).matches("arch-tool \\d+\\.\\d+\\.\\d+(-SNAPSHOT)?\\R"), printed(out));
    }

    @Test
    void aCommandTheToolDoesNotKnowPrintsTheUsageAsAnErrorWithoutTheLogoAndEndsRed() {
        int code = tool.run("fly");

        assertEquals(ArchTool.UNKNOWN_COMMAND, code);
        assertTrue(
                printed(err).startsWith("arch-tool: 'fly' is no command of arch-tool"),
                printed(err));
        assertTrue(printed(err).contains(USAGE), printed(err));
        assertTrue(!printed(err).contains(ArchTool.logo()), printed(err));
        assertEquals("", printed(out));
    }

    private static String printed(ByteArrayOutputStream stream) {
        return stream.toString(StandardCharsets.UTF_8);
    }
}
