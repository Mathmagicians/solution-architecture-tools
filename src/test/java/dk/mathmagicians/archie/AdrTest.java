package dk.mathmagicians.archie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class AdrTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 12);
    private static final String SETTINGS = "archie.yaml";
    private static final String RECORDS = "pages/adr";
    private static final String SETTINGS_OF_THE_RECORDS = "adr:\n  records: " + RECORDS + "\n";

    /// Two sets of records, the burrow's first and the guild's, each under its name.
    private static final String GUILD = "guild";

    private static final String RECORDS_OF_THE_GUILD = "guild/adr";
    private static final String SETTINGS_OF_TWO_SETS =
            "adr:\n  records:\n    burrow: %s\n    %s: %s\n"
                    .formatted(RECORDS, GUILD, RECORDS_OF_THE_GUILD);

    /// The records of the tests, by title and by file.
    private static final String HAT_TITLE = "The hat is pointed";

    private static final String HAT = "adr001-the-hat-is-pointed.md";
    private static final String BEARD_TITLE = "The beard is white";
    private static final String BEARD = "adr002-the-beard-is-white.md";
    private static final String PAGES_TITLE = "Archie mirrors her pages";
    private static final String PAGES = "adr001-archie-mirrors-her-pages.md";

    private static final String ARCHIE = "@Archie.Diagnome";
    private static final String GRETA = "@Greta.Gnome";
    private static final String DIGBY = "@Digby.Spade";

    private static final String DECISION = "cb45b6a";
    private static final String NEWER = "9d0e1f2";
    private static final String DIFF = "-three stages\n+four stages\n";
    private static final String LABEL = "<sub>`[0]-[0]` kept by `archie adr`</sub>";

    private static final Pattern STAMP =
            Pattern.compile("^\\| (?:Status|Approved by) \\| (.*) \\|$");

    @TempDir Path folder;

    private final Printed out = new Printed();
    private final Printed err = new Printed();
    private String githubUser = "archie";

    @BeforeEach
    void theSettingsNameTheFolderOfTheRecords() throws IOException {
        Files.writeString(folder.resolve(SETTINGS), SETTINGS_OF_THE_RECORDS);
    }

    private void run(String... words) {
        run(List.of(), words);
    }

    private void run(List<String> approvers, String... words) {
        run(new Adr.Asked(List.of(words), approvers));
    }

    private void run(Adr.Asked asked) {
        Adr.run(
                folder,
                out.stream(),
                err.stream(),
                TODAY,
                new Account(folder, folder.resolve("home"), name -> null),
                () -> githubUser,
                this::machine,
                asked);
    }

    /// The git and the claude of the test: what a command prints, by the command as it is typed. A
    /// command no test named ends with 1.
    private final Map<String, String> answers = new LinkedHashMap<>();

    private final List<List<String>> ran = new ArrayList<>();

    private Slidev.Docker.Answer machine(List<String> command) {
        ran.add(command);
        String printed = answers.get(String.join(" ", command));
        return new Slidev.Docker.Answer(printed == null ? 1 : 0, printed == null ? "" : printed);
    }

    private static String path(String name) {
        return RECORDS + "/" + name;
    }

    @Test
    void checkSaysTheRecordsAreOnWithTheVersionGitSays() {
        answers.put("git --version", "git version 2.47.1\n");

        Adr.check(this::machine, out.stream());

        assertEquals("adr: on, git answers: git version 2.47.1\n", out.portable());
    }

    @Test
    void checkIsRefusedWhereGitDoesNotAnswer() {
        Refused refused = assertThrows(Refused.class, () -> Adr.check(this::machine, out.stream()));

        assertEquals("git --version ended with 1", refused.getMessage());
    }

    /// The history git has of a record: the commit `cb45b6a`, in which it says Decided, under a
    /// newer one in which it says In review, and the diff of the file against the first.
    private void gitHoldsTheDecisionOf(String name) {
        String file = path(name);
        answers.put(
                "git log --format=%h -S| Status | Decided | -- " + file, NEWER + "\n" + DECISION);
        answers.put("git show " + NEWER + ":./" + file, "| Status | In review |\n");
        answers.put("git show " + DECISION + ":./" + file, "| Status | Decided |\n");
        answers.put("git diff " + DECISION + " -- " + file, DIFF);
    }

    private String changelog(String name) throws IOException {
        String written = Files.readString(record(name));
        int from = written.indexOf("## Changelog");
        return from < 0 ? "" : written.substring(from, written.indexOf("## Impact"));
    }

    private String printed() {
        return out.text();
    }

    private Path record(String name) {
        return folder.resolve(RECORDS).resolve(name);
    }

    /// The status of a record and who approved it, as its two rows say: `Decided, @archie`.
    private String stamp(String name) throws IOException {
        return Files.readAllLines(record(name)).stream()
                .map(STAMP::matcher)
                .filter(Matcher::matches)
                .map(row -> row.group(1))
                .reduce((status, approvers) -> status + ", " + approvers)
                .orElse("");
    }

    @Test
    void reviewMovesADraftToInReviewAndPrintsItsFile() throws IOException {
        run("add", HAT_TITLE);
        out.reset();

        run("review");

        assertEquals(record(HAT) + "\n", printed());
        assertEquals("In review, Pending", stamp(HAT));
    }

    @Test
    void reviewLeavesARecordThatIsDecidedAndPrintsNothing() throws IOException {
        run("add", HAT_TITLE);
        run("decide");
        out.reset();

        run("review");

        assertEquals("", printed());
        assertEquals("Decided, @archie", stamp(HAT));
    }

    @Test
    void reviewOfARecordThatIsNamedAndInReviewLeavesItAndSaysSo() throws IOException {
        run("add", HAT_TITLE);
        run("review");
        out.reset();

        run("review", "1");

        assertEquals("", printed());
        assertEquals(
                "archie: Record 1 is in review already. I will look for work elsewhere.\n",
                err.portable());
        assertEquals("In review, Pending", stamp(HAT));
    }

    @Test
    void reviewWithANumberMovesThatRecordOnly() throws IOException {
        run("add", HAT_TITLE);
        run("add", BEARD_TITLE);

        run("review", "2");

        assertEquals("Draft, Pending", stamp(HAT));
        assertEquals("In review, Pending", stamp(BEARD));
    }

    static Stream<Arguments> whoApproves() {
        return Stream.of(
                Arguments.of("the user of GitHub, where nothing else names one", "", "", "@archie"),
                Arguments.of("the setting, before the user of GitHub", "", ARCHIE, ARCHIE),
                Arguments.of("the flag, before the setting", GRETA, ARCHIE, GRETA));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("whoApproves")
    void decideMovesARecordInReviewToDecidedApprovedBy(
            String rule, String flag, String setting, String approver) throws IOException {
        if (!setting.isEmpty()) {
            AccountTest.own(folder, Adr.APPROVER + "=" + setting + "\n");
        }
        run("add", HAT_TITLE);
        run("review");

        run(flag.isEmpty() ? List.of() : List.of(flag), "decide");

        assertEquals("Decided, " + approver, stamp(HAT));
    }

    @Test
    void aSecondApproverOfADecidedRecordThatIsNamedIsStampedBesideTheFirst() throws IOException {
        run("add", HAT_TITLE);
        run(List.of(GRETA), "decide", "1");
        out.reset();

        run(List.of(DIGBY), "decide", "1");
        run(List.of(GRETA), "decide", "1");

        assertEquals("Decided, " + GRETA + ", " + DIGBY, stamp(HAT));
        assertEquals(record(HAT) + "\n", printed());
    }

    @Test
    void decideOfARecordThatIsNamedAndDecidedByThatApproverLeavesItAndSaysSo() throws IOException {
        run("add", HAT_TITLE);
        run(List.of(GRETA), "decide", "1");
        out.reset();

        run(List.of(GRETA), "decide", "1");

        assertEquals("", printed());
        assertEquals(
                "archie: Record 1 is decided already, approved by "
                        + GRETA
                        + ". I will go and dig for lost bits and bytes under the terminal.\n",
                err.portable());
        assertEquals("Decided, " + GRETA, stamp(HAT));
    }

    @Test
    void decideWithoutANumberStampsNoRecordThatIsDecidedAlreadyAndSaysNoLine() throws IOException {
        run("add", HAT_TITLE);
        run(List.of(GRETA), "decide");

        run(List.of(DIGBY), "decide");

        assertEquals("Decided, " + GRETA, stamp(HAT));
        assertEquals("", err.text());
    }

    @Test
    void decideWithNoApproverToNameIsRefusedAndMovesNothing() throws IOException {
        githubUser = null;
        run("add", HAT_TITLE);

        Refused refused = assertThrows(Refused.class, () -> run("decide"));

        assertEquals(
                "I need a name to stamp. Whisper it: --approver @you, or ADR_APPROVER=@you in"
                        + " .archie",
                refused.getMessage());
        assertEquals("Draft, Pending", stamp(HAT));
    }

    @Test
    void aStatusTheSettingsNameWinsOverTheOneOfTheTool() throws IOException {
        Files.writeString(
                folder.resolve(SETTINGS), SETTINGS_OF_THE_RECORDS + "  in-review: Under review\n");
        run("add", HAT_TITLE);

        run("review");

        assertEquals("Under review, Pending", stamp(HAT));
    }

    @Test
    void aNewRecordSaysTheWordTheSettingsHaveForADraftAndReviewMovesIt() throws IOException {
        Files.writeString(
                folder.resolve(SETTINGS), SETTINGS_OF_THE_RECORDS + "  draft: Proposed\n");

        run("add", HAT_TITLE);
        assertEquals("Proposed, Pending", stamp(HAT));

        run("review");
        assertEquals("In review, Pending", stamp(HAT));
    }

    /// Runs the words with the names of `--fix-approver`.
    private void fix(List<String> names, String... words) {
        run(new Adr.Asked(List.of(words), -1, List.of(), false, null, names));
    }

    @Test
    void decideWithFixApproverWritesTheNamesInPlaceOfTheOnesOfADecidedRecord() throws IOException {
        run("add", PAGES_TITLE);
        run(List.of(DIGBY), "decide", "1");
        out.reset();

        fix(List.of(ARCHIE, GRETA), "decide", "1");

        assertEquals(record(PAGES) + "\n", printed());
        assertEquals("Decided, " + ARCHIE + ", " + GRETA, stamp(PAGES));
    }

    @Test
    void aFixedApproverGetsALineInTheChangelogThatSaysWhoStoodThere() throws IOException {
        run("add", PAGES_TITLE);
        run(List.of(DIGBY), "decide", "1");

        fix(List.of(GRETA), "decide", "1");

        assertEquals(
                """
                ## Changelog

                - %1$s, %2$s: decided
                - %1$s, @archie: approved by %3$s, in place of %2$s

                %4$s

                """
                        .formatted(TODAY, DIGBY, GRETA, LABEL),
                changelog(PAGES));
    }

    @Test
    void fixApproverWithTheNamesTheRecordHasLeavesItAndSaysSo() throws IOException {
        run("add", PAGES_TITLE);
        run(List.of(GRETA), "decide", "1");
        String decided = Files.readString(record(PAGES));
        out.reset();

        fix(List.of(GRETA), "decide", "1");

        assertEquals("", printed());
        assertTrue(
                err.portable().startsWith("archie: Record 1 is decided already, approved by"),
                err.portable());
        assertEquals(decided, Files.readString(record(PAGES)));
    }

    @Test
    void fixApproverOfARecordThatIsNotDecidedIsRefusedAndTheRecordStays() throws IOException {
        run("add", PAGES_TITLE);

        Refused refused = assertThrows(Refused.class, () -> fix(List.of(GRETA), "decide", "1"));

        assertEquals(
                "Record 1 says Draft, so no approval stands in it for me to fix. The first name"
                        + " goes in with: archie adr decide 1",
                refused.getMessage());
        assertEquals("Draft, Pending", stamp(PAGES));
    }

    static Stream<Arguments> aFixThatIsNoForm() {
        return Stream.of(
                Arguments.of("without a number", List.of(), List.of("decide")),
                Arguments.of(
                        "with an approver to add beside it",
                        List.of(DIGBY),
                        List.of("decide", "1")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("aFixThatIsNoForm")
    void fixApproverIsRefusedWithTheUsage(String rule, List<String> approvers, List<String> words) {
        run("add", PAGES_TITLE);

        Refused refused =
                assertThrows(
                        Refused.class,
                        () ->
                                run(
                                        new Adr.Asked(
                                                words,
                                                -1,
                                                approvers,
                                                false,
                                                null,
                                                List.of(GRETA))));

        assertTrue(
                refused.getMessage().contains("decide <number>... --fix-approver <name>..."),
                refused.getMessage());
    }

    @Test
    void fixApproverWithRecordsTakesTheRecordOfThatFolder() throws IOException {
        theSettingsNameTwoSets();
        runOn(GUILD, "add", PAGES_TITLE);
        runOn(GUILD, "decide", "1");
        out.reset();

        run(new Adr.Asked(List.of("decide", "1"), -1, List.of(), false, GUILD, List.of(DIGBY)));

        assertEquals(ofTheGuild(PAGES) + "\n", printed());
        String written = Files.readString(ofTheGuild(PAGES));
        assertTrue(written.contains("| Approved by | " + DIGBY + " |"), written);
    }

    @Test
    void editIsNoSubcommandAndIsRefusedWithTheUsage() {
        run("add", PAGES_TITLE);

        Refused refused = assertThrows(Refused.class, () -> run(List.of(ARCHIE), "edit", "1"));

        assertTrue(refused.getMessage().startsWith("usage: archie adr"), refused.getMessage());
    }

    @Test
    void theTemplateOfTheFolderIsWrittenByInitAndAdrRefusesItWithItsUsage() {
        Refused refused = assertThrows(Refused.class, () -> run("init"));

        assertTrue(refused.getMessage().startsWith("usage: archie adr list"), refused.getMessage());
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "# ADR<number>: <title>\n",
                "| | Usability | Simplicity | Reliability | Security | Evolvability | In total |",
                "| Before | <2> |",
                "| After | <4> |",
                "| **Score** | **<+2>** |",
                "## Context",
                "## Decision",
                "## Consequences"
            })
    void theTemplateOfTheToolHasTheQualitiesAtAGlance(String part) {
        assertTrue(Adr.template().contains(part), Adr.template());
    }

    @Test
    void addWritesTheTemplateWithItsNumberItsTitleAndTheDay() throws IOException {
        run("add", "Archie", "mirrors", "her", "pages");

        Path added = record(PAGES);
        assertEquals(added + "\n", printed());
        String written = Files.readString(added);
        assertTrue(written.startsWith("# ADR001: " + PAGES_TITLE + "\n"), written);
        assertTrue(written.contains("| Created | " + TODAY + ", @archie |"), written);
        assertEquals("Draft, Pending", stamp(PAGES));
    }

    @Test
    void addWritesTheDayAloneWhereNoPlaceGivesTheNameOfTheAuthor() throws IOException {
        githubUser = null;

        run("add", PAGES_TITLE);

        String written = Files.readString(record(PAGES));
        assertTrue(written.contains("| Created | " + TODAY + " |"), written);
    }

    @Test
    void listReadsTheDayOfARecordWrittenBeforeFromItsRowDate() throws IOException {
        Files.createDirectories(record(""));
        Files.writeString(
                record("adr003-an-older-one.md"),
                "# ADR003: An older one\n\n| | |\n|---|---|\n| Status | Decided |\n"
                        + "| Date | 2026-12-01 |\n");

        run("list");

        assertEquals("003\tDecided\t2026-12-01\tAn older one\n", printed());
    }

    @Test
    void decideAddsItsLineToTheChangelogUnderTheHeaderWithTheLabel() throws IOException {
        run("add", HAT_TITLE);

        run("decide");

        assertEquals(
                "## Changelog\n\n- " + TODAY + ", @archie: decided\n\n" + LABEL + "\n\n",
                changelog(HAT));
        String written = Files.readString(record(HAT));
        assertTrue(written.indexOf("| Approved by |") < written.indexOf("## Changelog"), written);
    }

    @Test
    void anApprovalOfARecordThatIsDecidedAddsItsOwnLineAfterTheFirst() throws IOException {
        run("add", HAT_TITLE);
        run(List.of(GRETA), "decide", "1");

        run(List.of(GRETA, DIGBY), "decide", "1");

        assertEquals(
                "## Changelog\n\n- %1$s, %2$s: decided\n- %1$s, %3$s: decided\n\n%4$s\n\n"
                        .formatted(TODAY, GRETA, DIGBY, LABEL),
                changelog(HAT));
    }

    @Test
    void updateSendsADecidedRecordBackToReviewAndSaysSinceWhichCommit() throws IOException {
        run("add", HAT_TITLE);
        run(List.of(GRETA), "decide");
        gitHoldsTheDecisionOf(HAT);
        out.reset();

        run("update", "1");

        assertEquals(record(HAT) + "\n", printed());
        assertEquals("In review, Pending", stamp(HAT));
        String written = Files.readString(record(HAT));
        assertTrue(written.contains("| Updated | " + TODAY + ", @archie |"), written);
        assertEquals(
                "## Changelog\n\n- %1$s, %2$s: decided\n- %1$s, @archie: updated since %3$s. archie adr diff %3$s -- 1\n\n%4$s\n\n"
                        .formatted(TODAY, GRETA, DECISION, LABEL),
                changelog(HAT));
    }

    @Test
    void updateTakesTheWordsOfTheAuthorAsTheSummary() throws IOException {
        run("add", HAT_TITLE);
        run("decide");
        gitHoldsTheDecisionOf(HAT);

        run("update", "1", "four", "stages,", "where", "it", "passed", "three.");

        assertTrue(
                changelog(HAT)
                        .contains(
                                ": updated since %1$s, four stages, where it passed three. archie adr diff %1$s -- 1\n"
                                        .formatted(DECISION)),
                changelog(HAT));
    }

    @Test
    void updateWithAiSummaryAsksClaudeWithThePromptOfTheRecordsAndTheDiff() throws IOException {
        Files.writeString(
                folder.resolve(SETTINGS), SETTINGS_OF_THE_RECORDS + "brief:\n  enabled: true\n");
        run("add", HAT_TITLE);
        run("decide");
        gitHoldsTheDecisionOf(HAT);
        List<String> asked = List.of("claude", "-p", "--append-system-prompt", Adr.seed(), DIFF);
        answers.put(String.join(" ", asked), "\na release candidate passes four stages.\n");

        run(new Adr.Asked(List.of("update", "1"), -1, List.of(), true));

        assertTrue(ran.contains(asked), ran.toString());
        assertTrue(
                changelog(HAT)
                        .contains(
                                ": updated since %1$s, a release candidate passes four stages. archie adr diff %1$s -- 1\n"
                                        .formatted(DECISION)),
                changelog(HAT));
    }

    @Test
    void aSummaryOfClaudeNeedsTheBriefsOn() {
        run("add", HAT_TITLE);
        run("decide");
        gitHoldsTheDecisionOf(HAT);

        Refused refused =
                assertThrows(
                        Refused.class,
                        () -> run(new Adr.Asked(List.of("update", "1"), -1, List.of(), true)));

        assertTrue(refused.getMessage().startsWith("brief is off"), refused.getMessage());
    }

    @Test
    void aSummaryIsTheWordsOfTheAuthorOrTheOneOfClaudeAndBothAreRefusedWithTheUsage() {
        run("add", HAT_TITLE);

        Refused refused =
                assertThrows(
                        Refused.class,
                        () ->
                                run(
                                        new Adr.Asked(
                                                List.of("update", "1", "four", "stages"),
                                                -1,
                                                List.of(),
                                                true)));

        assertTrue(
                refused.getMessage().contains("update <number> [<summary>... | --ai-summary]"),
                refused.getMessage());
    }

    @Test
    void updateOfARecordThatIsNotDecidedYetWritesTheRowUpdatedAndAsksGitNothing()
            throws IOException {
        run("add", HAT_TITLE);

        run("update", "1");

        assertEquals("Draft, Pending", stamp(HAT));
        String written = Files.readString(record(HAT));
        assertTrue(written.contains("| Updated | " + TODAY + ", @archie |"), written);
        assertEquals("", changelog(HAT));
        assertEquals(List.of(), ran);
    }

    @Test
    void updateOfARecordThatIsAsItWasDecidedIsRefused() throws IOException {
        run("add", HAT_TITLE);
        run("decide");
        gitHoldsTheDecisionOf(HAT);
        answers.put("git diff " + DECISION + " -- " + path(HAT), "");

        Refused refused = assertThrows(Refused.class, () -> run("update", "1"));

        assertEquals(
                "Record 1 is as it was decided at "
                        + DECISION
                        + ", every comma in place. Change its file, then call me: archie adr"
                        + " update 1",
                refused.getMessage());
        assertEquals("Decided, @archie", stamp(HAT));
    }

    @Test
    void diffPrintsWhatGitSaysOfARecordAgainstItsLastDecision() {
        run("add", HAT_TITLE);
        gitHoldsTheDecisionOf(HAT);
        out.reset();

        run("diff", "1");

        assertEquals(DIFF, printed());
    }

    @Test
    void diffTakesItsCommitsBeforeTheDashesAsGitDoes() {
        run("add", HAT_TITLE);
        answers.put("git diff aaa1111 bbb2222 -- " + path(HAT), "between the two\n");
        out.reset();

        run(new Adr.Asked(List.of("diff", "aaa1111", "bbb2222", "1"), 3, List.of(), false));

        assertEquals("between the two\n", printed());
    }

    @Test
    void diffWithoutANumberTakesEveryRecordThatHasADecision() {
        run("add", HAT_TITLE);
        run("add", BEARD_TITLE);
        gitHoldsTheDecisionOf(HAT);
        answers.put("git log --format=%h -S| Status | Decided | -- " + path(BEARD), "");
        out.reset();

        run("diff");

        assertEquals(DIFF, printed());
    }

    @Test
    void diffOfARecordGitHoldsNoDecisionOfIsRefusedByItsNumber() {
        run("add", HAT_TITLE);
        answers.put("git log --format=%h -S| Status | Decided | -- " + path(HAT), "");

        Refused refused = assertThrows(Refused.class, () -> run("diff", "1"));

        assertEquals(
                "git holds no commit in which the record 1 says Decided", refused.getMessage());
    }

    @Test
    void addAlwaysAppendsTheNumberAfterTheLast() throws IOException {
        Files.createDirectories(record(""));
        Files.writeString(record("adr003-the-third.md"), "# ADR003: The third\n");
        Files.writeString(record("adr012-an-older-one.md"), "# ADR012: An older one\n");

        run("add", HAT_TITLE);

        assertTrue(Files.isRegularFile(record(HAT.replace("001", "013"))), printed());
    }

    @Test
    void addWritesFromTheTemplateOfTheFolderWhenInitPutOneThere() throws IOException {
        Files.createDirectories(record(""));
        Files.writeString(record(Adr.TEMPLATE), "# <number> <title>, <date>\n");

        run("add", "Short");

        assertEquals("# 001 Short, " + TODAY + "\n", Files.readString(record("adr001-short.md")));
    }

    @Test
    void theTemplateTheSettingsNameWinsAndOneThatIsNoFileIsRefused() throws IOException {
        Files.writeString(
                folder.resolve(SETTINGS), SETTINGS_OF_THE_RECORDS + "  template: mine.md\n");

        Refused refused = assertThrows(Refused.class, () -> run("add", "Short"));
        assertTrue(
                refused.getMessage().startsWith(SETTINGS + ": adr.template: "),
                refused.getMessage());

        Files.writeString(folder.resolve("mine.md"), "mine <number>\n");
        run("add", "Short");
        assertEquals("mine 001\n", Files.readString(record("adr001-short.md")));
    }

    @Test
    void withoutSettingsTheRecordsAreInDocsAdr() throws IOException {
        Files.delete(folder.resolve(SETTINGS));

        run("add", HAT_TITLE);

        assertTrue(Files.isRegularFile(folder.resolve("docs/adr").resolve(HAT)), printed());
    }

    private void theSettingsNameTwoSets() throws IOException {
        Files.writeString(folder.resolve(SETTINGS), SETTINGS_OF_TWO_SETS);
    }

    /// Runs the words on the set of that name, as `--records <name>` asks.
    private void runOn(String records, String... words) {
        run(new Adr.Asked(List.of(words), -1, List.of(GRETA), false, records, List.of()));
    }

    private Path ofTheGuild(String name) {
        return folder.resolve(RECORDS_OF_THE_GUILD).resolve(name);
    }

    @Test
    void aCommandWithoutRecordsWorksOnTheFirstFolderTheSettingsName() throws IOException {
        theSettingsNameTwoSets();

        run("add", HAT_TITLE);

        assertEquals(record(HAT) + "\n", printed());
    }

    @Test
    void addWithRecordsWritesIntoThatFolderWithANumberOfItsOwn() throws IOException {
        theSettingsNameTwoSets();
        run("add", HAT_TITLE);
        run("add", BEARD_TITLE);
        out.reset();

        runOn(GUILD, "add", PAGES_TITLE);

        assertEquals(ofTheGuild(PAGES) + "\n", printed());
    }

    @Test
    void listPrintsTheRecordsOfTheFirstFolderAndWithRecordsTheOnesOfThatFolder()
            throws IOException {
        theSettingsNameTwoSets();
        run("add", HAT_TITLE);
        runOn(GUILD, "add", PAGES_TITLE);
        out.reset();

        run("list");
        assertEquals("001\tDraft\t%s\t%s\n".formatted(TODAY, HAT_TITLE), printed());
        out.reset();

        runOn(GUILD, "list");
        assertEquals("001\tDraft\t%s\t%s\n".formatted(TODAY, PAGES_TITLE), printed());
    }

    @ParameterizedTest
    @ValueSource(strings = {"review", "decide", "update"})
    void aSubcommandWithRecordsTakesTheRecordOfThatNumberInThatFolder(String subcommand)
            throws IOException {
        theSettingsNameTwoSets();
        run("add", HAT_TITLE);
        runOn(GUILD, "add", PAGES_TITLE);
        out.reset();

        runOn(GUILD, subcommand, "1");

        assertEquals(ofTheGuild(PAGES) + "\n", printed());
        assertEquals("Draft, Pending", stamp(HAT));
    }

    @Test
    void diffWithRecordsAsksGitForTheRecordOfThatFolder() throws IOException {
        theSettingsNameTwoSets();
        runOn(GUILD, "add", PAGES_TITLE);
        answers.put("git diff aaa1111 -- " + RECORDS_OF_THE_GUILD + "/" + PAGES, "of the guild\n");
        out.reset();

        run(new Adr.Asked(List.of("diff", "aaa1111", "1"), 2, List.of(), false, GUILD, List.of()));

        assertEquals("of the guild\n", printed());
    }

    @Test
    void recordsWithANameTheSettingsDoNotHoldIsRefusedWithTheNamesTheyHold() throws IOException {
        theSettingsNameTwoSets();

        Refused refused = assertThrows(Refused.class, () -> runOn("gnomes", "list"));

        assertEquals(
                "I looked on every shelf and found no records named gnomes. The ones I keep:"
                        + " burrow, guild",
                refused.getMessage());
    }

    @Test
    void anEntryOfTheRecordsWithoutAFolderIsRefusedByItsName() throws IOException {
        Files.writeString(folder.resolve(SETTINGS), "adr:\n  records:\n    burrow:\n");

        Refused refused = assertThrows(Refused.class, () -> run("list"));

        assertEquals(SETTINGS + ": adr.records.burrow has no value", refused.getMessage());
    }

    /// The guild says its status in words of its own; the burrow, the first, in the repository's.
    private void theGuildHasWordsOfItsOwn() throws IOException {
        Files.writeString(
                folder.resolve(SETTINGS),
                ("adr:\n  records:\n    burrow: %s\n    %s:\n      folder: %s\n"
                                + "      in-review: PROPOSED\n      decided: ACCEPTED\n")
                        .formatted(RECORDS, GUILD, RECORDS_OF_THE_GUILD));
    }

    private String statusOfTheGuilds(String name) throws IOException {
        return Files.readAllLines(ofTheGuild(name)).stream()
                .map(STAMP::matcher)
                .filter(Matcher::matches)
                .map(row -> row.group(1))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void aSetWithWordsOfItsOwnIsMovedInThoseWords() throws IOException {
        theGuildHasWordsOfItsOwn();
        runOn(GUILD, "add", PAGES_TITLE);

        runOn(GUILD, "review", "1");
        assertEquals("PROPOSED", statusOfTheGuilds(PAGES));

        runOn(GUILD, "decide", "1");
        assertEquals("ACCEPTED", statusOfTheGuilds(PAGES));
    }

    @Test
    void theFirstSetKeepsTheWordsOfTheRepositoryBesideASetWithItsOwn() throws IOException {
        theGuildHasWordsOfItsOwn();
        run("add", HAT_TITLE);

        run("review", "1");

        assertEquals("In review, Pending", stamp(HAT));
    }

    @Test
    void updateReadsTheDecisionOfASetInTheWordOfThatSet() throws IOException {
        theGuildHasWordsOfItsOwn();
        runOn(GUILD, "add", PAGES_TITLE);
        runOn(GUILD, "decide", "1");
        // git is asked for the word of the set, and holds no commit with it
        answers.put(
                "git log --format=%h -S| Status | ACCEPTED | -- "
                        + RECORDS_OF_THE_GUILD
                        + "/"
                        + PAGES,
                "");

        Refused refused = assertThrows(Refused.class, () -> runOn(GUILD, "update", "1"));

        assertEquals(
                "git holds no commit in which the record 1 says ACCEPTED", refused.getMessage());
    }

    @Test
    void anEntryOfTheRecordsWithWordsAndNoFolderIsRefusedByItsFolder() throws IOException {
        Files.writeString(
                folder.resolve(SETTINGS),
                "adr:\n  records:\n    guild:\n      decided: ACCEPTED\n");

        Refused refused = assertThrows(Refused.class, () -> run("list"));

        assertEquals(SETTINGS + ": adr.records.guild.folder has no value", refused.getMessage());
    }

    @Test
    void recordsWhereTheSettingsNameOneFolderIsRefusedSinceTheFolderHasNoName() {
        Refused refused = assertThrows(Refused.class, () -> runOn(GUILD, "list"));

        assertEquals(
                "My records stand on one shelf, "
                        + RECORDS
                        + ", and it has no name. Name the folders under adr.records in"
                        + " archie.yaml, or leave --records out",
                refused.getMessage());
    }

    @Test
    void listPrintsALinePerRecordByNumberWithStatusDateAndTitle() {
        run("add", PAGES_TITLE);
        run("add", HAT_TITLE);
        out.reset();

        run("list");

        assertEquals(
                "001\tDraft\t%1$s\t%2$s\n002\tDraft\t%1$s\t%3$s\n"
                        .formatted(TODAY, PAGES_TITLE, HAT_TITLE),
                printed());
    }

    @Test
    void anApprovalOfANumberNoRecordHasIsRefused() {
        run("add", PAGES_TITLE);

        Refused refused = assertThrows(Refused.class, () -> fix(List.of(ARCHIE), "decide", "7"));

        assertEquals(
                "I looked under every hat and found no record 7. The ones I keep: archie adr list",
                refused.getMessage());
    }

    @Test
    void theUsageOfTheHelpSaysWhatEachFormDoesInOneColumn() {
        String usage = Adr.HELP.substring(Adr.HELP.indexOf("USAGE"), Adr.HELP.indexOf("COMMANDS"));
        Pattern said = Pattern.compile("(?<= {3})\\S");

        List<Integer> columns =
                usage.lines()
                        .map(said::matcher)
                        .filter(Matcher::find)
                        .map(Matcher::start)
                        .distinct()
                        .toList();

        assertEquals(1, columns.size(), usage);
    }
}
