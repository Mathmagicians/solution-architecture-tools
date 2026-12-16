package dk.mathmagicians.archie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dk.mathmagicians.archie.atlassian.Confluence;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/// `archie init`, in the folder of a repository: the file of settings it writes, and what it leaves
/// alone.
class InitTest {

    @TempDir Path repository;

    private static final String SETTINGS = "archie.yaml";
    private static final String STYLE = "docs/diagrams/diagrams.css";
    private static final String SETTINGS_THAT_ARE_THERE =
            "atlassian-host: https://example.atlassian.net\n";
    private static final String APPROVER = "ADR_APPROVER";

    private final Printed out = new Printed();
    private final Printed err = new Printed();

    /// the programs that are on the path of the test, and the ones init looked for
    private final List<String> found = new ArrayList<>();

    private final List<String> lookedFor = new ArrayList<>();

    private int init() {
        return init(Init.Asked.NOTHING);
    }

    private int init(String named) {
        return Init.run(repository, out.stream(), err.stream(), named);
    }

    /// How the person's name is spelled in an approval, as their own file of the repository says.
    private String approver() {
        return AccountTest.of(repository).valueOr(APPROVER, null);
    }

    @Test
    void initWritesTheFileOfSettingsAndPrintsItsName() {
        int code = init();

        assertEquals(Archie.OK, code);
        assertTrue(Files.isRegularFile(repository.resolve(SETTINGS)));
        assertEquals(SETTINGS + "\n", out.portable());
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "atlassian-host:",
                "root-page:",
                "pages:",
                "people:",
                "default-status:",
                "# jira-server:",
                "# drawio-macro:",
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

        assertEquals(Archie.OK, code);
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
    void initWhereTheFileIsThereWritesNothingAndSaysHowAFreshOneIsGot() throws IOException {
        Path settings = repository.resolve(SETTINGS);
        Files.writeString(settings, SETTINGS_THAT_ARE_THERE);

        int code = init();

        assertEquals(Archie.OK, code);
        assertEquals(SETTINGS_THAT_ARE_THERE, Files.readString(settings));
        assertTrue(printed(err).contains(SETTINGS + " is there"), printed(err));
        assertTrue(printed(err).contains("delete it"), printed(err));
        assertEquals("", printed(out));
    }

    @ParameterizedTest
    @ValueSource(strings = {"confluence", "jira", "slidev", "diagrams", "brief"})
    void inTheFileInitWritesEverySectionThatNeedsSomethingOutsideTheToolIsOff(String section)
            throws IOException {
        init();

        assertFalse(Settings.of(repository).on(section));
        List<String> lines = Files.readAllLines(repository.resolve(SETTINGS));
        int at = lines.indexOf(section + ":");
        assertEquals("  enabled: false", lines.get(at + 2), section);
        assertTrue(lines.get(at + 1).strip().startsWith("#"), section + ".enabled has no comment");
    }

    @Test
    void initOfASectionTurnsItOnAndLeavesEveryOtherLineAsItIs() throws IOException {
        init();
        List<String> written = Files.readAllLines(repository.resolve(SETTINGS));
        out.reset();

        int code = init(asked("slidev"));

        List<String> turnedOn = Files.readAllLines(repository.resolve(SETTINGS));
        List<String> changed = new ArrayList<>(turnedOn);
        changed.removeAll(written);
        assertEquals(Archie.OK, code);
        assertEquals(List.of("  enabled: true"), changed);
        assertEquals(written.size(), turnedOn.size());
        assertEquals(List.of("slidev"), on());
        assertEquals(SETTINGS + "\n", printed(out));
    }

    @Test
    void aSectionTheFileDoesNotNameIsAddedAtItsEnd() throws IOException {
        Files.writeString(repository.resolve(SETTINGS), SETTINGS_THAT_ARE_THERE);

        init(asked("diagrams"));

        assertEquals(
                SETTINGS_THAT_ARE_THERE + "\ndiagrams:\n  enabled: true\n",
                Files.readString(repository.resolve(SETTINGS)));
    }

    @Test
    void aSectionWithoutTheLineGetsItUnderItsName() throws IOException {
        Files.writeString(repository.resolve(SETTINGS), "slidev:\n  port: 4000\nadr:\n");

        init(asked("slidev"));

        assertEquals(
                "slidev:\n  enabled: true\n  port: 4000\nadr:\n",
                Files.readString(repository.resolve(SETTINGS)));
    }

    @Test
    void aSecondInitOfASectionWritesNothing() throws IOException {
        init(asked("diagrams"));
        String once = Files.readString(repository.resolve(SETTINGS));
        out.reset();

        int code = init(asked("diagrams"));

        assertEquals(Archie.OK, code);
        assertEquals(once, Files.readString(repository.resolve(SETTINGS)));
        assertEquals("", printed(out));
    }

    @Test
    void offTurnsASectionOffAndKeepsItsValues() throws IOException {
        Files.writeString(
                repository.resolve(SETTINGS), "slidev:\n  enabled: true  # ours\n  port: 4000\n");

        init(new Init.Asked(List.of("slidev"), false, true, false));
        init(new Init.Asked(List.of("slidev"), false, true, false));

        assertEquals(
                "slidev:\n  enabled: false  # ours\n  port: 4000\n",
                Files.readString(repository.resolve(SETTINGS)));
    }

    @Test
    void allTurnsEverySectionOnAndResetTurnsThemOff() {
        Archie tool =
                new Archie(
                        out.stream(), err.stream(), false, repository, AccountTest.of(repository));

        assertEquals(Archie.OK, tool.run("init", "--all"));
        assertEquals(List.of("confluence", "jira", "slidev", "diagrams", "brief"), on());

        assertEquals(Archie.OK, tool.run("init", "--reset"));
        assertEquals(List.of(), on());

        assertEquals(Archie.OK, tool.run("init", "brief", "jira"));
        assertEquals(Archie.OK, tool.run("init", "--off", "--all"));
        assertEquals(List.of(), on());
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "--off",
                "adr --off",
                "decks",
                "brief --all",
                "--local",
                "--off --global",
                "jira --local --global",
                "adr --local"
            })
    void whatInitDoesNotTakeIsRefusedWithItsUsage(String line) {
        Archie tool =
                new Archie(
                        out.stream(), err.stream(), false, repository, AccountTest.of(repository));
        List<String> words = new ArrayList<>(List.of("init"));
        words.addAll(List.of(line.split(" ")));

        int code = tool.run(words.toArray(String[]::new));

        assertEquals(Archie.REFUSED, code);
        assertTrue(printed(err).contains("archie init --reset"), printed(err));
        assertFalse(Files.exists(repository.resolve(SETTINGS)));
    }

    @Test
    void initOfTheBriefsWritesTheSkillAndLeavesOneThatIsThere() throws IOException {
        init(asked("brief"));

        Path skill = repository.resolve(Brief.SKILL);
        assertEquals(Brief.seed(), Files.readString(skill));
        assertEquals(
                List.of(SETTINGS, Brief.SKILL, Brief.skill(Init.DRY)),
                out.portable().lines().toList());

        Files.writeString(skill, "our own brief\n");
        init(asked("brief"));

        assertEquals("our own brief\n", Files.readString(skill));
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

    @Test
    void initOfTheDrawingsWritesTheStyleAndLeavesOneThatIsThere() throws IOException {
        init(asked("diagrams"));

        Path style = repository.resolve(STYLE);
        assertEquals(Diagrams.seed(), Files.readString(style));
        assertEquals(List.of(SETTINGS, STYLE), out.portable().lines().toList());

        Files.writeString(style, "our own style\n");
        init(asked("diagrams"));

        assertEquals("our own style\n", Files.readString(style));
    }

    @Test
    void initWritesWhatASectionNeedsThatWasTurnedOnByHand() throws IOException {
        Files.writeString(repository.resolve(SETTINGS), "brief:\n  enabled: true\n");

        init();

        assertTrue(Files.isRegularFile(repository.resolve(Brief.SKILL)));
    }

    @Test
    void initOfTheRecordsWritesTheTemplateOfTheToolAndLeavesOneThatIsThere() throws IOException {
        Files.writeString(repository.resolve(SETTINGS), "adr:\n  records: records\n");
        Path template = repository.resolve("records").resolve(Adr.TEMPLATE);

        init(asked("adr"));

        assertEquals(Adr.template(), Files.readString(template));
        assertEquals("records/" + Adr.TEMPLATE + "\n" + Adr.SKILL + "\n", out.portable());

        Files.writeString(template, "our own template\n");
        init(asked("adr"));

        assertEquals("our own template\n", Files.readString(template));
    }

    @Test
    void initOfTheRecordsWritesTheTemplateIntoEachOfTheFoldersTheSettingsName() throws IOException {
        Files.writeString(
                repository.resolve(SETTINGS),
                "adr:\n  records:\n    burrow: records\n    guild: guild/records\n");

        init(asked("adr"));

        assertEquals(
                "records/%1$s\nguild/records/%1$s\n%2$s\n".formatted(Adr.TEMPLATE, Adr.SKILL),
                out.portable());
        assertEquals(
                Adr.template(),
                Files.readString(repository.resolve("guild/records").resolve(Adr.TEMPLATE)));
    }

    @Test
    void initOfTheRecordsWritesTheSkillOfTheSummaryAndLeavesOneThatIsThere() throws IOException {
        Path skill = repository.resolve(Adr.SKILL);

        init(asked("adr"));

        assertEquals(Adr.seed(), Files.readString(skill));

        Files.writeString(skill, "our own summary\n");
        init(asked("adr"));

        assertEquals("our own summary\n", Files.readString(skill));
    }

    @Test
    void initOfNoSectionWritesNoTemplateOfTheRecords() {
        init();

        assertFalse(Files.exists(repository.resolve("docs")));
    }

    @Test
    void aProgramThatIsNotOnThePathIsSaidForASectionThatIsOn() throws IOException {
        Files.writeString(
                repository.resolve(SETTINGS),
                "slidev:\n  enabled: true\nbrief:\n  enabled: true\n  program: another\n");
        found.add("docker");

        init();

        assertFalse(printed(err).contains("docker"), printed(err));
        assertTrue(printed(err).contains("brief is on, and another is not found"), printed(err));
        assertTrue(
                printed(err)
                        .contains(
                                "archie: next, run archie check: it tests that external tools you"
                                        + " have enabled work on this machine\n"),
                printed(err));
    }

    @Test
    void aSiteWithoutItsAddressIsSaidForASectionThatIsOn() {
        init(asked("confluence"));

        assertTrue(
                printed(err)
                        .contains("confluence is on, and the setting atlassian-host has no value"),
                printed(err));
    }

    @Test
    void forASectionThatIsOffNothingIsLookedFor() {
        init();

        assertEquals(List.of(), lookedFor);
        assertFalse(printed(err).contains("is not found"), printed(err));
    }

    private List<String> on() {
        Settings settings = Settings.of(repository);
        return List.of("confluence", "jira", "slidev", "diagrams", "brief").stream()
                .filter(settings::on)
                .toList();
    }

    private static final Init.Asked RESET = new Init.Asked(List.of(), true, true, true);

    @Test
    void thePersonIsAskedForTheirNameOnlyWhileNoPlaceGivesIt() throws IOException {
        Account account = AccountTest.of(repository);

        assertTrue(Init.asks(Init.Asked.NOTHING, account));
        assertFalse(Init.asks(asked("brief"), account));

        AccountTest.own(repository, APPROVER + "=@Greta.Gnome\n");

        assertFalse(Init.asks(Init.Asked.NOTHING, account));
    }

    @Test
    void resetForgetsTheNameAndKeepsEveryOtherLineOfThePerson() throws IOException {
        Path own = AccountTest.own(repository, "JIRA_USER=greta\n" + APPROVER + "=@Greta.Gnome\n");

        init(RESET);

        assertEquals("JIRA_USER=greta\n", Files.readString(own));
        assertTrue(printed(err).contains("forgot your name for an approval"), printed(err));
        assertTrue(Init.asks(Init.Asked.NOTHING, AccountTest.of(repository)));
    }

    @Test
    void resetRemovesAFileOfThePersonThatHeldTheNameOnly() {
        init("@Archie.Diagnome");

        init(RESET);

        assertFalse(Files.exists(repository.resolve(Account.FILE)));
    }

    @Test
    void everySectionOffIsNoResetAndKeepsTheName() throws IOException {
        Path own = AccountTest.own(repository, APPROVER + "=@Greta.Gnome\n");

        init(new Init.Asked(List.of(), true, true, false));

        assertEquals(APPROVER + "=@Greta.Gnome\n", Files.readString(own));
    }

    @Test
    void aNameAnotherPlaceGivesStaysAndResetSaysWhere() throws IOException {
        AccountTest.own(
                Files.createDirectories(AccountTest.home(repository)),
                APPROVER + "=@Greta.Gnome\n");

        init(RESET);

        assertEquals("@Greta.Gnome", approver());
        assertTrue(printed(err).contains("your name stays in ~/.archie"), printed(err));
    }

    @Test
    void aSectionThePersonTurnedOffIsTurnedOnInTheSettingsAndInitSaysItStaysOff()
            throws IOException {
        AccountTest.own(
                Files.createDirectories(AccountTest.home(repository)), "JIRA_ENABLED=false\n");

        init(asked("jira"));

        assertEquals(List.of("jira"), on());
        assertTrue(
                printed(err)
                        .contains(
                                "jira is on in archie.yaml, and this machine turns it off:"
                                        + " JIRA_ENABLED=false in ~/.archie"),
                printed(err));
        assertFalse(printed(err).contains("the setting atlassian-host has no value"), printed(err));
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

    @Test
    void globalTurnsASectionOffForThePersonInEveryRepositoryAndWritesNothingOfThisOne()
            throws IOException {
        int code = archie("init", "jira", "--off", "--global");

        assertEquals(Archie.OK, code, printed(err));
        assertEquals("JIRA_ENABLED=false\n", Files.readString(ofTheHomeFolder()));
        assertEquals("~/.archie\n", printed(out));
        assertTrue(printed(err).contains("archie: jira is off in ~/.archie"), printed(err));
        assertFalse(Files.exists(repository.resolve(SETTINGS)));
        assertFalse(Files.exists(repository.resolve(Account.FILE)));
    }

    @Test
    void localTurnsASectionOnForThePersonInThisRepositoryAndLeavesItsSettingsAsTheyAre()
            throws IOException {
        Files.writeString(repository.resolve(SETTINGS), "brief:\n  enabled: false\n");

        int code = archie("init", "brief", "--local");

        assertEquals(Archie.OK, code, printed(err));
        assertEquals("BRIEF_ENABLED=true\n", Files.readString(repository.resolve(Account.FILE)));
        assertEquals(".archie\n", printed(out));
        assertEquals("brief:\n  enabled: false\n", Files.readString(repository.resolve(SETTINGS)));
        assertFalse(Files.exists(repository.resolve(Brief.SKILL)));
        assertFalse(Files.exists(ofTheHomeFolder()));
    }

    @Test
    void aSecondRunForThePersonWritesNothing() {
        archie("init", "jira", "--off", "--global");
        out.reset();

        archie("init", "jira", "--off", "--global");

        assertEquals("", printed(out));
    }

    @Test
    void allAndResetTakeEverySectionForThePersonToo() throws IOException {
        AccountTest.own(
                Files.createDirectories(AccountTest.home(repository)),
                APPROVER + "=@Greta.Gnome\n");

        archie("init", "--all", "--off", "--global");

        assertEquals(
                List.of(
                        APPROVER + "=@Greta.Gnome",
                        "CONFLUENCE_ENABLED=false",
                        "JIRA_ENABLED=false",
                        "SLIDEV_ENABLED=false",
                        "DIAGRAMS_ENABLED=false",
                        "BRIEF_ENABLED=false"),
                Files.readAllLines(ofTheHomeFolder()));

        archie("init", "--reset", "--global");

        assertEquals(APPROVER + "=@Greta.Gnome\n", Files.readString(ofTheHomeFolder()));
    }

    private static Init.Asked asked(String... sections) {
        return new Init.Asked(List.of(sections), false, false, false);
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
