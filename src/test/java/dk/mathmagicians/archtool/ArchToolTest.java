package dk.mathmagicians.archtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/// The command line as a user runs it: what it prints, where, and the code it ends with.
class ArchToolTest {

    private static final String USAGE = "archie <command> <subcommand> [flags] [--] [<file>...]";

    private final Printed out = new Printed();
    private final Printed err = new Printed();
    private final ArchTool tool = tool(true);

    private ArchTool tool(boolean onATerminal) {
        return new ArchTool(out.stream(), err.stream(), onATerminal, Path.of(""));
    }

    @ParameterizedTest
    @ValueSource(strings = {"help", "--help", "-h"})
    void theHelpPrintsTheLogoTheVersionHowToStartAndTheCommands(String spelling) {
        int code = tool.run(spelling);

        assertEquals(ArchTool.OK, code);
        assertTrue(printed(out).startsWith(ArchTool.logo()), printed(out));
        assertTrue(printed(out).contains("archie " + ArchTool.version()), printed(out));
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
                printed(out).contains("archie atlassian <subcommand> [flags] [--] <file>..."),
                printed(out));
        assertEquals("", printed(err));
    }

    @Test
    void aFlagTheToolDoesNotKnowPrintsTheUsageAsAnErrorAndEndsRed() {
        int code = tool.run("atlassian", "confluence", "render", "--fly", "page.md");

        assertEquals(ArchTool.UNKNOWN_COMMAND, code);
        assertTrue(printed(err).startsWith("archie: unknown flag: --fly"), printed(err));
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
        assertEquals("archie: no record has the number 999\n", printed(err));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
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
                "archie: Archie is too busy digging an IT project out of a trench to have"
                        + " finished `archie "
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
        assertEquals("archie: --help is no file\n", printed(err));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "Hello, I am Archie Diagnome, a command line for a solution architect.",
                "I support you to graciously navigate your stakeholders:",
                "- the developers and their Jira tickets",
                "- the architecture decision records, that document your wisdom over time",
                "- documentation kept fresh in Confluence",
                "- slideware for those approval meetings with IT boards",
                "all with a unix style command line and a git based flow."
            })
    void theLogoSaysWhatTheToolBrings(String line) {
        assertTrue(ArchTool.logo().contains(line), ArchTool.logo());
    }

    @Test
    void theHelpThatIsPipedStartsWithTheNameAndTheVersionAndHoldsNoLogo() {
        int code = tool(false).run("help");

        assertEquals(ArchTool.OK, code);
        assertTrue(printed(out).startsWith("archie " + ArchTool.version()), printed(out));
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
        assertTrue(printed(out).matches("archie \\d+\\.\\d+\\.\\d+(-SNAPSHOT)?\\R"), printed(out));
    }

    @Test
    void aCommandTheToolDoesNotKnowPrintsTheUsageAsAnErrorWithoutTheLogoAndEndsRed() {
        int code = tool.run("fly");

        assertEquals(ArchTool.UNKNOWN_COMMAND, code);
        assertTrue(printed(err).startsWith("archie: 'fly' is no command of archie"), printed(err));
        assertTrue(printed(err).contains(USAGE), printed(err));
        assertTrue(!printed(err).contains(ArchTool.logo()), printed(err));
        assertEquals("", printed(out));
    }

    private static String printed(Printed printed) {
        return printed.text();
    }
}
