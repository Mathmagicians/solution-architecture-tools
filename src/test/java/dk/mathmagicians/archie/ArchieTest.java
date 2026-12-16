package dk.mathmagicians.archie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/// The command line as a user runs it: what it prints, where, and the code it ends with.
class ArchieTest {

    private static final String USAGE = "archie <command> <subcommand> [flags] [--] [<file>...]";
    private static final String SETTINGS = "archie.yaml";
    private static final String NO_RECORD_999 =
            "archie: I looked under every hat and found no record 999. The ones I keep: archie adr"
                    + " list\n";

    @TempDir Path folder;

    private final Printed out = new Printed();
    private final Printed err = new Printed();

    /// what Docker, and a program a check asks, was given
    private final List<String> asked = new ArrayList<>();

    private final Archie tool = tool(true);

    /// a folder that is not there: the person of these tests has no file of their own
    private static final Path NOWHERE = Path.of("build", "nowhere");

    private Archie tool(boolean onATerminal) {
        return new Archie(
                out.stream(), err.stream(), onATerminal, Path.of(""), AccountTest.of(NOWHERE));
    }

    @ParameterizedTest
    @ValueSource(strings = {"help", "--help", "-h"})
    void theHelpPrintsTheLogoTheVersionHowToStartAndTheCommands(String spelling) {
        int code = tool.run(spelling);

        assertEquals(Archie.OK, code);
        assertTrue(printed(out).startsWith(Archie.logo()), printed(out));
        assertTrue(printed(out).contains("archie " + Archie.version()), printed(out));
        assertTrue(printed(out).contains("To start"), printed(out));
        assertTrue(printed(out).contains(USAGE), printed(out));
        assertEquals("", printed(err));
    }

    @Test
    void manPrintsTheReadmeOfTheBuildAsAReaderSeesItWithoutTheMarkersOfItsNuggets()
            throws IOException {
        int code = tool.run("man");

        assertEquals(Archie.OK, code);
        // a marker of the README stands at the start of its line; an example of one is indented
        assertEquals(
                Files.readAllLines(Path.of("README.md")).stream()
                        .filter(line -> !line.startsWith("<!-- "))
                        .collect(Collectors.joining("\n", "", "\n")),
                out.text());
        assertTrue(out.text().contains("   <!-- nugget: the-decision -->\n"), out.text());
        assertEquals("", printed(err));
    }

    @Test
    void theHelpNamesTheManual() {
        tool.run("help");

        assertTrue(printed(out).contains("  man:  "), printed(out));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "help confluence",
                "confluence --help",
                "confluence render -h",
                "help jira",
                "jira --help",
                "jira show -h"
            })
    void theHelpOfACommandSaysItsUsageAndRunsNothing(String line) {
        String command = line.contains("jira") ? "jira" : "confluence";

        int code = tool.run(line.split(" "));

        assertEquals(Archie.OK, code);
        assertTrue(
                printed(out).contains("archie " + command + " <subcommand> [flags] [--] "),
                printed(out));
        assertEquals("", printed(err));
    }

    @Test
    void aFlagTheToolDoesNotKnowPrintsTheUsageAsAnErrorAndEndsRed() {
        int code = tool.run("confluence", "render", "--fly", "page.md");

        assertEquals(Archie.UNKNOWN_COMMAND, code);
        assertTrue(printed(err).startsWith("archie: unknown flag: --fly"), printed(err));
        assertEquals("", printed(out));
    }

    /// A flag of another command fails as one the tool does not know: a forced push of issues, a
    /// flag of `init`, a flag before its `=`, and a short flag with its value.
    @ParameterizedTest(name = "archie {0} does not take {1}")
    @CsvSource({
        "jira push --force, --force",
        "adr list --all, --all",
        "nugget README.md --records=guild, --records",
        "lint -s xs, -s"
    })
    void aFlagTheCommandDoesNotTakePrintsTheUsageAsAnErrorAndEndsRed(String line, String flag) {
        int code = tool.run(line.split(" "));

        assertEquals(Archie.UNKNOWN_COMMAND, code);
        assertEquals(
                Archie.said(Archie.UNKNOWN_FLAG.formatted(flag)) + "\n" + Archie.USAGE,
                printed(err));
        assertEquals("", printed(out));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "adr decide 999 --fix-approver @Archie.Diagnome",
                "adr decide --fix-approver=@Archie.Diagnome 999"
            })
    void aFlagWithAValueIsNoWordOfTheCommand(String line) {
        int code = tool.run(line.split(" "));

        // the flag is read and the command runs: it is refused for the record no folder has
        assertEquals(Archie.REFUSED, code);
        assertEquals(NO_RECORD_999, printed(err));
    }

    @ParameterizedTest
    @ValueSource(strings = {"adr list --records guild", "adr --records=guild list"})
    void theNameOfASetOfRecordsIsReadAndTheCommandRuns(String line) {
        int code = tool.run(line.split(" "));

        // the flag is read and the command runs: it is refused for the one folder without a name
        assertEquals(Archie.REFUSED, code);
        assertTrue(printed(err).contains("leave --records out"), printed(err));
    }

    @ParameterizedTest
    @ValueSource(strings = {"adr update 999 --ai-summary", "adr diff cb45b6a -- 999"})
    void theFlagAndTheDashesOfTheRecordsAreReadAndTheCommandRuns(String line) {
        int code = tool.run(line.split(" "));

        assertEquals(Archie.REFUSED, code);
        assertEquals(NO_RECORD_999, printed(err));
    }

    @ParameterizedTest
    @ValueSource(strings = {"jira diff", "jira pull"})
    void aCommandThatIsNotBuiltYetSaysSoAndEndsRed(String line) {
        int code = tool.run(line.split(" "));

        assertEquals(Archie.REFUSED, code);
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

        assertEquals(Archie.OK, code);
        assertTrue(printed(out).contains("you need Docker installed"), printed(out));
        assertTrue(printed(out).contains("slidev.dockerfile"), printed(out));
        assertTrue(printed(out).contains("up <deck>:"), printed(out));
    }

    @Test
    void afterTwoDashesAWordIsAFileEvenWhenItStartsWithADash() {
        int code = tool.run("jira", "render", "--", "--help");

        assertEquals(Archie.REFUSED, code);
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
        assertTrue(Archie.logo().contains(line), Archie.logo());
    }

    @Test
    void theHelpThatIsPipedStartsWithTheNameAndTheVersionAndHoldsNoLogo() {
        int code = tool(false).run("help");

        assertEquals(Archie.OK, code);
        assertTrue(printed(out).startsWith("archie " + Archie.version()), printed(out));
        assertTrue(printed(out).contains("Navigate your stakeholders graciously"), printed(out));
        assertTrue(printed(out).contains(USAGE), printed(out));
    }

    @Test
    void noCommandPrintsTheHelp() {
        int code = tool.run();
        String none = printed(out);
        out.reset();
        tool.run("help");

        assertEquals(Archie.OK, code);
        assertEquals(printed(out), none);
    }

    @ParameterizedTest
    @ValueSource(strings = {"--version", "version"})
    void versionPrintsTheNameAndTheVersionOfTheBuild(String spelling) {
        int code = tool.run(spelling);

        assertEquals(Archie.OK, code);
        assertTrue(printed(out).matches("archie \\d+\\.\\d+\\.\\d+(-SNAPSHOT)?\\R"), printed(out));
    }

    @ParameterizedTest
    @ValueSource(strings = {"fly", "atlassian confluence status"})
    void aCommandTheToolDoesNotKnowPrintsTheUsageAsAnErrorWithoutTheLogoAndEndsRed(String line) {
        String[] words = line.split(" ");

        int code = tool.run(words);

        assertEquals(Archie.UNKNOWN_COMMAND, code);
        assertTrue(
                printed(err).startsWith("archie: '" + words[0] + "' is no command of archie"),
                printed(err));
        assertTrue(printed(err).contains(USAGE), printed(err));
        assertTrue(!printed(err).contains(Archie.logo()), printed(err));
        assertEquals("", printed(out));
    }

    /// Docker is faked: it lists what it was asked, and answers that nothing is up.
    private Archie in(Path folder) {
        return in(folder, Map.of());
    }

    private Archie in(Path folder, Map<String, String> environment) {
        return new Archie(
                out.stream(),
                err.stream(),
                false,
                folder,
                command -> {
                    asked.add(String.join(" ", command));
                    return new Slidev.Docker.Answer(0, "");
                },
                AccountTest.of(folder, environment));
    }

    @Test
    void checkSaysASectionThePersonTurnedOffAndChecksTheOthers() throws IOException {
        Files.writeString(
                folder.resolve(SETTINGS),
                "slidev:\n  enabled: true\nbrief:\n  enabled: true\n  program: another\n");

        int code = in(folder, Map.of("SLIDEV_ENABLED", "false")).run("check");

        assertEquals(Archie.OK, code, printed(err));
        assertEquals(List.of("git --version", "another --version"), asked);
        assertEquals(
                "archie: slidev is off on this machine: SLIDEV_ENABLED=false in the environment\n",
                printed(err));
    }

    @Test
    void aCommandOfASectionThePersonTurnedOffIsRefused() throws IOException {
        Files.writeString(folder.resolve(SETTINGS), "slidev:\n  enabled: true\n");

        int code = in(folder, Map.of("SLIDEV_ENABLED", "false")).run("slidev", "up");

        assertEquals(Archie.REFUSED, code);
        assertEquals(
                "archie: slidev is off on this machine: SLIDEV_ENABLED=false in the environment\n",
                printed(err));
        assertEquals(List.of(), asked);
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "slidev up",
                "slidev build",
                "diagrams generate",
                "brief how a page is pushed",
                "confluence status",
                "jira list"
            })
    void aCommandOfASectionThatIsOffIsRefusedWithTheCommandThatTurnsItOn(String line)
            throws IOException {
        Files.writeString(
                folder.resolve(SETTINGS), "atlassian-host: https://your-site.atlassian.net\n");
        String[] words = line.split(" ");
        String section = words[0];

        int code = in(folder).run(words);

        assertEquals(Archie.REFUSED, code);
        assertEquals(
                "archie: " + section + " is off: archie init " + section + " turns it on\n",
                printed(err));
        assertEquals(List.of(), asked);
    }

    private static final String A_SITE =
            """
            atlassian-host: https://your-site.atlassian.net
            confluence:
              enabled: true
              pages: pages
              root-page: "100"
            jira:
              enabled: true
              project: TRENCH
              issues: issues
            """;

    @ParameterizedTest
    @ValueSource(
            strings = {
                "confluence status one.md two.md",
                "confluence status --force",
                "jira status one.md two.md",
                "jira show",
                "jira list one two",
                "jira types now",
                "jira move TRENCH-1",
                "jira retype TRENCH-1",
                "jira append TRENCH-1",
                "jira replace TRENCH-1 five",
                "jira comment TRENCH-1"
            })
    void aFormACommandOfTheSiteDoesNotTakeIsAnsweredWithItsUsageBeforeTheSiteIsAsked(String line)
            throws IOException {
        Files.writeString(folder.resolve(SETTINGS), A_SITE);
        String[] words = line.split(" ");
        Map<String, String> account =
                Map.of("CONFLUENCE_USER", "greta@example.org", "JIRA_API_TOKEN", "no-token");

        int code = in(folder, account).run(words);

        // the account of Confluence is the one of Jira, where none is named for Jira
        assertEquals(Archie.REFUSED, code);
        assertTrue(
                printed(err).startsWith("archie: usage: archie " + words[0] + " "), printed(err));
        assertEquals("", printed(out));
    }

    /// A form the command takes gets as far as the account: a forced push, and a file after `--`
    /// whose name starts with a dash.
    @ParameterizedTest
    @ValueSource(
            strings = {
                "confluence status",
                "confluence push --force",
                "confluence status -- -ladder.md",
                "jira list"
            })
    void aCommandOfTheSiteWithoutAnAccountNamesTheLinesThatGiveIt(String line) throws IOException {
        Files.writeString(folder.resolve(SETTINGS), A_SITE);
        String section = line.split(" ")[0].toUpperCase();

        int code = in(folder).run(line.split(" "));

        assertEquals(Archie.REFUSED, code);
        assertTrue(
                printed(err)
                        .startsWith(
                                "archie: no account: %1$s_USER and %1$s_API_TOKEN are named in .archie"
                                        .formatted(section)),
                printed(err));
    }

    @Test
    void anIssueIsRenderedWhereJiraIsOff() throws IOException {
        Files.writeString(folder.resolve("issue.md"), "# An issue\n\nIts text.\n");

        int code = in(folder).run("jira", "render", "issue.md");

        assertEquals(Archie.OK, code, printed(err));
        assertTrue(printed(out).contains("Its text."), printed(out));
    }

    @Test
    void checkAsTheToolComesSaysTheRecordsAreOnAndNamesTheSectionsThatAreOff() {
        int code = in(folder).run("check");

        assertEquals(Archie.OK, code);
        assertEquals("adr: on, git answers: \n", out.portable());
        assertEquals(
                "archie: confluence, jira, slidev, diagrams and brief are off, each needs something"
                        + " outside the tool: archie init <section> turns one on\n",
                printed(err));
        assertEquals(List.of("git --version"), asked);
    }

    @ParameterizedTest
    @ValueSource(strings = {"up", "down"})
    void upAndDownAsTheToolComesNameTheirSectionsAndTheCommandThatTurnsThemOn(String command) {
        int code = in(folder).run(command);

        assertEquals(Archie.OK, code);
        assertEquals(
                "archie: slidev and diagrams are off: archie init slidev diagrams turns them on\n",
                printed(err));
        assertEquals(List.of(), asked);
    }

    @Test
    void upWithOneSectionOffInTheRepositoryAndTheOtherOffForThePersonNamesEachOnce()
            throws IOException {
        Files.writeString(folder.resolve(SETTINGS), "slidev:\n  enabled: true\n");

        int code = in(folder, Map.of("SLIDEV_ENABLED", "false")).run("up");

        assertEquals(Archie.OK, code);
        assertEquals(
                "archie: slidev is off on this machine: SLIDEV_ENABLED=false in the environment\n"
                        + "archie: diagrams is off: archie init diagrams turns it on\n",
                printed(err));
    }

    @Test
    void checkSaysOfEachSectionThatIsOnWhetherWhatItNeedsAnswers() throws IOException {
        Files.writeString(
                folder.resolve(SETTINGS),
                "slidev:\n  enabled: true\nbrief:\n  enabled: true\n  program: another\n");

        int code = in(folder).run("check");

        assertEquals(Archie.OK, code, printed(err));
        assertEquals(3, asked.size(), asked.toString());
        assertEquals("git --version", asked.get(0));
        assertTrue(asked.get(1).startsWith("docker ps "), asked.toString());
        assertEquals("another --version", asked.get(2));
        assertEquals(
                "adr: on, git answers: \n"
                        + "no deck is up: archie slidev up <deck>\n"
                        + "another answers: \n",
                out.portable());
    }

    @Test
    void aSectionThatDoesNotAnswerIsSaidAndTheOthersAreStillChecked() throws IOException {
        Files.writeString(
                folder.resolve(SETTINGS),
                "confluence:\n  enabled: true\nbrief:\n  enabled: true\n");

        int code = in(folder).run("check");

        // the settings name no site: the refusal of Confluence is a line, and claude is asked
        assertEquals(Archie.REFUSED, code);
        assertTrue(
                printed(err).startsWith("archie: archie.yaml: atlassian-host has no value"),
                printed(err));
        assertEquals(List.of("git --version", "claude --version"), asked);
    }

    private static String printed(Printed printed) {
        return printed.text();
    }
}
