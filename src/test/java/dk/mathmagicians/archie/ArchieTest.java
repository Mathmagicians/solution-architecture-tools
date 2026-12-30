package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.AccountFixtures.AN_ACCOUNT;
import static dk.mathmagicians.archie.AccountFixtures.THE_DECKS_OFF;
import static dk.mathmagicians.archie.AdrFixtures.A_COMMIT;
import static dk.mathmagicians.archie.AdrFixtures.NO_RECORD;
import static dk.mathmagicians.archie.BriefFixtures.ANOTHER;
import static dk.mathmagicians.archie.BriefFixtures.WHAT_IS_BRIEFED;
import static dk.mathmagicians.archie.CommandFixtures.AN_ISSUE_FILE;
import static dk.mathmagicians.archie.CommandFixtures.A_PAGE;
import static dk.mathmagicians.archie.CommandFixtures.A_VERSION;
import static dk.mathmagicians.archie.CommandFixtures.A_WORD;
import static dk.mathmagicians.archie.CommandFixtures.ITS_TEXT;
import static dk.mathmagicians.archie.CommandFixtures.ITS_TITLE;
import static dk.mathmagicians.archie.CommandFixtures.MISSING;
import static dk.mathmagicians.archie.CommandFixtures.NOR_THIS_COMMAND;
import static dk.mathmagicians.archie.CommandFixtures.NOTHING;
import static dk.mathmagicians.archie.CommandFixtures.NO_COMMAND;
import static dk.mathmagicians.archie.CommandFixtures.NO_FLAG;
import static dk.mathmagicians.archie.CommandFixtures.ONE;
import static dk.mathmagicians.archie.CommandFixtures.TWO;
import static dk.mathmagicians.archie.CommandFixtures.VERSION_12;
import static dk.mathmagicians.archie.CommandFixtures.WITH_A_DASH;
import static dk.mathmagicians.archie.CommandFixtures.adrIsOn;
import static dk.mathmagicians.archie.CommandFixtures.answers;
import static dk.mathmagicians.archie.CommandFixtures.inTheUsage;
import static dk.mathmagicians.archie.CommandFixtures.issue;
import static dk.mathmagicians.archie.CommandFixtures.line;
import static dk.mathmagicians.archie.CommandFixtures.lines;
import static dk.mathmagicians.archie.CommandFixtures.listed;
import static dk.mathmagicians.archie.CommandFixtures.noRecord;
import static dk.mathmagicians.archie.CommandFixtures.noValue;
import static dk.mathmagicians.archie.CommandFixtures.notNamed;
import static dk.mathmagicians.archie.CommandFixtures.off;
import static dk.mathmagicians.archie.CommandFixtures.offInTheEnvironment;
import static dk.mathmagicians.archie.CommandFixtures.said;
import static dk.mathmagicians.archie.CommandFixtures.valued;
import static dk.mathmagicians.archie.CommandFixtures.version;
import static dk.mathmagicians.archie.CommandFixtures.words;
import static dk.mathmagicians.archie.Gnomes.AN_ISSUE;
import static dk.mathmagicians.archie.Gnomes.ARCHIE;
import static dk.mathmagicians.archie.Gnomes.GUILD;
import static dk.mathmagicians.archie.Gnomes.PROJECT;
import static dk.mathmagicians.archie.SettingsFixtures.A_FOLDER;
import static dk.mathmagicians.archie.SettingsFixtures.A_ROOT_PAGE;
import static dk.mathmagicians.archie.SettingsFixtures.ISSUES;
import static dk.mathmagicians.archie.SettingsFixtures.NOWHERE;
import static dk.mathmagicians.archie.SettingsFixtures.ofASite;
import static dk.mathmagicians.archie.SettingsFixtures.settings;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dk.mathmagicians.archie.atlassian.Confluence;
import dk.mathmagicians.archie.atlassian.Jira;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/// The command line as a user runs it: what it prints, where, and the code it ends with.
class ArchieTest {

    @TempDir Path folder;

    private final Printed out = new Printed();
    private final Printed err = new Printed();

    /// what Docker, and a program a check asks, was given
    private final List<String> asked = new ArrayList<>();

    private final Archie tool = tool(true);

    /// The tool of a person without a file of their own: their folder is not there.
    private Archie tool(boolean onATerminal) {
        return new Archie(
                out.stream(),
                err.stream(),
                onATerminal,
                Path.of(""),
                AccountTest.of(Path.of(NOWHERE)));
    }

    /// The line the tool says its version with.
    private static String versioned() {
        return Archie.VERSIONED.formatted(Archie.NAME, Archie.version());
    }

    static Stream<String> theSpellingsOfHelp() {
        return Stream.of(Archie.HELP_COMMAND, Archie.HELP_FLAG, Archie.HELP_SHORT);
    }

    @ParameterizedTest
    @MethodSource("theSpellingsOfHelp")
    void theHelpPrintsTheLogoTheVersionHowToStartAndTheCommands(String spelling) {
        int code = tool.run(spelling);

        assertEquals(Archie.OK, code);
        assertTrue(printed(out).startsWith(Archie.logo()), printed(out));
        assertTrue(printed(out).contains(versioned()), printed(out));
        assertTrue(printed(out).contains(Archie.START), printed(out));
        assertTrue(printed(out).contains(Archie.USAGE), printed(out));
        assertEquals("", printed(err));
    }

    @Test
    void manPrintsTheReadmeOfTheBuildAsAReaderSeesItWithoutTheMarkersOfItsNuggets()
            throws IOException {
        String marker = CommandFixtures.goingOn(Nugget.COMMENTS.get(0).opens());
        String example = NuggetFixtures.underAnItem(lines(NuggetFixtures.opens(Burrow.DECISION)));

        int code = tool.run(Archie.MAN_COMMAND);

        assertEquals(Archie.OK, code);
        // a marker of the README stands at the start of its line; an example of one is indented
        assertEquals(
                lines(
                        Files.readAllLines(Path.of(Archie.MANUAL)).stream()
                                .filter(line -> !line.startsWith(marker))
                                .toArray(String[]::new)),
                out.text());
        assertTrue(out.text().contains(example), out.text());
        assertEquals("", printed(err));
    }

    @Test
    void theHelpNamesTheManual() {
        tool.run(Archie.HELP_COMMAND);

        assertTrue(printed(out).contains(inTheUsage(Archie.MAN_COMMAND)), printed(out));
    }

    static Stream<String> aLineThatAsksForTheHelpOfACommand() {
        return Stream.of(
                line(Archie.HELP_COMMAND, Confluence.COMMAND),
                line(Confluence.COMMAND, Archie.HELP_FLAG),
                line(Confluence.COMMAND, Confluence.RENDER, Archie.HELP_SHORT),
                line(Archie.HELP_COMMAND, Jira.COMMAND),
                line(Jira.COMMAND, Archie.HELP_FLAG),
                line(Jira.COMMAND, Jira.SHOW, Archie.HELP_SHORT));
    }

    @ParameterizedTest
    @MethodSource("aLineThatAsksForTheHelpOfACommand")
    void theHelpOfACommandSaysItsUsageAndRunsNothing(String line) {
        String help = line.contains(Jira.COMMAND) ? Jira.HELP : Confluence.HELP;

        int code = tool.run(words(line));

        assertEquals(Archie.OK, code);
        assertEquals(help, printed(out));
        assertEquals("", printed(err));
    }

    @Test
    void aFlagTheToolDoesNotKnowPrintsTheUsageAsAnErrorAndEndsRed() {
        int code = tool.run(Confluence.COMMAND, Confluence.RENDER, NO_FLAG, A_PAGE);

        assertEquals(Archie.UNKNOWN_COMMAND, code);
        assertTrue(
                printed(err).startsWith(Archie.said(Archie.UNKNOWN_FLAG.formatted(NO_FLAG))),
                printed(err));
        assertEquals("", printed(out));
    }

    static Stream<Arguments> aLineAndTheFlagItsCommandDoesNotTake() {
        return Stream.of(
                Arguments.of(line(Jira.COMMAND, Jira.PUSH, Archie.FORCE), Archie.FORCE),
                Arguments.of(line(Adr.COMMAND, Adr.LIST, Archie.ALL), Archie.ALL),
                Arguments.of(
                        line(Archie.NUGGET, Archie.MANUAL, valued(Archie.RECORDS, GUILD)),
                        Archie.RECORDS),
                Arguments.of(
                        line(Archie.LINT, Archie.SIZE_SHORT, Brief.SIZES.getFirst()),
                        Archie.SIZE_SHORT));
    }

    /// A flag of another command fails as one the tool does not know: a forced push of issues, a
    /// flag of `init`, a flag before its `=`, and a short flag with its value.
    @ParameterizedTest(name = Archie.NAME + " {0} does not take {1}")
    @MethodSource("aLineAndTheFlagItsCommandDoesNotTake")
    void aFlagTheCommandDoesNotTakePrintsTheUsageAsAnErrorAndEndsRed(String line, String flag) {
        int code = tool.run(words(line));

        assertEquals(Archie.UNKNOWN_COMMAND, code);
        assertEquals(said(Archie.UNKNOWN_FLAG.formatted(flag)) + Archie.USAGE, printed(err));
        assertEquals("", printed(out));
    }

    static Stream<String> aLineWithTheFlagThatFixesAnApprover() {
        return Stream.of(
                line(Adr.COMMAND, Adr.DECIDE, NO_RECORD, Archie.FIX_APPROVER, ARCHIE.name()),
                line(
                        Adr.COMMAND,
                        Adr.DECIDE,
                        valued(Archie.FIX_APPROVER, ARCHIE.name()),
                        NO_RECORD));
    }

    @ParameterizedTest
    @MethodSource("aLineWithTheFlagThatFixesAnApprover")
    void aFlagWithAValueIsNoWordOfTheCommand(String line) {
        int code = tool.run(words(line));

        // the flag is read and the command runs: it is refused for the record no folder has
        assertEquals(Archie.REFUSED, code);
        assertEquals(said(noRecord(NO_RECORD)), printed(err));
    }

    static Stream<String> aLineThatNamesASetOfRecords() {
        return Stream.of(
                line(Adr.COMMAND, Adr.LIST, Archie.RECORDS, GUILD),
                line(Adr.COMMAND, valued(Archie.RECORDS, GUILD), Adr.LIST));
    }

    @ParameterizedTest
    @MethodSource("aLineThatNamesASetOfRecords")
    void theNameOfASetOfRecordsIsReadAndTheCommandRuns(String line) {
        int code = tool.run(words(line));

        // the flag is read and the command runs: it is refused for the one folder without a name
        assertEquals(Archie.REFUSED, code);
        assertEquals(said(notNamed()), printed(err));
    }

    static Stream<String> aLineWithTheFlagOrTheDashesOfTheRecords() {
        return Stream.of(
                line(Adr.COMMAND, Adr.UPDATE, NO_RECORD, Archie.AI_SUMMARY),
                line(Adr.COMMAND, Adr.DIFF, A_COMMIT, Archie.FILES_FOLLOW, NO_RECORD));
    }

    @ParameterizedTest
    @MethodSource("aLineWithTheFlagOrTheDashesOfTheRecords")
    void theFlagAndTheDashesOfTheRecordsAreReadAndTheCommandRuns(String line) {
        int code = tool.run(words(line));

        assertEquals(Archie.REFUSED, code);
        assertEquals(said(noRecord(NO_RECORD)), printed(err));
    }

    static Stream<String> aCommandOfJiraThatIsNotBuiltYet() {
        return Stream.of(line(Jira.COMMAND, Jira.DIFF), line(Jira.COMMAND, Jira.PULL));
    }

    @ParameterizedTest
    @MethodSource("aCommandOfJiraThatIsNotBuiltYet")
    void aCommandThatIsNotBuiltYetSaysSoAndEndsRed(String line) {
        int code = tool.run(words(line));

        assertEquals(Archie.REFUSED, code);
        assertEquals(said(Refused.NOT_YET.formatted(line(Archie.NAME, line))), printed(err));
        assertEquals("", printed(out));
    }

    @Test
    void theHelpOfSlidesSaysThatDockerIsNeededAndWhereTheImageComesFrom() {
        int code = tool.run(Slidev.SECTION, Archie.HELP_FLAG);

        assertEquals(Archie.OK, code);
        assertTrue(printed(out).contains(CommandFixtures.NEEDS_DOCKER), printed(out));
        assertTrue(printed(out).contains(Slidev.DOCKERFILE), printed(out));
        assertTrue(printed(out).contains(CommandFixtures.PLAYS_A_DECK), printed(out));
    }

    @Test
    void afterTwoDashesAWordIsAFileEvenWhenItStartsWithADash() {
        int code = tool.run(Jira.COMMAND, Jira.RENDER, Archie.FILES_FOLLOW, Archie.HELP_FLAG);

        assertEquals(Archie.REFUSED, code);
        assertEquals(said(Refused.NO_FILE.formatted(Archie.HELP_FLAG)), printed(err));
    }

    /// The lines of the greeting, typed here: that the logo holds them is what the test proves.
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
        int code = tool(false).run(Archie.HELP_COMMAND);

        assertEquals(Archie.OK, code);
        assertTrue(printed(out).startsWith(versioned()), printed(out));
        assertTrue(printed(out).contains(Archie.ABOUT), printed(out));
        assertTrue(printed(out).contains(Archie.USAGE), printed(out));
    }

    @Test
    void noCommandPrintsTheHelp() {
        int code = tool.run();
        String none = printed(out);
        out.reset();
        tool.run(Archie.HELP_COMMAND);

        assertEquals(Archie.OK, code);
        assertEquals(printed(out), none);
    }

    static Stream<String> theSpellingsOfVersion() {
        return Stream.of(Archie.VERSION, Archie.VERSION_COMMAND);
    }

    @ParameterizedTest
    @MethodSource("theSpellingsOfVersion")
    void versionPrintsTheNameAndTheVersionOfTheBuild(String spelling) {
        String pattern =
                Archie.VERSIONED.formatted(Archie.NAME, A_VERSION) + CommandFixtures.A_LINE_BREAK;

        int code = tool.run(spelling);

        assertEquals(Archie.OK, code);
        assertTrue(printed(out).matches(pattern), printed(out));
    }

    static Stream<String> aLineWhoseFirstWordIsNoCommand() {
        return Stream.of(NO_COMMAND, line(NOR_THIS_COMMAND, Confluence.COMMAND, Confluence.STATUS));
    }

    @ParameterizedTest
    @MethodSource("aLineWhoseFirstWordIsNoCommand")
    void aCommandTheToolDoesNotKnowPrintsTheUsageAsAnErrorWithoutTheLogoAndEndsRed(String line) {
        String[] typed = words(line);
        String refusal = Archie.said(Archie.NO_COMMAND.formatted(typed[0], Archie.NAME));

        int code = tool.run(typed);

        assertEquals(Archie.UNKNOWN_COMMAND, code);
        assertTrue(printed(err).startsWith(refusal), printed(err));
        assertTrue(printed(err).contains(Archie.USAGE), printed(err));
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
                    asked.add(line(command.toArray(String[]::new)));
                    return new Slidev.Docker.Answer(0, NOTHING);
                },
                AccountTest.of(folder, environment));
    }

    /// The settings of the folder, as `archie.yaml` holds them.
    private void write(SettingsFixtures settings) throws IOException {
        Files.writeString(folder.resolve(Init.SETTINGS), settings.text());
    }

    /// The decks and the briefs on, the briefs asked of another program than claude.
    private static SettingsFixtures theDecksAndTheBriefs() {
        return settings().on(Slidev.SECTION).on(Brief.SECTION, Brief.PROGRAM, ANOTHER);
    }

    @Test
    void checkSaysASectionThePersonTurnedOffAndChecksTheOthers() throws IOException {
        write(theDecksAndTheBriefs());

        int code = in(folder, THE_DECKS_OFF).run(Archie.CHECK);

        assertEquals(Archie.OK, code, printed(err));
        assertEquals(List.of(version(Adr.GIT), version(ANOTHER)), asked);
        assertEquals(said(offInTheEnvironment(Slidev.SECTION)), printed(err));
    }

    @Test
    void aCommandOfASectionThePersonTurnedOffIsRefused() throws IOException {
        write(settings().on(Slidev.SECTION));

        int code = in(folder, THE_DECKS_OFF).run(Slidev.SECTION, Archie.UP);

        assertEquals(Archie.REFUSED, code);
        assertEquals(said(offInTheEnvironment(Slidev.SECTION)), printed(err));
        assertEquals(List.of(), asked);
    }

    static Stream<String> aCommandOfASectionThatIsOff() {
        return Stream.of(
                line(Slidev.SECTION, Archie.UP),
                line(Slidev.SECTION, Slidev.BUILD),
                line(Diagrams.SECTION, Diagrams.GENERATE),
                line(Brief.SECTION, WHAT_IS_BRIEFED),
                line(Confluence.COMMAND, Confluence.STATUS),
                line(Jira.COMMAND, Jira.LIST));
    }

    @ParameterizedTest
    @MethodSource("aCommandOfASectionThatIsOff")
    void aCommandOfASectionThatIsOffIsRefusedWithTheCommandThatTurnsItOn(String line)
            throws IOException {
        write(ofASite());
        String[] typed = words(line);
        String section = typed[0];

        int code = in(folder).run(typed);

        assertEquals(Archie.REFUSED, code);
        assertEquals(said(off(section)), printed(err));
        assertEquals(List.of(), asked);
    }

    /// The settings of a site, with its pages and its issues on.
    private static SettingsFixtures aSite() {
        return ofASite()
                .on(
                        Confluence.COMMAND,
                        Confluence.PAGES,
                        A_FOLDER,
                        Confluence.ROOT_PAGE,
                        A_ROOT_PAGE)
                .on(Jira.COMMAND, Jira.PROJECT, PROJECT, Jira.ISSUES, ISSUES);
    }

    @Test
    void afterTwoDashesTheCommentIsAFileAndOneThatIsMissingIsRefusedBeforeTheSiteIsAsked()
            throws IOException {
        write(aSite());

        int code =
                in(folder, AN_ACCOUNT)
                        .run(Jira.COMMAND, Jira.COMMENT, AN_ISSUE, Archie.FILES_FOLLOW, MISSING);

        assertEquals(Archie.REFUSED, code);
        String refusal = Refused.NO_FILE.formatted(folder.resolve(MISSING));
        assertTrue(printed(err).strip().endsWith(refusal), printed(err));
    }

    static Stream<String> aFormACommandOfTheSiteDoesNotTake() {
        return Stream.of(
                line(Confluence.COMMAND, Confluence.STATUS, ONE, TWO),
                line(Confluence.COMMAND, Confluence.STATUS, Archie.FORCE),
                line(Confluence.COMMAND, Confluence.LIST, Archie.FORCE),
                line(Confluence.COMMAND, Confluence.LIST, ONE, TWO),
                line(Confluence.COMMAND, Confluence.LOG),
                line(Confluence.COMMAND, Confluence.LOG, ONE, TWO),
                line(Confluence.COMMAND, Confluence.LOG, Confluence.PAGES_FLAG, GUILD),
                line(Confluence.COMMAND, Confluence.DIFF, ONE, TWO),
                line(Confluence.COMMAND, Confluence.DIFF, VERSION_12, VERSION_12, VERSION_12, ONE),
                line(Confluence.COMMAND, Confluence.PULL, VERSION_12, ONE),
                line(
                        Confluence.COMMAND,
                        Confluence.STATUS,
                        Confluence.PAGES_FLAG,
                        GUILD,
                        Archie.FILES_FOLLOW,
                        ONE),
                line(Jira.COMMAND, Jira.STATUS, ONE, TWO),
                line(Jira.COMMAND, Jira.SHOW),
                line(Jira.COMMAND, Jira.LIST, ONE, TWO),
                line(Jira.COMMAND, Jira.TYPES, A_WORD),
                line(Jira.COMMAND, Jira.MOVE, AN_ISSUE),
                line(Jira.COMMAND, Jira.RETYPE, AN_ISSUE),
                line(Jira.COMMAND, Jira.APPEND, AN_ISSUE),
                line(Jira.COMMAND, Jira.REPLACE, AN_ISSUE, A_WORD),
                line(Jira.COMMAND, Jira.COMMENT, AN_ISSUE));
    }

    @ParameterizedTest
    @MethodSource("aFormACommandOfTheSiteDoesNotTake")
    void aFormACommandOfTheSiteDoesNotTakeIsAnsweredWithItsUsageBeforeTheSiteIsAsked(String line)
            throws IOException {
        write(aSite());
        String[] typed = words(line);

        int code = in(folder, AN_ACCOUNT).run(typed);

        assertEquals(Archie.REFUSED, code);
        assertTrue(printed(err).startsWith(CommandFixtures.theUsageOf(typed[0])), printed(err));
        assertEquals("", printed(out));
    }

    static Stream<String> aLineWithNoFileAfterItsTwoDashes() {
        return Stream.of(
                line(Confluence.COMMAND, Confluence.PUSH, Archie.FILES_FOLLOW),
                line(Confluence.COMMAND, Confluence.PUSH, Archie.FORCE, Archie.FILES_FOLLOW),
                line(Confluence.COMMAND, Confluence.STATUS, Archie.FILES_FOLLOW),
                line(Confluence.COMMAND, Confluence.PULL, Archie.FILES_FOLLOW),
                line(Jira.COMMAND, Jira.PUSH, Archie.FILES_FOLLOW),
                line(Jira.COMMAND, Jira.STATUS, Archie.FILES_FOLLOW));
    }

    /// A variable of a shell that is empty makes such a line of `push -- $file`: it names no page,
    /// and is never taken as every page.
    @ParameterizedTest
    @MethodSource("aLineWithNoFileAfterItsTwoDashes")
    void twoDashesWithNoFileAfterThemAreAnsweredWithTheUsageBeforeTheAccountIsAsked(String line)
            throws IOException {
        write(aSite());
        String[] typed = words(line);

        int code = in(folder).run(typed);

        assertEquals(Archie.REFUSED, code);
        assertTrue(printed(err).startsWith(CommandFixtures.theUsageOf(typed[0])), printed(err));
        assertEquals("", printed(out));
    }

    static Stream<String> aLineACommandOfTheSiteAnswersWithItsUsage() {
        return Stream.of(
                line(Confluence.COMMAND, Confluence.RENDER),
                line(Confluence.COMMAND, Confluence.LOG),
                line(Confluence.COMMAND, NO_COMMAND),
                line(Jira.COMMAND, Jira.RENDER),
                line(Jira.COMMAND, Jira.SHOW),
                line(Jira.COMMAND, NO_COMMAND));
    }

    /// A render without a file, a form of the site the command does not take, and a word that is no
    /// subcommand of it.
    @ParameterizedTest
    @MethodSource("aLineACommandOfTheSiteAnswersWithItsUsage")
    void theUsageACommandAnswersWithIsTheFormsItsHelpLists(String line) throws IOException {
        write(aSite());
        String command = words(line)[0];
        in(folder, AN_ACCOUNT).run(words(line));
        List<String> answered = CommandFixtures.theFormsOf(command, printed(err));

        tool.run(command, Archie.HELP_FLAG);

        assertEquals(CommandFixtures.theFormsOf(command, printed(out)), answered);
    }

    static Stream<Arguments> aFormACommandOfTheSiteTakes() {
        String ofConfluence = Confluence.NO_ACCOUNT.formatted(Confluence.USER, Confluence.TOKEN);
        String ofJira = Confluence.NO_ACCOUNT.formatted(Jira.USER, Jira.TOKEN);
        return Stream.of(
                Arguments.of(line(Confluence.COMMAND, Confluence.STATUS), ofConfluence),
                Arguments.of(line(Confluence.COMMAND, Confluence.PUSH, Archie.FORCE), ofConfluence),
                Arguments.of(
                        line(Confluence.COMMAND, Confluence.PULL, Confluence.PAGES_FLAG, GUILD),
                        ofConfluence),
                Arguments.of(
                        line(Confluence.COMMAND, Confluence.PUSH, Confluence.PAGES_FLAG, GUILD),
                        ofConfluence),
                Arguments.of(line(Confluence.COMMAND, Confluence.LIST), ofConfluence),
                Arguments.of(line(Confluence.COMMAND, Confluence.LOG, A_PAGE), ofConfluence),
                Arguments.of(
                        line(Confluence.COMMAND, Confluence.DIFF, VERSION_12, A_PAGE),
                        ofConfluence),
                Arguments.of(
                        line(Confluence.COMMAND, Confluence.DIFF, VERSION_12, VERSION_12, A_PAGE),
                        ofConfluence),
                Arguments.of(
                        line(Confluence.COMMAND, Confluence.LIST, Confluence.PAGES_FLAG, GUILD),
                        ofConfluence),
                Arguments.of(
                        line(
                                Confluence.COMMAND,
                                Confluence.STATUS,
                                Archie.FILES_FOLLOW,
                                WITH_A_DASH),
                        ofConfluence),
                Arguments.of(line(Jira.COMMAND, Jira.LIST), ofJira));
    }

    /// A form the command takes gets as far as the account: a forced push, and a file after `--`
    /// whose name starts with a dash.
    @ParameterizedTest
    @MethodSource("aFormACommandOfTheSiteTakes")
    void aCommandOfTheSiteWithoutAnAccountNamesTheLinesThatGiveIt(String line, String noAccount)
            throws IOException {
        write(aSite());

        int code = in(folder).run(words(line));

        assertEquals(Archie.REFUSED, code);
        assertTrue(printed(err).startsWith(Archie.said(noAccount)), printed(err));
    }

    @Test
    void anIssueIsRenderedWhereJiraIsOff() throws IOException {
        Files.writeString(folder.resolve(AN_ISSUE_FILE), issue(ITS_TITLE, ITS_TEXT));

        int code = in(folder).run(Jira.COMMAND, Jira.RENDER, AN_ISSUE_FILE);

        assertEquals(Archie.OK, code, printed(err));
        assertTrue(printed(out).contains(ITS_TEXT), printed(out));
    }

    @Test
    void checkAsTheToolComesSaysTheRecordsAreOnAndNamesTheSectionsThatAreOff() {
        String sections =
                listed(
                        Confluence.COMMAND,
                        Jira.COMMAND,
                        Slidev.SECTION,
                        Diagrams.SECTION,
                        Brief.SECTION);

        int code = in(folder).run(Archie.CHECK);

        assertEquals(Archie.OK, code);
        assertEquals(lines(adrIsOn(NOTHING)), out.portable());
        assertEquals(said(Archie.ARE_OFF.formatted(sections)), printed(err));
        assertEquals(List.of(version(Adr.GIT)), asked);
    }

    static Stream<String> upAndDown() {
        return Stream.of(Archie.UP, Archie.DOWN);
    }

    @ParameterizedTest
    @MethodSource("upAndDown")
    void upAndDownAsTheToolComesNameTheirSectionsAndTheCommandThatTurnsThemOn(String command) {
        String sections = listed(Slidev.SECTION, Diagrams.SECTION);
        String turnsThemOn = line(Slidev.SECTION, Diagrams.SECTION);

        int code = in(folder).run(command);

        assertEquals(Archie.OK, code);
        assertEquals(said(Archie.ARE_OFF_IN_DOCKER.formatted(sections, turnsThemOn)), printed(err));
        assertEquals(List.of(), asked);
    }

    @Test
    void upWithOneSectionOffInTheRepositoryAndTheOtherOffForThePersonNamesEachOnce()
            throws IOException {
        write(settings().on(Slidev.SECTION));

        int code = in(folder, THE_DECKS_OFF).run(Archie.UP);

        assertEquals(Archie.OK, code);
        assertEquals(
                said(offInTheEnvironment(Slidev.SECTION), off(Diagrams.SECTION)), printed(err));
    }

    @Test
    void checkSaysOfEachSectionThatIsOnWhetherWhatItNeedsAnswers() throws IOException {
        write(theDecksAndTheBriefs());

        int code = in(folder).run(Archie.CHECK);

        assertEquals(Archie.OK, code, printed(err));
        assertEquals(3, asked.size(), asked.toString());
        assertEquals(version(Adr.GIT), asked.get(0));
        assertTrue(
                asked.get(1).startsWith(CommandFixtures.goingOn(line(Archie.DOCKER, Slidev.PS))),
                asked.toString());
        assertEquals(version(ANOTHER), asked.get(2));
        assertEquals(
                lines(adrIsOn(NOTHING), Slidev.NONE_UP, answers(ANOTHER, NOTHING)), out.portable());
    }

    @Test
    void aSectionThatDoesNotAnswerIsSaidAndTheOthersAreStillChecked() throws IOException {
        write(settings().on(Confluence.COMMAND).on(Brief.SECTION));
        String claude = Settings.ofOrDefaults(folder).value(Brief.PROGRAM);

        int code = in(folder).run(Archie.CHECK);

        // the settings name no site: the refusal of Confluence is a line, and claude is asked
        assertEquals(Archie.REFUSED, code);
        assertTrue(printed(err).startsWith(Archie.said(noValue(Confluence.HOST))), printed(err));
        assertEquals(List.of(version(Adr.GIT), version(claude)), asked);
    }

    private static String printed(Printed printed) {
        return printed.text();
    }
}
