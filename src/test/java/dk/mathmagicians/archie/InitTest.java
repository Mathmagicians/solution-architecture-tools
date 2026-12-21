package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.AdrFixtures.ARCHIE;
import static dk.mathmagicians.archie.AdrFixtures.DIAGNOME;
import static dk.mathmagicians.archie.AdrFixtures.GRETA;
import static dk.mathmagicians.archie.AdrFixtures.RECORDS;
import static dk.mathmagicians.archie.AdrFixtures.RECORDS_OF_THE_GUILD;
import static dk.mathmagicians.archie.AdrFixtures.key;
import static dk.mathmagicians.archie.AdrFixtures.line;
import static dk.mathmagicians.archie.AdrFixtures.lines;
import static dk.mathmagicians.archie.AdrFixtures.oneFolder;
import static dk.mathmagicians.archie.AdrFixtures.path;
import static dk.mathmagicians.archie.AdrFixtures.twoSets;
import static dk.mathmagicians.archie.SettingsFixtures.ofASite;
import static dk.mathmagicians.archie.SettingsFixtures.settings;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dk.mathmagicians.archie.atlassian.Confluence;
import dk.mathmagicians.archie.atlassian.Jira;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/// `archie init`, in the folder of a repository: the file of settings it writes, and what it leaves
/// alone.
class InitTest {

    @TempDir Path repository;

    /// the flags of `archie init`, by the names `Archie` reads them by
    private static final String OFF = Archie.OFF;

    private static final String RESET = Archie.RESET;
    private static final String LOCAL = Archie.LOCAL;
    private static final String GLOBAL = Archie.GLOBAL;

    /// the settings a section needs a value for
    private static final String DEFAULT_STATUS = Confluence.DEFAULT_STATUS;

    private static final String JIRA_SERVER = Confluence.JIRA_SERVER;
    private static final String DRAWIO_MACRO = Confluence.DRAWIO_MACRO;
    private static final String PORT = Slidev.PORT;

    /// a comment of the file of settings, and a setting it leaves out under one
    private static final String COMMENT = "#";

    private static final String LEFT_OUT = COMMENT + " %s";
    private static final String NO_COMMENT = " has no comment";

    private static final String SETTINGS_THAT_ARE_THERE = ofASite().text();
    private static final String A_PORT = "4000";
    private static final String ANOTHER = "another";

    /// The lines of a person's file: one that is no line of `archie init`, Greta's name for an
    /// approval, and the issues turned off.
    private static final String A_LINE_OF_THE_PERSON = line(Jira.USER, "greta");

    private static final String GRETAS_NAME = line(Adr.APPROVER, GRETA);
    private static final String JIRA_OFF = line(Settings.line(Jira.COMMAND), false);
    private static final String CONFLUENCE_ON = line(Settings.line(Confluence.COMMAND), true);

    private final Printed out = new Printed();
    private final Printed err = new Printed();

    /// the programs that are on the path of the test, and the ones init looked for
    private final List<String> found = new ArrayList<>();

    private final List<String> lookedFor = new ArrayList<>();

    /// The sections that need something outside the tool, in the order of the file of settings.
    static List<String> sections() {
        return List.of(
                Confluence.COMMAND, Jira.COMMAND, Slidev.SECTION, Diagrams.SECTION, Brief.SECTION);
    }

    private int init() {
        return init(Init.Asked.NOTHING);
    }

    private int init(String named) {
        return Init.run(repository, out.stream(), err.stream(), named);
    }

    private Path theSettings() {
        return repository.resolve(Init.SETTINGS);
    }

    /// A file of the repository as a line names it, with slashes.
    private String ofTheRepository(Path file) {
        return repository.relativize(file).toString().replace('\\', '/');
    }

    /// How the person's name is spelled in an approval, as their own file of the repository says.
    private String approver() {
        return AccountTest.of(repository).valueOr(Adr.APPROVER, null);
    }

    @Test
    void initWritesTheFileOfSettingsAndPrintsItsName() {
        int code = init();

        assertEquals(Archie.OK, code);
        assertTrue(Files.isRegularFile(theSettings()));
        assertEquals(lines(Init.SETTINGS), out.portable());
    }

    /// The line the file of settings names a setting with.
    private static String named(String setting) {
        return Init.OPENS.formatted(key(setting));
    }

    static Stream<String> theSettingsOfASite() {
        return Stream.of(
                named(Confluence.HOST),
                named(Confluence.ROOT_PAGE),
                named(Confluence.PAGES),
                named(DEFAULT_STATUS),
                LEFT_OUT.formatted(named(JIRA_SERVER)),
                LEFT_OUT.formatted(named(DRAWIO_MACRO)),
                named(Jira.PROJECT),
                named(Jira.ISSUES));
    }

    @ParameterizedTest
    @MethodSource("theSettingsOfASite")
    void theFileNamesEachSettingUnderACommentThatSaysWhatItIs(String setting) throws IOException {
        init();

        List<String> written = Files.readAllLines(theSettings());
        int at = indexOfSetting(written, setting);
        assertTrue(at > 0, setting + " is not in the file");
        assertTrue(written.get(at - 1).strip().startsWith(COMMENT), setting + NO_COMMENT);
    }

    @Test
    void initSaysWhatComesNextAsAHintNotAsOutput() {
        init();

        assertTrue(printed(err).contains(Init.NEXT), printed(err));
    }

    @Test
    void theNameGivenAtTheTerminalIsWrittenIntoTheFileOfThePersonAndNotIntoTheSettings()
            throws IOException {
        init(" " + ARCHIE + " ");

        assertEquals(ARCHIE, approver());
        assertFalse(Files.readString(theSettings()).contains(DIAGNOME));
    }

    @Test
    void inARepositoryThatHasItsSettingsAColleagueStillGetsTheFileOfTheirOwn() throws IOException {
        Files.writeString(theSettings(), SETTINGS_THAT_ARE_THERE);

        int code = init(GRETA);

        assertEquals(Archie.OK, code);
        assertEquals(SETTINGS_THAT_ARE_THERE, Files.readString(theSettings()));
        assertEquals(GRETA, approver());
        assertEquals(lines(Account.FILE), printed(out));
    }

    @Test
    void aFileOfThePersonThatIsThereStaysAsItIsAndTheHintNamesTheLineToAdd() throws IOException {
        Path own = AccountTest.own(repository, lines(A_LINE_OF_THE_PERSON));

        init(ARCHIE);

        assertEquals(lines(A_LINE_OF_THE_PERSON), Files.readString(own));
        String hint = Init.ADD_THE_LINE.formatted(Account.FILE, line(Adr.APPROVER, ARCHIE));
        assertTrue(printed(err).contains(Archie.said(hint)), printed(err));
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
    void initWhereTheFileIsThereWritesNothingAndSaysHowAFreshOneIsGot() throws IOException {
        Files.writeString(theSettings(), SETTINGS_THAT_ARE_THERE);

        int code = init();

        assertEquals(Archie.OK, code);
        assertEquals(SETTINGS_THAT_ARE_THERE, Files.readString(theSettings()));
        String hint = Init.A_FRESH_ONE.formatted(Init.SETTINGS);
        assertTrue(printed(err).contains(Archie.said(hint)), printed(err));
        assertEquals("", printed(out));
    }

    @ParameterizedTest
    @MethodSource("sections")
    void inTheFileInitWritesEverySectionThatNeedsSomethingOutsideTheToolIsOff(String section)
            throws IOException {
        init();

        assertFalse(Settings.of(repository).on(section));
        List<String> written = Files.readAllLines(theSettings());
        int at = written.indexOf(Init.OPENS.formatted(section));
        assertEquals(Init.ENABLED_LINE.formatted(false), written.get(at + 2), section);
        assertTrue(written.get(at + 1).strip().startsWith(COMMENT), section + NO_COMMENT);
    }

    @Test
    void initOfASectionTurnsItOnAndLeavesEveryOtherLineAsItIs() throws IOException {
        init();
        List<String> written = Files.readAllLines(theSettings());
        out.reset();

        int code = init(asked(Slidev.SECTION));

        List<String> turnedOn = Files.readAllLines(theSettings());
        List<String> changed = new ArrayList<>(turnedOn);
        changed.removeAll(written);
        assertEquals(Archie.OK, code);
        assertEquals(List.of(Init.ENABLED_LINE.formatted(true)), changed);
        assertEquals(written.size(), turnedOn.size());
        assertEquals(List.of(Slidev.SECTION), on());
        assertEquals(lines(Init.SETTINGS), printed(out));
    }

    @Test
    void aSectionTheFileDoesNotNameIsAddedAtItsEnd() throws IOException {
        Files.writeString(theSettings(), SETTINGS_THAT_ARE_THERE);

        init(asked(Diagrams.SECTION));

        assertEquals(
                SETTINGS_THAT_ARE_THERE + "\n" + settings().on(Diagrams.SECTION).text(),
                Files.readString(theSettings()));
    }

    @Test
    void aSectionWithoutTheLineGetsItUnderItsName() throws IOException {
        Files.writeString(
                theSettings(),
                settings().section(Slidev.SECTION, key(PORT), A_PORT).section(Adr.COMMAND).text());

        init(asked(Slidev.SECTION));

        assertEquals(
                settings().on(Slidev.SECTION, key(PORT), A_PORT).section(Adr.COMMAND).text(),
                Files.readString(theSettings()));
    }

    @Test
    void aSecondInitOfASectionWritesNothing() throws IOException {
        init(asked(Diagrams.SECTION));
        String once = Files.readString(theSettings());
        out.reset();

        int code = init(asked(Diagrams.SECTION));

        assertEquals(Archie.OK, code);
        assertEquals(once, Files.readString(theSettings()));
        assertEquals("", printed(out));
    }

    /// The settings of the decks: on or off, a comment of ours after the value, and their port.
    private static String theDecks(boolean on) {
        String ours = on + "  " + COMMENT + " ours";
        return settings().section(Slidev.SECTION, Settings.ENABLED, ours, key(PORT), A_PORT).text();
    }

    @Test
    void offTurnsASectionOffAndKeepsItsValues() throws IOException {
        Files.writeString(theSettings(), theDecks(true));

        init(off(Slidev.SECTION));
        init(off(Slidev.SECTION));

        assertEquals(theDecks(false), Files.readString(theSettings()));
    }

    @Test
    void allTurnsEverySectionOnAndResetTurnsThemOff() {
        assertEquals(Archie.OK, archie(Init.COMMAND, Archie.ALL));
        assertEquals(sections(), on());

        assertEquals(Archie.OK, archie(Init.COMMAND, RESET));
        assertEquals(List.of(), on());

        assertEquals(Archie.OK, archie(Init.COMMAND, Brief.SECTION, Jira.COMMAND));
        assertEquals(Archie.OK, archie(Init.COMMAND, OFF, Archie.ALL));
        assertEquals(List.of(), on());
    }

    static Stream<List<String>> whatInitDoesNotTake() {
        String noSection = "decks";
        return Stream.of(
                List.of(OFF),
                List.of(Adr.COMMAND, OFF),
                List.of(noSection),
                List.of(Brief.SECTION, Archie.ALL),
                List.of(LOCAL),
                List.of(OFF, GLOBAL),
                List.of(Jira.COMMAND, LOCAL, GLOBAL),
                List.of(Adr.COMMAND, LOCAL));
    }

    @ParameterizedTest
    @MethodSource("whatInitDoesNotTake")
    void whatInitDoesNotTakeIsRefusedWithItsUsage(List<String> typed) {
        List<String> words = new ArrayList<>(List.of(Init.COMMAND));
        words.addAll(typed);

        int code = archie(words.toArray(String[]::new));

        assertEquals(Archie.REFUSED, code);
        assertEquals(lines(Archie.said(Refused.usage(Init.usage()).getMessage())), printed(err));
        assertFalse(Files.exists(theSettings()));
    }

    @Test
    void initOfTheBriefsWritesTheSkillAndLeavesOneThatIsThere() throws IOException {
        String ours = "our own brief\n";
        init(asked(Brief.SECTION));

        Path skill = repository.resolve(Brief.SKILL);
        assertEquals(Brief.seed(), Files.readString(skill));
        assertEquals(
                List.of(Init.SETTINGS, Brief.SKILL, Brief.skill(Init.DRY)),
                out.portable().lines().toList());

        Files.writeString(skill, ours);
        init(asked(Brief.SECTION));

        assertEquals(ours, Files.readString(skill));
    }

    @Test
    void initOfTheBriefsWritesTheSkillOfOneHomePerFact() throws IOException {
        init(asked(Brief.SECTION));

        theSkillIsWritten(Init.DRY);
    }

    @Test
    void initWritesTheSkillOfThePagesWhereTheBriefsAndConfluenceAreOn() throws IOException {
        init(asked(Brief.SECTION, Confluence.COMMAND));

        theSkillIsWritten(Init.PAGES);
    }

    /// A skill the tool brings is in the repository as the tool packs it, and its line is printed.
    private void theSkillIsWritten(String name) throws IOException {
        String skill = Brief.skill(name);
        assertEquals(Brief.seed(Brief.packed(name)), Files.readString(repository.resolve(skill)));
        assertTrue(out.portable().lines().toList().contains(skill), out.portable());
    }

    @ParameterizedTest
    @ValueSource(strings = {Brief.SECTION, Confluence.COMMAND})
    void oneOfTheTwoSectionsAloneWritesNoSkillOfThePages(String section) {
        init(asked(section));

        assertFalse(Files.exists(repository.resolve(Brief.skill(Init.PAGES))));
    }

    @ParameterizedTest
    @ValueSource(strings = {Confluence.COMMAND, Jira.COMMAND})
    void initOfASectionOfTheSiteKeepsTheCacheOutOfGitOnce(String section) throws IOException {
        init(asked(section));
        init(asked(section));

        assertEquals(lines(Cache.FILE), Files.readString(repository.resolve(Init.IGNORED)));
        assertEquals(List.of(Init.SETTINGS, Init.IGNORED), out.portable().lines().toList());
    }

    @ParameterizedTest
    @ValueSource(strings = {"build/\n", "build/"})
    void theLinesGitIgnoresStayAndTheCacheIsALineMore(String theirs) throws IOException {
        Path ignored = Files.writeString(repository.resolve(Init.IGNORED), theirs);

        init(asked(Confluence.COMMAND));

        assertEquals(theirs.strip() + "\n" + lines(Cache.FILE), Files.readString(ignored));
    }

    @ParameterizedTest
    @ValueSource(strings = {LOCAL, GLOBAL})
    void aSectionOfTheSiteTurnedOnForThePersonHasTheCacheGitIgnored(String place)
            throws IOException {
        archie(Init.COMMAND, Confluence.COMMAND, place);

        assertEquals(lines(Cache.FILE), Files.readString(repository.resolve(Init.IGNORED)));
    }

    @Test
    void initWhereALineOfThePersonTurnsASectionOfTheSiteOnHasTheCacheGitIgnored()
            throws IOException {
        AccountTest.own(repository, lines(CONFLUENCE_ON));

        init();

        assertEquals(lines(Cache.FILE), Files.readString(repository.resolve(Init.IGNORED)));
    }

    @Test
    void initOfASectionThatAsksNoSiteHasNothingGitIgnored() {
        init(asked(Slidev.SECTION));

        assertFalse(Files.exists(repository.resolve(Init.IGNORED)));
    }

    @Test
    void initOfTheDrawingsWritesTheStyleAndLeavesOneThatIsThere() throws IOException {
        String ours = "our own style\n";
        init(asked(Diagrams.SECTION));

        Path style = Diagrams.style(repository);
        assertEquals(Diagrams.seed(), Files.readString(style));
        assertEquals(
                List.of(Init.SETTINGS, ofTheRepository(style)), out.portable().lines().toList());

        Files.writeString(style, ours);
        init(asked(Diagrams.SECTION));

        assertEquals(ours, Files.readString(style));
    }

    @Test
    void initWritesWhatASectionNeedsThatWasTurnedOnByHand() throws IOException {
        Files.writeString(theSettings(), settings().on(Brief.SECTION).text());

        init();

        assertTrue(Files.isRegularFile(repository.resolve(Brief.SKILL)));
    }

    @Test
    void initOfTheRecordsWritesTheTemplateOfTheToolAndLeavesOneThatIsThere() throws IOException {
        String ours = "our own template\n";
        Files.writeString(theSettings(), oneFolder().text());
        Path template = repository.resolve(RECORDS).resolve(Adr.TEMPLATE);

        init(asked(Adr.COMMAND));

        assertEquals(Adr.template(), Files.readString(template));
        assertEquals(lines(path(RECORDS, Adr.TEMPLATE), Adr.SKILL), out.portable());

        Files.writeString(template, ours);
        init(asked(Adr.COMMAND));

        assertEquals(ours, Files.readString(template));
    }

    @Test
    void initOfTheRecordsWritesTheTemplateIntoEachOfTheFoldersTheSettingsName() throws IOException {
        Files.writeString(theSettings(), twoSets());

        init(asked(Adr.COMMAND));

        assertEquals(
                lines(
                        path(RECORDS, Adr.TEMPLATE),
                        path(RECORDS_OF_THE_GUILD, Adr.TEMPLATE),
                        Adr.SKILL),
                out.portable());
        assertEquals(
                Adr.template(),
                Files.readString(repository.resolve(RECORDS_OF_THE_GUILD).resolve(Adr.TEMPLATE)));
    }

    @Test
    void initOfTheRecordsWritesTheSkillOfTheSummaryAndLeavesOneThatIsThere() throws IOException {
        String ours = "our own summary\n";
        Path skill = repository.resolve(Adr.SKILL);

        init(asked(Adr.COMMAND));

        assertEquals(Adr.seed(), Files.readString(skill));

        Files.writeString(skill, ours);
        init(asked(Adr.COMMAND));

        assertEquals(ours, Files.readString(skill));
    }

    @Test
    void initOfNoSectionWritesNoTemplateOfTheRecords() throws IOException {
        init();

        try (Stream<Path> written = Files.list(repository)) {
            assertEquals(List.of(theSettings()), written.toList());
        }
    }

    @Test
    void aProgramThatIsNotOnThePathIsSaidForASectionThatIsOn() throws IOException {
        Files.writeString(
                theSettings(),
                settings()
                        .on(Slidev.SECTION)
                        .on(Brief.SECTION, key(Brief.PROGRAM), ANOTHER)
                        .text());
        found.add(Archie.DOCKER);

        init();

        String notFound = Init.NOT_FOUND.formatted(Brief.SECTION, ANOTHER);
        assertFalse(printed(err).contains(Archie.DOCKER), printed(err));
        assertTrue(printed(err).contains(Archie.said(notFound)), printed(err));
        assertTrue(printed(err).contains(lines(Archie.said(Init.CHECK))), printed(err));
    }

    @Test
    void aSiteWithoutItsAddressIsSaidForASectionThatIsOn() {
        init(asked(Confluence.COMMAND));

        String noValue = Init.NO_VALUE.formatted(Confluence.COMMAND, Confluence.HOST);
        assertTrue(printed(err).contains(Archie.said(noValue)), printed(err));
    }

    @Test
    void forASectionThatIsOffNothingIsLookedFor() {
        init();

        assertEquals(List.of(), lookedFor);
        assertEquals(Init.NEXT, printed(err));
    }

    private List<String> on() {
        Settings settings = Settings.of(repository);
        return sections().stream().filter(settings::on).toList();
    }

    /// Every section off, as `--all --off` asks, and with `reset` as `--reset` does.
    private static Init.Asked everySectionOff(boolean reset) {
        return new Init.Asked(List.of(), true, true, reset);
    }

    @Test
    void thePersonIsAskedForTheirNameOnlyWhileNoPlaceGivesIt() throws IOException {
        Account account = AccountTest.of(repository);

        assertTrue(Init.asks(Init.Asked.NOTHING, account));
        assertFalse(Init.asks(asked(Brief.SECTION), account));

        AccountTest.own(repository, lines(GRETAS_NAME));

        assertFalse(Init.asks(Init.Asked.NOTHING, account));
    }

    @Test
    void resetForgetsTheNameAndKeepsEveryOtherLineOfThePerson() throws IOException {
        Path own = AccountTest.own(repository, lines(A_LINE_OF_THE_PERSON, GRETAS_NAME));

        init(everySectionOff(true));

        assertEquals(lines(A_LINE_OF_THE_PERSON), Files.readString(own));
        String forgot = Init.FORGOT_NAME.formatted(Adr.APPROVER, Account.FILE);
        assertTrue(printed(err).contains(Archie.said(forgot)), printed(err));
        assertTrue(Init.asks(Init.Asked.NOTHING, AccountTest.of(repository)));
    }

    @Test
    void resetRemovesAFileOfThePersonThatHeldTheNameOnly() {
        init(ARCHIE);

        init(everySectionOff(true));

        assertFalse(Files.exists(repository.resolve(Account.FILE)));
    }

    @Test
    void everySectionOffIsNoResetAndKeepsTheName() throws IOException {
        Path own = AccountTest.own(repository, lines(GRETAS_NAME));

        init(everySectionOff(false));

        assertEquals(lines(GRETAS_NAME), Files.readString(own));
    }

    /// Writes the line as the person's file of the home folder.
    private void inTheHomeFolder(String line) throws IOException {
        AccountTest.own(Files.createDirectories(AccountTest.home(repository)), lines(line));
    }

    @Test
    void aNameAnotherPlaceGivesStaysAndResetSaysWhere() throws IOException {
        inTheHomeFolder(GRETAS_NAME);

        init(everySectionOff(true));

        assertEquals(GRETA, approver());
        String stays = Init.NAME_STAYS.formatted(Account.OF_THE_HOME_FOLDER);
        assertTrue(printed(err).contains(Archie.said(stays)), printed(err));
    }

    @Test
    void aSectionThePersonTurnedOffIsTurnedOnInTheSettingsAndInitSaysItStaysOff()
            throws IOException {
        inTheHomeFolder(JIRA_OFF);

        init(asked(Jira.COMMAND));

        assertEquals(List.of(Jira.COMMAND), on());
        String person = Settings.of(repository, AccountTest.of(repository)).person(Jira.COMMAND);
        String offHere = Init.OFF_HERE.formatted(Jira.COMMAND, person);
        String noValue = Init.NO_VALUE.formatted(Jira.COMMAND, Confluence.HOST);
        assertTrue(printed(err).contains(Archie.said(offHere)), printed(err));
        assertFalse(printed(err).contains(noValue), printed(err));
    }

    /// The tool on the machine of the invented person, so the flags are read as a terminal gives
    /// them.
    private int archie(String... words) {
        return new Archie(out.stream(), err.stream(), false, repository, AccountTest.of(repository))
                .run(words);
    }

    private Path ofTheHomeFolder() {
        return AccountTest.home(repository).resolve(Account.FILE);
    }

    /// `archie init jira --off --global`, as a terminal gives it.
    private int theIssuesOffInEveryRepository() {
        return archie(Init.COMMAND, Jira.COMMAND, OFF, GLOBAL);
    }

    @Test
    void globalTurnsASectionOffForThePersonInEveryRepositoryAndWritesNothingOfThisOne()
            throws IOException {
        int code = theIssuesOffInEveryRepository();

        assertEquals(Archie.OK, code, printed(err));
        assertEquals(lines(JIRA_OFF), Files.readString(ofTheHomeFolder()));
        assertEquals(lines(Account.OF_THE_HOME_FOLDER), printed(out));
        String isOff = Init.IS_OFF_IN.formatted(Jira.COMMAND, Account.OF_THE_HOME_FOLDER);
        assertTrue(printed(err).contains(Archie.said(isOff)), printed(err));
        assertFalse(Files.exists(theSettings()));
        assertFalse(Files.exists(repository.resolve(Account.FILE)));
    }

    @Test
    void localTurnsASectionOnForThePersonInThisRepositoryAndLeavesItsSettingsAsTheyAre()
            throws IOException {
        String turnedOff = settings().off(Brief.SECTION).text();
        Files.writeString(theSettings(), turnedOff);

        int code = archie(Init.COMMAND, Brief.SECTION, LOCAL);

        assertEquals(Archie.OK, code, printed(err));
        assertEquals(
                lines(line(Settings.line(Brief.SECTION), true)),
                Files.readString(repository.resolve(Account.FILE)));
        assertEquals(lines(Account.FILE), printed(out));
        assertEquals(turnedOff, Files.readString(theSettings()));
        assertFalse(Files.exists(repository.resolve(Brief.SKILL)));
        assertFalse(Files.exists(ofTheHomeFolder()));
    }

    @Test
    void aSecondRunForThePersonWritesNothing() {
        theIssuesOffInEveryRepository();
        out.reset();

        theIssuesOffInEveryRepository();

        assertEquals("", printed(out));
    }

    @Test
    void allAndResetTakeEverySectionForThePersonToo() throws IOException {
        inTheHomeFolder(GRETAS_NAME);

        archie(Init.COMMAND, Archie.ALL, OFF, GLOBAL);

        List<String> turnedOff = new ArrayList<>(List.of(GRETAS_NAME));
        sections().forEach(section -> turnedOff.add(line(Settings.line(section), false)));
        assertEquals(turnedOff, Files.readAllLines(ofTheHomeFolder()));

        archie(Init.COMMAND, RESET, GLOBAL);

        assertEquals(lines(GRETAS_NAME), Files.readString(ofTheHomeFolder()));
    }

    private static Init.Asked asked(String... sections) {
        return new Init.Asked(List.of(sections), false, false, false);
    }

    /// Those sections off, as `--off` asks.
    private static Init.Asked off(String... sections) {
        return new Init.Asked(List.of(sections), false, true, false);
    }

    private int init(Init.Asked asked) {
        return Init.run(
                repository,
                out.stream(),
                err.stream(),
                null,
                asked,
                program -> {
                    lookedFor.add(program);
                    return found.contains(program);
                },
                AccountTest.of(repository));
    }

    private static int indexOfSetting(List<String> lines, String setting) {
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
