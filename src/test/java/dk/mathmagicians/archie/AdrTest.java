package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.AdrFixtures.ACCEPTED;
import static dk.mathmagicians.archie.AdrFixtures.ANOTHER_COMMIT;
import static dk.mathmagicians.archie.AdrFixtures.A_COMMIT;
import static dk.mathmagicians.archie.AdrFixtures.BEARD;
import static dk.mathmagicians.archie.AdrFixtures.BEARD_TITLE;
import static dk.mathmagicians.archie.AdrFixtures.DECIDED;
import static dk.mathmagicians.archie.AdrFixtures.DECISION;
import static dk.mathmagicians.archie.AdrFixtures.DRAFT;
import static dk.mathmagicians.archie.AdrFixtures.FIRST;
import static dk.mathmagicians.archie.AdrFixtures.FOLDER;
import static dk.mathmagicians.archie.AdrFixtures.GITHUB_USER;
import static dk.mathmagicians.archie.AdrFixtures.HAT;
import static dk.mathmagicians.archie.AdrFixtures.HAT_NAME;
import static dk.mathmagicians.archie.AdrFixtures.HAT_TITLE;
import static dk.mathmagicians.archie.AdrFixtures.IMPACT;
import static dk.mathmagicians.archie.AdrFixtures.IN_REVIEW;
import static dk.mathmagicians.archie.AdrFixtures.NEWER;
import static dk.mathmagicians.archie.AdrFixtures.OLDER_NAME;
import static dk.mathmagicians.archie.AdrFixtures.OLDER_TITLE;
import static dk.mathmagicians.archie.AdrFixtures.PAGES;
import static dk.mathmagicians.archie.AdrFixtures.PAGES_TITLE;
import static dk.mathmagicians.archie.AdrFixtures.PROPOSED;
import static dk.mathmagicians.archie.AdrFixtures.RECORDS;
import static dk.mathmagicians.archie.AdrFixtures.RECORDS_OF_THE_GUILD;
import static dk.mathmagicians.archie.AdrFixtures.RED;
import static dk.mathmagicians.archie.AdrFixtures.SECOND;
import static dk.mathmagicians.archie.AdrFixtures.SHORT;
import static dk.mathmagicians.archie.AdrFixtures.SHORT_TITLE;
import static dk.mathmagicians.archie.AdrFixtures.SUMMARY;
import static dk.mathmagicians.archie.AdrFixtures.SUMMARY_OF_CLAUDE;
import static dk.mathmagicians.archie.AdrFixtures.THE_USER;
import static dk.mathmagicians.archie.AdrFixtures.TODAY;
import static dk.mathmagicians.archie.AdrFixtures.WHAT_CHANGED;
import static dk.mathmagicians.archie.AdrFixtures.aRecord;
import static dk.mathmagicians.archie.AdrFixtures.asking;
import static dk.mathmagicians.archie.AdrFixtures.decided;
import static dk.mathmagicians.archie.AdrFixtures.difference;
import static dk.mathmagicians.archie.AdrFixtures.entries;
import static dk.mathmagicians.archie.AdrFixtures.fixed;
import static dk.mathmagicians.archie.AdrFixtures.git;
import static dk.mathmagicians.archie.AdrFixtures.headed;
import static dk.mathmagicians.archie.AdrFixtures.heading;
import static dk.mathmagicians.archie.AdrFixtures.held;
import static dk.mathmagicians.archie.AdrFixtures.history;
import static dk.mathmagicians.archie.AdrFixtures.key;
import static dk.mathmagicians.archie.AdrFixtures.line;
import static dk.mathmagicians.archie.AdrFixtures.lines;
import static dk.mathmagicians.archie.AdrFixtures.listed;
import static dk.mathmagicians.archie.AdrFixtures.logged;
import static dk.mathmagicians.archie.AdrFixtures.named;
import static dk.mathmagicians.archie.AdrFixtures.noValue;
import static dk.mathmagicians.archie.AdrFixtures.ofTheTool;
import static dk.mathmagicians.archie.AdrFixtures.oneFolder;
import static dk.mathmagicians.archie.AdrFixtures.path;
import static dk.mathmagicians.archie.AdrFixtures.row;
import static dk.mathmagicians.archie.AdrFixtures.said;
import static dk.mathmagicians.archie.AdrFixtures.sentence;
import static dk.mathmagicians.archie.AdrFixtures.sets;
import static dk.mathmagicians.archie.AdrFixtures.signed;
import static dk.mathmagicians.archie.AdrFixtures.stamped;
import static dk.mathmagicians.archie.AdrFixtures.titleOfTheTemplate;
import static dk.mathmagicians.archie.AdrFixtures.titled;
import static dk.mathmagicians.archie.AdrFixtures.twoSets;
import static dk.mathmagicians.archie.AdrFixtures.typed;
import static dk.mathmagicians.archie.AdrFixtures.updated;
import static dk.mathmagicians.archie.AdrFixtures.usage;
import static dk.mathmagicians.archie.AdrFixtures.words;
import static dk.mathmagicians.archie.Gnomes.ARCHIE;
import static dk.mathmagicians.archie.Gnomes.BURROW;
import static dk.mathmagicians.archie.Gnomes.DIGBY;
import static dk.mathmagicians.archie.Gnomes.GRETA;
import static dk.mathmagicians.archie.Gnomes.GUILD;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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

    @TempDir Path folder;

    private final Printed out = new Printed();
    private final Printed err = new Printed();
    private String githubUser = GITHUB_USER;

    @BeforeEach
    void theSettingsNameTheFolderOfTheRecords() throws IOException {
        theSettingsSay(oneFolder().text());
    }

    private void theSettingsSay(String yaml) throws IOException {
        Files.writeString(folder.resolve(Init.SETTINGS), yaml);
    }

    private void run(String... words) {
        run(asking(words));
    }

    private void run(List<String> approvers, String... words) {
        run(asking(words).approvedBy(approvers.toArray(String[]::new)));
    }

    private void run(AdrFixtures.Asking asking) {
        Adr.run(
                folder,
                out.stream(),
                err.stream(),
                TODAY,
                AccountTest.of(folder),
                () -> githubUser,
                this::machine,
                asking.asked());
    }

    /// The git and the claude of the test: what a command prints, by the command as it is typed. A
    /// command no test named ends red.
    private final Map<String, String> answers = new LinkedHashMap<>();

    private final List<List<String>> ran = new ArrayList<>();

    private Slidev.Docker.Answer machine(List<String> command) {
        ran.add(command);
        String printed = answers.get(typed(command));
        return new Slidev.Docker.Answer(printed == null ? RED : 0, printed == null ? "" : printed);
    }

    @Test
    void checkSaysTheRecordsAreOnWithTheVersionGitSays() {
        String version = AdrFixtures.A_VERSION_OF_GIT;
        answers.put(git(Archie.VERSION), lines(version));

        Adr.check(this::machine, out.stream());

        assertEquals(lines(Adr.ON.formatted(version)), out.portable());
    }

    @Test
    void checkIsRefusedWhereGitDoesNotAnswer() {
        Refused refused = assertThrows(Refused.class, () -> Adr.check(this::machine, out.stream()));

        String ended = Refused.endedWith(git(Archie.VERSION), RED).getMessage();
        assertEquals(ended, refused.getMessage());
    }

    /// The history git has of a record: the commit of its decision, in which it says Decided, under
    /// a newer one in which it says In review, and the diff of the file against the first.
    private void gitHoldsTheDecisionOf(String name) {
        String file = path(RECORDS, name);
        answers.put(history(DECIDED, file), String.join("\n", NEWER, DECISION));
        answers.put(held(NEWER, file), lines(row(Adr.STATUS, IN_REVIEW)));
        answers.put(held(DECISION, file), lines(row(Adr.STATUS, DECIDED)));
        answers.put(difference(file, DECISION), WHAT_CHANGED);
    }

    private String changelog(String name) throws IOException {
        String written = Files.readString(record(name));
        int from = written.indexOf(Adr.CHANGELOG);
        return from < 0 ? "" : written.substring(from, written.indexOf(IMPACT));
    }

    private String printed() {
        return out.text();
    }

    private Path records() {
        return folder.resolve(RECORDS);
    }

    private Path record(String name) {
        return records().resolve(name);
    }

    /// The status of a record and who approved it, as its two rows say.
    private List<String> stamp(String name) throws IOException {
        return said(Files.readAllLines(record(name)), Adr.STATUS, Adr.APPROVED_BY);
    }

    @Test
    void reviewMovesADraftToInReviewAndPrintsItsFile() throws IOException {
        run(Adr.ADD, HAT_TITLE);
        out.reset();

        run(Adr.REVIEW);

        assertEquals(lines(record(HAT)), printed());
        assertEquals(stamped(IN_REVIEW, Adr.PENDING), stamp(HAT));
    }

    @Test
    void reviewLeavesARecordThatIsDecidedAndPrintsNothing() throws IOException {
        run(Adr.ADD, HAT_TITLE);
        run(Adr.DECIDE);
        out.reset();

        run(Adr.REVIEW);

        assertEquals("", printed());
        assertEquals(stamped(DECIDED, THE_USER), stamp(HAT));
    }

    @Test
    void reviewOfARecordThatIsNamedAndInReviewLeavesItAndSaysSo() throws IOException {
        run(Adr.ADD, HAT_TITLE);
        run(Adr.REVIEW);
        out.reset();

        run(Adr.REVIEW, FIRST);

        assertEquals("", printed());
        assertEquals(lines(Archie.said(Adr.IN_REVIEW_ALREADY.formatted(FIRST))), err.portable());
        assertEquals(stamped(IN_REVIEW, Adr.PENDING), stamp(HAT));
    }

    @Test
    void reviewWithANumberMovesThatRecordOnly() throws IOException {
        run(Adr.ADD, HAT_TITLE);
        run(Adr.ADD, BEARD_TITLE);

        run(Adr.REVIEW, SECOND);

        assertEquals(stamped(DRAFT, Adr.PENDING), stamp(HAT));
        assertEquals(stamped(IN_REVIEW, Adr.PENDING), stamp(BEARD));
    }

    static Stream<Arguments> whoApproves() {
        return Stream.of(
                Arguments.of("the user of GitHub, where nothing else names one", "", "", THE_USER),
                Arguments.of("the setting, before the user of GitHub", "", ARCHIE, ARCHIE),
                Arguments.of("the flag, before the setting", GRETA, ARCHIE, GRETA));
    }

    @ParameterizedTest(name = Cases.BY_ITS_RULE)
    @MethodSource("whoApproves")
    void decideMovesARecordInReviewToDecidedApprovedBy(
            String rule, String flag, String setting, String approver) throws IOException {
        if (!setting.isEmpty()) {
            AccountTest.own(folder, lines(line(Adr.APPROVER, setting)));
        }
        run(Adr.ADD, HAT_TITLE);
        run(Adr.REVIEW);

        run(flag.isEmpty() ? List.of() : List.of(flag), Adr.DECIDE);

        assertEquals(stamped(DECIDED, approver), stamp(HAT));
    }

    @Test
    void aSecondApproverOfADecidedRecordThatIsNamedIsStampedBesideTheFirst() throws IOException {
        run(Adr.ADD, HAT_TITLE);
        run(List.of(GRETA), Adr.DECIDE, FIRST);
        out.reset();

        run(List.of(DIGBY), Adr.DECIDE, FIRST);
        run(List.of(GRETA), Adr.DECIDE, FIRST);

        assertEquals(stamped(DECIDED, GRETA, DIGBY), stamp(HAT));
        assertEquals(lines(record(HAT)), printed());
    }

    @Test
    void decideOfARecordThatIsNamedAndDecidedByThatApproverLeavesItAndSaysSo() throws IOException {
        run(Adr.ADD, HAT_TITLE);
        run(List.of(GRETA), Adr.DECIDE, FIRST);
        out.reset();

        run(List.of(GRETA), Adr.DECIDE, FIRST);

        assertEquals("", printed());
        assertEquals(
                lines(Archie.said(Adr.DECIDED_ALREADY.formatted(FIRST, GRETA))), err.portable());
        assertEquals(stamped(DECIDED, GRETA), stamp(HAT));
    }

    @Test
    void decideWithoutANumberStampsNoRecordThatIsDecidedAlreadyAndSaysNoLine() throws IOException {
        run(Adr.ADD, HAT_TITLE);
        run(List.of(GRETA), Adr.DECIDE);

        run(List.of(DIGBY), Adr.DECIDE);

        assertEquals(stamped(DECIDED, GRETA), stamp(HAT));
        assertEquals("", err.text());
    }

    @Test
    void decideWithNoApproverToNameIsRefusedAndMovesNothing() throws IOException {
        githubUser = null;
        run(Adr.ADD, HAT_TITLE);

        Refused refused = assertThrows(Refused.class, () -> run(Adr.DECIDE));

        assertEquals(Adr.NO_APPROVER.formatted(Adr.APPROVER, Account.FILE), refused.getMessage());
        assertEquals(stamped(DRAFT, Adr.PENDING), stamp(HAT));
    }

    @Test
    void aStatusTheSettingsNameWinsOverTheOneOfTheTool() throws IOException {
        String underReview = AdrFixtures.UNDER_REVIEW;
        theSettingsSay(oneFolder(key(Adr.IN_REVIEW), underReview).text());
        run(Adr.ADD, HAT_TITLE);

        run(Adr.REVIEW);

        assertEquals(stamped(underReview, Adr.PENDING), stamp(HAT));
    }

    @Test
    void aNewRecordSaysTheWordTheSettingsHaveForADraftAndReviewMovesIt() throws IOException {
        String proposed = AdrFixtures.NOT_YET_ASKED;
        theSettingsSay(oneFolder(key(Adr.DRAFT), proposed).text());

        run(Adr.ADD, HAT_TITLE);
        assertEquals(stamped(proposed, Adr.PENDING), stamp(HAT));

        run(Adr.REVIEW);
        assertEquals(stamped(IN_REVIEW, Adr.PENDING), stamp(HAT));
    }

    /// Runs the words with the names of `--fix-approver`.
    private void fix(List<String> names, String... words) {
        run(asking(words).fixedTo(names.toArray(String[]::new)));
    }

    @Test
    void decideWithFixApproverWritesTheNamesInPlaceOfTheOnesOfADecidedRecord() throws IOException {
        run(Adr.ADD, PAGES_TITLE);
        run(List.of(DIGBY), Adr.DECIDE, FIRST);
        out.reset();

        fix(List.of(ARCHIE, GRETA), Adr.DECIDE, FIRST);

        assertEquals(lines(record(PAGES)), printed());
        assertEquals(stamped(DECIDED, ARCHIE, GRETA), stamp(PAGES));
    }

    @Test
    void aFixedApproverGetsALineInTheChangelogThatSaysWhoStoodThere() throws IOException {
        run(Adr.ADD, PAGES_TITLE);
        run(List.of(DIGBY), Adr.DECIDE, FIRST);

        fix(List.of(GRETA), Adr.DECIDE, FIRST);

        assertEquals(logged(decided(DIGBY), fixed(THE_USER, GRETA, DIGBY)), changelog(PAGES));
    }

    @Test
    void fixApproverWithTheNamesTheRecordHasLeavesItAndSaysSo() throws IOException {
        run(Adr.ADD, PAGES_TITLE);
        run(List.of(GRETA), Adr.DECIDE, FIRST);
        String decided = Files.readString(record(PAGES));
        out.reset();

        fix(List.of(GRETA), Adr.DECIDE, FIRST);

        assertEquals("", printed());
        assertEquals(
                lines(Archie.said(Adr.DECIDED_ALREADY.formatted(FIRST, GRETA))), err.portable());
        assertEquals(decided, Files.readString(record(PAGES)));
    }

    @Test
    void fixApproverOfARecordThatIsNotDecidedIsRefusedAndTheRecordStays() throws IOException {
        run(Adr.ADD, PAGES_TITLE);

        Refused refused = assertThrows(Refused.class, () -> fix(List.of(GRETA), Adr.DECIDE, FIRST));

        assertEquals(Adr.NOT_DECIDED_YET.formatted(FIRST, DRAFT), refused.getMessage());
        assertEquals(stamped(DRAFT, Adr.PENDING), stamp(PAGES));
    }

    static Stream<Arguments> aFixThatIsNoForm() {
        return Stream.of(
                Arguments.of("without a number", asking(Adr.DECIDE).fixedTo(GRETA)),
                Arguments.of(
                        "with an approver to add beside it",
                        asking(Adr.DECIDE, FIRST).approvedBy(DIGBY).fixedTo(GRETA)));
    }

    @ParameterizedTest(name = Cases.BY_ITS_RULE)
    @MethodSource("aFixThatIsNoForm")
    void fixApproverIsRefusedWithTheUsage(String rule, AdrFixtures.Asking asking) {
        run(Adr.ADD, PAGES_TITLE);

        Refused refused = assertThrows(Refused.class, () -> run(asking));

        assertEquals(usage(), refused.getMessage());
    }

    @Test
    void fixApproverWithRecordsTakesTheRecordOfThatFolder() throws IOException {
        theSettingsNameTwoSets();
        runOn(GUILD, Adr.ADD, PAGES_TITLE);
        runOn(GUILD, Adr.DECIDE, FIRST);
        out.reset();

        run(asking(Adr.DECIDE, FIRST).on(GUILD).fixedTo(DIGBY));

        assertEquals(lines(ofTheGuild(PAGES)), printed());
        String written = Files.readString(ofTheGuild(PAGES));
        assertTrue(written.contains(row(Adr.APPROVED_BY, DIGBY)), written);
    }

    @Test
    void editIsNoSubcommandAndIsRefusedWithTheUsage() {
        String edit = AdrFixtures.NO_SUBCOMMAND;
        run(Adr.ADD, PAGES_TITLE);

        Refused refused = assertThrows(Refused.class, () -> run(List.of(ARCHIE), edit, FIRST));

        assertEquals(usage(), refused.getMessage());
    }

    @Test
    void theTemplateOfTheFolderIsWrittenByInitAndAdrRefusesItWithItsUsage() {
        Refused refused = assertThrows(Refused.class, () -> run(Init.COMMAND));

        assertEquals(usage(), refused.getMessage());
    }

    static Stream<String> whatTheTemplateOfTheToolHolds() {
        return Stream.of(
                lines(titleOfTheTemplate()),
                headed(
                        "Usability",
                        "Simplicity",
                        "Reliability",
                        "Security",
                        "Evolvability",
                        "In total"),
                row("Before", "<2>"),
                row("After", "<4>"),
                row("**Score**", "**<+2>**"),
                heading("Context"),
                heading("Decision"),
                heading("Consequences"));
    }

    @ParameterizedTest
    @MethodSource("whatTheTemplateOfTheToolHolds")
    void theTemplateOfTheToolHasTheQualitiesAtAGlance(String part) {
        assertTrue(Adr.template().contains(part), Adr.template());
    }

    @Test
    void addWritesTheTemplateWithItsNumberItsTitleAndTheDay() throws IOException {
        run(words(Adr.ADD, PAGES_TITLE));

        Path added = record(PAGES);
        assertEquals(lines(added), printed());
        String written = Files.readString(added);
        assertTrue(written.startsWith(lines(titled(1, PAGES_TITLE))), written);
        assertTrue(written.contains(signed(Adr.CREATED, THE_USER)), written);
        assertEquals(stamped(DRAFT, Adr.PENDING), stamp(PAGES));
    }

    @Test
    void addWritesTheDayAloneWhereNoPlaceGivesTheNameOfTheAuthor() throws IOException {
        githubUser = null;

        run(Adr.ADD, PAGES_TITLE);

        String written = Files.readString(record(PAGES));
        assertTrue(written.contains(row(Adr.CREATED, TODAY.toString())), written);
    }

    @Test
    void listReadsTheDayOfARecordWrittenBeforeFromItsRowDate() throws IOException {
        String day = AdrFixtures.A_DAY;
        Files.createDirectories(records());
        Files.writeString(
                record(named(3, OLDER_NAME)),
                aRecord(titled(3, OLDER_TITLE), row(Adr.STATUS, DECIDED), row(Adr.DATE, day)));

        run(Adr.LIST);

        assertEquals(lines(listed(3, DECIDED, day, OLDER_TITLE)), printed());
    }

    @Test
    void decideAddsItsLineToTheChangelogUnderTheHeaderWithTheLabel() throws IOException {
        run(Adr.ADD, HAT_TITLE);

        run(Adr.DECIDE);

        assertEquals(logged(decided(THE_USER)), changelog(HAT));
        String written = Files.readString(record(HAT));
        assertTrue(
                written.indexOf(row(Adr.APPROVED_BY, THE_USER)) < written.indexOf(Adr.CHANGELOG),
                written);
    }

    @Test
    void anApprovalOfARecordThatIsDecidedAddsItsOwnLineAfterTheFirst() throws IOException {
        run(Adr.ADD, HAT_TITLE);
        run(List.of(GRETA), Adr.DECIDE, FIRST);

        run(List.of(GRETA, DIGBY), Adr.DECIDE, FIRST);

        assertEquals(logged(decided(GRETA), decided(DIGBY)), changelog(HAT));
    }

    @Test
    void updateSendsADecidedRecordBackToReviewAndSaysSinceWhichCommit() throws IOException {
        run(Adr.ADD, HAT_TITLE);
        run(List.of(GRETA), Adr.DECIDE);
        gitHoldsTheDecisionOf(HAT);
        out.reset();

        run(Adr.UPDATE, FIRST);

        assertEquals(lines(record(HAT)), printed());
        assertEquals(stamped(IN_REVIEW, Adr.PENDING), stamp(HAT));
        String written = Files.readString(record(HAT));
        assertTrue(written.contains(signed(Adr.UPDATED, THE_USER)), written);
        assertEquals(logged(decided(GRETA), updated(THE_USER, DECISION, 1)), changelog(HAT));
    }

    @Test
    void updateTakesTheWordsOfTheAuthorAsTheSummary() throws IOException {
        run(Adr.ADD, HAT_TITLE);
        run(Adr.DECIDE);
        gitHoldsTheDecisionOf(HAT);

        run(words(Adr.UPDATE, FIRST, sentence(SUMMARY)));

        assertTrue(
                changelog(HAT).contains(lines(updated(THE_USER, DECISION, SUMMARY, 1))),
                changelog(HAT));
    }

    @Test
    void updateWithAiSummaryAsksClaudeWithThePromptOfTheRecordsAndTheDiff() throws IOException {
        theSettingsSay(oneFolder().on(Brief.SECTION).text());
        run(Adr.ADD, HAT_TITLE);
        run(Adr.DECIDE);
        gitHoldsTheDecisionOf(HAT);
        List<String> asked =
                List.of(
                        ofTheTool(Brief.PROGRAM),
                        Brief.PRINT,
                        Brief.PROMPT,
                        Adr.seed(),
                        WHAT_CHANGED);
        answers.put(typed(asked), "\n" + lines(sentence(SUMMARY_OF_CLAUDE)));

        run(asking(Adr.UPDATE, FIRST).withAiSummary());

        assertTrue(ran.contains(asked), ran.toString());
        assertTrue(
                changelog(HAT).contains(lines(updated(THE_USER, DECISION, SUMMARY_OF_CLAUDE, 1))),
                changelog(HAT));
    }

    @Test
    void aSummaryOfClaudeNeedsTheBriefsOn() {
        run(Adr.ADD, HAT_TITLE);
        run(Adr.DECIDE);
        gitHoldsTheDecisionOf(HAT);

        Refused refused =
                assertThrows(Refused.class, () -> run(asking(Adr.UPDATE, FIRST).withAiSummary()));

        assertEquals(
                Settings.ofOrDefaults(folder).off(Brief.SECTION).getMessage(),
                refused.getMessage());
    }

    @Test
    void aSummaryIsTheWordsOfTheAuthorOrTheOneOfClaudeAndBothAreRefusedWithTheUsage() {
        run(Adr.ADD, HAT_TITLE);

        Refused refused =
                assertThrows(
                        Refused.class,
                        () -> run(asking(words(Adr.UPDATE, FIRST, SUMMARY)).withAiSummary()));

        assertEquals(usage(), refused.getMessage());
    }

    @Test
    void updateOfARecordThatIsNotDecidedYetWritesTheRowUpdatedAndAsksGitNothing()
            throws IOException {
        run(Adr.ADD, HAT_TITLE);

        run(Adr.UPDATE, FIRST);

        assertEquals(stamped(DRAFT, Adr.PENDING), stamp(HAT));
        String written = Files.readString(record(HAT));
        assertTrue(written.contains(signed(Adr.UPDATED, THE_USER)), written);
        assertEquals("", changelog(HAT));
        assertEquals(List.of(), ran);
    }

    @Test
    void updateOfARecordThatIsAsItWasDecidedIsRefused() throws IOException {
        run(Adr.ADD, HAT_TITLE);
        run(Adr.DECIDE);
        gitHoldsTheDecisionOf(HAT);
        answers.put(difference(path(RECORDS, HAT), DECISION), "");

        Refused refused = assertThrows(Refused.class, () -> run(Adr.UPDATE, FIRST));

        assertEquals(Adr.AS_DECIDED.formatted(FIRST, DECISION), refused.getMessage());
        assertEquals(stamped(DECIDED, THE_USER), stamp(HAT));
    }

    @Test
    void diffPrintsWhatGitSaysOfARecordAgainstItsLastDecision() {
        run(Adr.ADD, HAT_TITLE);
        gitHoldsTheDecisionOf(HAT);
        out.reset();

        run(Adr.DIFF, FIRST);

        assertEquals(WHAT_CHANGED, printed());
    }

    @Test
    void diffTakesItsCommitsBeforeTheDashesAsGitDoes() {
        String between = AdrFixtures.A_DIFFERENCE;
        run(Adr.ADD, HAT_TITLE);
        answers.put(difference(path(RECORDS, HAT), A_COMMIT, ANOTHER_COMMIT), between);
        out.reset();

        run(asking(Adr.DIFF, A_COMMIT, ANOTHER_COMMIT).afterTheDashes(FIRST));

        assertEquals(between, printed());
    }

    @Test
    void diffWithoutANumberTakesEveryRecordThatHasADecision() {
        run(Adr.ADD, HAT_TITLE);
        run(Adr.ADD, BEARD_TITLE);
        gitHoldsTheDecisionOf(HAT);
        answers.put(history(DECIDED, path(RECORDS, BEARD)), "");
        out.reset();

        run(Adr.DIFF);

        assertEquals(WHAT_CHANGED, printed());
    }

    @Test
    void diffOfARecordGitHoldsNoDecisionOfIsRefusedByItsNumber() {
        run(Adr.ADD, HAT_TITLE);
        answers.put(history(DECIDED, path(RECORDS, HAT)), "");

        Refused refused = assertThrows(Refused.class, () -> run(Adr.DIFF, FIRST));

        assertEquals(Adr.NO_DECISION.formatted(FIRST, DECIDED), refused.getMessage());
    }

    @Test
    void addAlwaysAppendsTheNumberAfterTheLast() throws IOException {
        Files.createDirectories(records());
        Files.writeString(record(named(3, "the-third")), lines(titled(3, "The third")));
        Files.writeString(record(named(12, OLDER_NAME)), lines(titled(12, OLDER_TITLE)));

        run(Adr.ADD, HAT_TITLE);

        assertTrue(Files.isRegularFile(record(named(13, HAT_NAME))), printed());
    }

    @Test
    void addWritesFromTheTemplateOfTheFolderWhenInitPutOneThere() throws IOException {
        String template = Adr.TITLE + "%s %s, %s";
        Files.createDirectories(records());
        Files.writeString(
                record(Adr.TEMPLATE),
                lines(template.formatted(Adr.THE_NUMBER, Adr.THE_TITLE, Adr.THE_DATE)));

        run(Adr.ADD, SHORT_TITLE);

        assertEquals(
                lines(template.formatted(Adr.NUMBER.formatted(1), SHORT_TITLE, TODAY)),
                Files.readString(record(SHORT)));
    }

    @Test
    void theTemplateTheSettingsNameWinsAndOneThatIsNoFileIsRefused() throws IOException {
        Path mine = folder.resolve(AdrFixtures.MINE);
        String template = AdrFixtures.ITS_TEMPLATE;
        theSettingsSay(oneFolder(key(Adr.OWN_TEMPLATE), mine.getFileName().toString()).text());

        Refused refused = assertThrows(Refused.class, () -> run(Adr.ADD, SHORT_TITLE));
        assertEquals(
                Adr.NO_TEMPLATE.formatted(
                        Init.SETTINGS, Adr.OWN_TEMPLATE, Refused.noFile(mine).getMessage()),
                refused.getMessage());

        Files.writeString(mine, lines(template.formatted(Adr.THE_NUMBER)));
        run(Adr.ADD, SHORT_TITLE);
        assertEquals(
                lines(template.formatted(Adr.NUMBER.formatted(1))),
                Files.readString(record(SHORT)));
    }

    @Test
    void withoutSettingsTheRecordsAreInDocsAdr() throws IOException {
        Files.delete(folder.resolve(Init.SETTINGS));

        run(Adr.ADD, HAT_TITLE);

        assertTrue(
                Files.isRegularFile(folder.resolve(ofTheTool(Adr.RECORDS)).resolve(HAT)),
                printed());
    }

    private void theSettingsNameTwoSets() throws IOException {
        theSettingsSay(twoSets());
    }

    /// Runs the words on the set of that name, as `--records <name>` asks.
    private void runOn(String records, String... words) {
        run(asking(words).approvedBy(GRETA).on(records));
    }

    private Path ofTheGuild(String name) {
        return folder.resolve(RECORDS_OF_THE_GUILD).resolve(name);
    }

    @Test
    void aCommandWithoutRecordsWorksOnTheFirstFolderTheSettingsName() throws IOException {
        theSettingsNameTwoSets();

        run(Adr.ADD, HAT_TITLE);

        assertEquals(lines(record(HAT)), printed());
    }

    @Test
    void addWithRecordsWritesIntoThatFolderWithANumberOfItsOwn() throws IOException {
        theSettingsNameTwoSets();
        run(Adr.ADD, HAT_TITLE);
        run(Adr.ADD, BEARD_TITLE);
        out.reset();

        runOn(GUILD, Adr.ADD, PAGES_TITLE);

        assertEquals(lines(ofTheGuild(PAGES)), printed());
    }

    @Test
    void listPrintsTheRecordsOfTheFirstFolderAndWithRecordsTheOnesOfThatFolder()
            throws IOException {
        theSettingsNameTwoSets();
        run(Adr.ADD, HAT_TITLE);
        runOn(GUILD, Adr.ADD, PAGES_TITLE);
        out.reset();

        run(Adr.LIST);
        assertEquals(lines(listed(1, DRAFT, TODAY, HAT_TITLE)), printed());
        out.reset();

        runOn(GUILD, Adr.LIST);
        assertEquals(lines(listed(1, DRAFT, TODAY, PAGES_TITLE)), printed());
    }

    @ParameterizedTest
    @ValueSource(strings = {Adr.REVIEW, Adr.DECIDE, Adr.UPDATE})
    void aSubcommandWithRecordsTakesTheRecordOfThatNumberInThatFolder(String subcommand)
            throws IOException {
        theSettingsNameTwoSets();
        run(Adr.ADD, HAT_TITLE);
        runOn(GUILD, Adr.ADD, PAGES_TITLE);
        out.reset();

        runOn(GUILD, subcommand, FIRST);

        assertEquals(lines(ofTheGuild(PAGES)), printed());
        assertEquals(stamped(DRAFT, Adr.PENDING), stamp(HAT));
    }

    @Test
    void diffWithRecordsAsksGitForTheRecordOfThatFolder() throws IOException {
        String said = AdrFixtures.A_DIFFERENCE_OF_THE_GUILD;
        theSettingsNameTwoSets();
        runOn(GUILD, Adr.ADD, PAGES_TITLE);
        answers.put(difference(path(RECORDS_OF_THE_GUILD, PAGES), A_COMMIT), said);
        out.reset();

        run(asking(Adr.DIFF, A_COMMIT).afterTheDashes(FIRST).on(GUILD));

        assertEquals(said, printed());
    }

    @Test
    void recordsWithANameTheSettingsDoNotHoldIsRefusedWithTheNamesTheyHold() throws IOException {
        String gnomes = AdrFixtures.NO_SET;
        theSettingsNameTwoSets();

        Refused refused = assertThrows(Refused.class, () -> runOn(gnomes, Adr.LIST));

        assertEquals(
                Adr.NO_RECORDS_NAMED.formatted(gnomes, String.join(Adr.AND, BURROW, GUILD)),
                refused.getMessage());
    }

    @Test
    void anEntryOfTheRecordsWithoutAFolderIsRefusedByItsName() throws IOException {
        theSettingsSay(sets(BURROW, null));

        Refused refused = assertThrows(Refused.class, () -> run(Adr.LIST));

        assertEquals(noValue(Adr.RECORDS, BURROW), refused.getMessage());
    }

    /// The guild says its status in words of its own; the burrow, the first, in the repository's.
    private void theGuildHasWordsOfItsOwn() throws IOException {
        Map<String, Object> ofTheGuild =
                entries(
                        FOLDER,
                        RECORDS_OF_THE_GUILD,
                        key(Adr.IN_REVIEW),
                        PROPOSED,
                        key(Adr.DECIDED),
                        ACCEPTED);
        theSettingsSay(sets(BURROW, RECORDS, GUILD, ofTheGuild));
    }

    private String statusOfTheGuilds(String name) throws IOException {
        return said(Files.readAllLines(ofTheGuild(name)), Adr.STATUS).getFirst();
    }

    @Test
    void aSetWithWordsOfItsOwnIsMovedInThoseWords() throws IOException {
        theGuildHasWordsOfItsOwn();
        runOn(GUILD, Adr.ADD, PAGES_TITLE);

        runOn(GUILD, Adr.REVIEW, FIRST);
        assertEquals(PROPOSED, statusOfTheGuilds(PAGES));

        runOn(GUILD, Adr.DECIDE, FIRST);
        assertEquals(ACCEPTED, statusOfTheGuilds(PAGES));
    }

    @Test
    void theFirstSetKeepsTheWordsOfTheRepositoryBesideASetWithItsOwn() throws IOException {
        theGuildHasWordsOfItsOwn();
        run(Adr.ADD, HAT_TITLE);

        run(Adr.REVIEW, FIRST);

        assertEquals(stamped(IN_REVIEW, Adr.PENDING), stamp(HAT));
    }

    @Test
    void updateReadsTheDecisionOfASetInTheWordOfThatSet() throws IOException {
        theGuildHasWordsOfItsOwn();
        runOn(GUILD, Adr.ADD, PAGES_TITLE);
        runOn(GUILD, Adr.DECIDE, FIRST);
        // git is asked for the word of the set, and holds no commit with it
        answers.put(history(ACCEPTED, path(RECORDS_OF_THE_GUILD, PAGES)), "");

        Refused refused = assertThrows(Refused.class, () -> runOn(GUILD, Adr.UPDATE, FIRST));

        assertEquals(Adr.NO_DECISION.formatted(FIRST, ACCEPTED), refused.getMessage());
    }

    @Test
    void anEntryOfTheRecordsWithWordsAndNoFolderIsRefusedByItsFolder() throws IOException {
        theSettingsSay(sets(GUILD, entries(key(Adr.DECIDED), ACCEPTED)));

        Refused refused = assertThrows(Refused.class, () -> run(Adr.LIST));

        assertEquals(noValue(Adr.RECORDS, GUILD, FOLDER), refused.getMessage());
    }

    @Test
    void recordsWhereTheSettingsNameOneFolderIsRefusedSinceTheFolderHasNoName() {
        Refused refused = assertThrows(Refused.class, () -> runOn(GUILD, Adr.LIST));

        assertEquals(
                Adr.NOT_NAMED.formatted(RECORDS, Adr.RECORDS, Init.SETTINGS), refused.getMessage());
    }

    @Test
    void listPrintsALinePerRecordByNumberWithStatusDateAndTitle() {
        run(Adr.ADD, PAGES_TITLE);
        run(Adr.ADD, HAT_TITLE);
        out.reset();

        run(Adr.LIST);

        assertEquals(
                lines(listed(1, DRAFT, TODAY, PAGES_TITLE), listed(2, DRAFT, TODAY, HAT_TITLE)),
                printed());
    }

    @Test
    void anApprovalOfANumberNoRecordHasIsRefused() {
        String seven = AdrFixtures.NO_RECORD;
        run(Adr.ADD, PAGES_TITLE);

        Refused refused =
                assertThrows(Refused.class, () -> fix(List.of(ARCHIE), Adr.DECIDE, seven));

        assertEquals(Adr.NO_RECORD.formatted(seven), refused.getMessage());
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
