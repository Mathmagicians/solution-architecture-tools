package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.AdrFixtures.ACCEPTED;
import static dk.mathmagicians.archie.AdrFixtures.ANOTHER_COMMIT;
import static dk.mathmagicians.archie.AdrFixtures.A_COMMIT;
import static dk.mathmagicians.archie.AdrFixtures.BEARD;
import static dk.mathmagicians.archie.AdrFixtures.DECIDED;
import static dk.mathmagicians.archie.AdrFixtures.DECISION;
import static dk.mathmagicians.archie.AdrFixtures.DRAFT;
import static dk.mathmagicians.archie.AdrFixtures.FIRST;
import static dk.mathmagicians.archie.AdrFixtures.FOLDER;
import static dk.mathmagicians.archie.AdrFixtures.GITHUB_USER;
import static dk.mathmagicians.archie.AdrFixtures.HAT;
import static dk.mathmagicians.archie.AdrFixtures.IMPACT;
import static dk.mathmagicians.archie.AdrFixtures.IN_REVIEW;
import static dk.mathmagicians.archie.AdrFixtures.NEWER;
import static dk.mathmagicians.archie.AdrFixtures.OLDER;
import static dk.mathmagicians.archie.AdrFixtures.PAGES;
import static dk.mathmagicians.archie.AdrFixtures.PROPOSED;
import static dk.mathmagicians.archie.AdrFixtures.RECORDS;
import static dk.mathmagicians.archie.AdrFixtures.RECORDS_OF_THE_GUILD;
import static dk.mathmagicians.archie.AdrFixtures.RED;
import static dk.mathmagicians.archie.AdrFixtures.SECOND;
import static dk.mathmagicians.archie.AdrFixtures.SHORT;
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
import static dk.mathmagicians.archie.AdrFixtures.unscored;
import static dk.mathmagicians.archie.AdrFixtures.updated;
import static dk.mathmagicians.archie.AdrFixtures.usage;
import static dk.mathmagicians.archie.AdrFixtures.words;
import static dk.mathmagicians.archie.Gnomes.ARCHIE;
import static dk.mathmagicians.archie.Gnomes.BURROW;
import static dk.mathmagicians.archie.Gnomes.DIGBY;
import static dk.mathmagicians.archie.Gnomes.GRETA;
import static dk.mathmagicians.archie.Gnomes.GUILD;
import static dk.mathmagicians.archie.atlassian.FileFixtures.bold;
import static dk.mathmagicians.archie.atlassian.FileFixtures.heading;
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
        answers.put(history(DECIDED, file), lines(NEWER, DECISION));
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
        run(Adr.ADD, HAT.title());
        out.reset();

        run(Adr.REVIEW);

        assertEquals(lines(record(HAT.file())), printed());
        assertEquals(stamped(IN_REVIEW, Adr.PENDING), stamp(HAT.file()));
    }

    @Test
    void reviewLeavesARecordThatIsDecidedAndPrintsNothing() throws IOException {
        run(Adr.ADD, HAT.title());
        run(Adr.DECIDE);
        out.reset();

        run(Adr.REVIEW);

        assertEquals("", printed());
        assertEquals(stamped(DECIDED, THE_USER), stamp(HAT.file()));
    }

    @Test
    void reviewOfARecordThatIsNamedAndInReviewLeavesItAndSaysSo() throws IOException {
        run(Adr.ADD, HAT.title());
        run(Adr.REVIEW);
        out.reset();

        run(Adr.REVIEW, FIRST);

        assertEquals("", printed());
        assertEquals(lines(Archie.said(Adr.IN_REVIEW_ALREADY.formatted(FIRST))), err.portable());
        assertEquals(stamped(IN_REVIEW, Adr.PENDING), stamp(HAT.file()));
    }

    @Test
    void reviewWithANumberMovesThatRecordOnly() throws IOException {
        run(Adr.ADD, HAT.title());
        run(Adr.ADD, BEARD.title());

        run(Adr.REVIEW, SECOND);

        assertEquals(stamped(DRAFT, Adr.PENDING), stamp(HAT.file()));
        assertEquals(stamped(IN_REVIEW, Adr.PENDING), stamp(BEARD.file()));
    }

    static Stream<Arguments> whoApproves() {
        return Stream.of(
                Arguments.of("the user of GitHub, where nothing else names one", "", "", THE_USER),
                Arguments.of(
                        "the setting, before the user of GitHub", "", ARCHIE.name(), ARCHIE.name()),
                Arguments.of(
                        "the flag, before the setting", GRETA.name(), ARCHIE.name(), GRETA.name()));
    }

    @ParameterizedTest(name = Cases.BY_ITS_RULE)
    @MethodSource("whoApproves")
    void decideMovesARecordInReviewToDecidedApprovedBy(
            String rule, String flag, String setting, String approver) throws IOException {
        if (!setting.isEmpty()) {
            AccountTest.own(folder, lines(line(Adr.APPROVER, setting)));
        }
        run(Adr.ADD, HAT.title());
        run(Adr.REVIEW);

        run(flag.isEmpty() ? List.of() : List.of(flag), Adr.DECIDE);

        assertEquals(stamped(DECIDED, approver), stamp(HAT.file()));
    }

    @Test
    void aSecondApproverOfADecidedRecordThatIsNamedIsStampedBesideTheFirst() throws IOException {
        run(Adr.ADD, HAT.title());
        run(List.of(GRETA.name()), Adr.DECIDE, FIRST);
        out.reset();

        run(List.of(DIGBY.name()), Adr.DECIDE, FIRST);
        run(List.of(GRETA.name()), Adr.DECIDE, FIRST);

        assertEquals(stamped(DECIDED, GRETA.name(), DIGBY.name()), stamp(HAT.file()));
        assertEquals(lines(record(HAT.file())), printed());
    }

    @Test
    void decideOfARecordThatIsNamedAndDecidedByThatApproverLeavesItAndSaysSo() throws IOException {
        run(Adr.ADD, HAT.title());
        run(List.of(GRETA.name()), Adr.DECIDE, FIRST);
        out.reset();

        run(List.of(GRETA.name()), Adr.DECIDE, FIRST);

        assertEquals("", printed());
        assertEquals(
                lines(Archie.said(Adr.DECIDED_ALREADY.formatted(FIRST, GRETA.name()))),
                err.portable());
        assertEquals(stamped(DECIDED, GRETA.name()), stamp(HAT.file()));
    }

    @Test
    void decideWithoutANumberStampsNoRecordThatIsDecidedAlreadyAndSaysNoLine() throws IOException {
        run(Adr.ADD, HAT.title());
        run(List.of(GRETA.name()), Adr.DECIDE);

        run(List.of(DIGBY.name()), Adr.DECIDE);

        assertEquals(stamped(DECIDED, GRETA.name()), stamp(HAT.file()));
        assertEquals("", err.text());
    }

    @Test
    void decideWithNoApproverToNameIsRefusedAndMovesNothing() throws IOException {
        githubUser = null;
        run(Adr.ADD, HAT.title());

        Refused refused = assertThrows(Refused.class, () -> run(Adr.DECIDE));

        assertEquals(Adr.NO_APPROVER.formatted(Adr.APPROVER, Account.FILE), refused.getMessage());
        assertEquals(stamped(DRAFT, Adr.PENDING), stamp(HAT.file()));
    }

    @Test
    void aStatusTheSettingsNameWinsOverTheOneOfTheTool() throws IOException {
        String underReview = AdrFixtures.UNDER_REVIEW;
        theSettingsSay(oneFolder(key(Adr.IN_REVIEW), underReview).text());
        run(Adr.ADD, HAT.title());

        run(Adr.REVIEW);

        assertEquals(stamped(underReview, Adr.PENDING), stamp(HAT.file()));
    }

    @Test
    void aNewRecordSaysTheWordTheSettingsHaveForADraftAndReviewMovesIt() throws IOException {
        String proposed = AdrFixtures.NOT_YET_ASKED;
        theSettingsSay(oneFolder(key(Adr.DRAFT), proposed).text());

        run(Adr.ADD, HAT.title());
        assertEquals(stamped(proposed, Adr.PENDING), stamp(HAT.file()));

        run(Adr.REVIEW);
        assertEquals(stamped(IN_REVIEW, Adr.PENDING), stamp(HAT.file()));
    }

    /// Runs the words with the names of `--fix-approver`.
    private void fix(List<String> names, String... words) {
        run(asking(words).fixedTo(names.toArray(String[]::new)));
    }

    @Test
    void decideWithFixApproverWritesTheNamesInPlaceOfTheOnesOfADecidedRecord() throws IOException {
        run(Adr.ADD, PAGES.title());
        run(List.of(DIGBY.name()), Adr.DECIDE, FIRST);
        out.reset();

        fix(List.of(ARCHIE.name(), GRETA.name()), Adr.DECIDE, FIRST);

        assertEquals(lines(record(PAGES.file())), printed());
        assertEquals(stamped(DECIDED, ARCHIE.name(), GRETA.name()), stamp(PAGES.file()));
    }

    @Test
    void aFixedApproverGetsALineInTheChangelogThatSaysWhoStoodThere() throws IOException {
        run(Adr.ADD, PAGES.title());
        run(List.of(DIGBY.name()), Adr.DECIDE, FIRST);

        fix(List.of(GRETA.name()), Adr.DECIDE, FIRST);

        assertEquals(
                logged(decided(DIGBY.name()), fixed(THE_USER, GRETA.name(), DIGBY.name())),
                changelog(PAGES.file()));
    }

    @Test
    void fixApproverWithTheNamesTheRecordHasLeavesItAndSaysSo() throws IOException {
        run(Adr.ADD, PAGES.title());
        run(List.of(GRETA.name()), Adr.DECIDE, FIRST);
        String decided = Files.readString(record(PAGES.file()));
        out.reset();

        fix(List.of(GRETA.name()), Adr.DECIDE, FIRST);

        assertEquals("", printed());
        assertEquals(
                lines(Archie.said(Adr.DECIDED_ALREADY.formatted(FIRST, GRETA.name()))),
                err.portable());
        assertEquals(decided, Files.readString(record(PAGES.file())));
    }

    @Test
    void fixApproverOfARecordThatIsNotDecidedIsRefusedAndTheRecordStays() throws IOException {
        run(Adr.ADD, PAGES.title());

        Refused refused =
                assertThrows(Refused.class, () -> fix(List.of(GRETA.name()), Adr.DECIDE, FIRST));

        assertEquals(Adr.NOT_DECIDED_YET.formatted(FIRST, DRAFT), refused.getMessage());
        assertEquals(stamped(DRAFT, Adr.PENDING), stamp(PAGES.file()));
    }

    static Stream<Arguments> aFixThatIsNoForm() {
        return Stream.of(
                Arguments.of("without a number", asking(Adr.DECIDE).fixedTo(GRETA.name())),
                Arguments.of(
                        "with an approver to add beside it",
                        asking(Adr.DECIDE, FIRST).approvedBy(DIGBY.name()).fixedTo(GRETA.name())));
    }

    @ParameterizedTest(name = Cases.BY_ITS_RULE)
    @MethodSource("aFixThatIsNoForm")
    void fixApproverIsRefusedWithTheUsage(String rule, AdrFixtures.Asking asking) {
        run(Adr.ADD, PAGES.title());

        Refused refused = assertThrows(Refused.class, () -> run(asking));

        assertEquals(usage(), refused.getMessage());
    }

    @Test
    void fixApproverWithRecordsTakesTheRecordOfThatFolder() throws IOException {
        theSettingsNameTwoSets();
        runOn(GUILD, Adr.ADD, PAGES.title());
        runOn(GUILD, Adr.DECIDE, FIRST);
        out.reset();

        run(asking(Adr.DECIDE, FIRST).on(GUILD).fixedTo(DIGBY.name()));

        assertEquals(lines(ofTheGuild(PAGES.file())), printed());
        String written = Files.readString(ofTheGuild(PAGES.file()));
        assertTrue(written.contains(row(Adr.APPROVED_BY, DIGBY.name())), written);
    }

    @Test
    void editIsNoSubcommandAndIsRefusedWithTheUsage() {
        String edit = AdrFixtures.NO_SUBCOMMAND;
        run(Adr.ADD, PAGES.title());

        Refused refused =
                assertThrows(Refused.class, () -> run(List.of(ARCHIE.name()), edit, FIRST));

        assertEquals(usage(), refused.getMessage());
    }

    @Test
    void theTemplateOfTheFolderIsWrittenByInitAndAdrRefusesItWithItsUsage() {
        Refused refused = assertThrows(Refused.class, () -> run(Init.COMMAND));

        assertEquals(usage(), refused.getMessage());
    }

    /// The parts of the template, typed here: that the template holds them is what the test proves.
    static Stream<String> whatTheTemplateOfTheToolHolds() {
        String[] qualities = {
            "Usability", "Simplicity", "Reliability", "Security", "Evolvability", "In total"
        };
        return Stream.of(
                lines(titleOfTheTemplate()),
                headed(qualities),
                unscored("Before", qualities.length),
                unscored("After", qualities.length),
                unscored(bold("Score"), qualities.length),
                heading("Context"),
                Burrow.ITS_HEADING,
                heading("Consequences"));
    }

    @ParameterizedTest
    @MethodSource("whatTheTemplateOfTheToolHolds")
    void theTemplateOfTheToolHasTheQualitiesAtAGlance(String part) {
        assertTrue(Adr.template().contains(part), Adr.template());
    }

    @Test
    void addWritesTheTemplateWithItsNumberItsTitleAndTheDay() throws IOException {
        run(words(Adr.ADD, PAGES.title()));

        Path added = record(PAGES.file());
        assertEquals(lines(added), printed());
        String written = Files.readString(added);
        assertTrue(written.startsWith(lines(titled(1, PAGES.title()))), written);
        assertTrue(written.contains(signed(Adr.CREATED, THE_USER)), written);
        assertEquals(stamped(DRAFT, Adr.PENDING), stamp(PAGES.file()));
    }

    @Test
    void addWritesTheDayAloneWhereNoPlaceGivesTheNameOfTheAuthor() throws IOException {
        githubUser = null;

        run(Adr.ADD, PAGES.title());

        String written = Files.readString(record(PAGES.file()));
        assertTrue(written.contains(row(Adr.CREATED, TODAY.toString())), written);
    }

    @Test
    void listReadsTheDayOfARecordWrittenBeforeFromItsRowDate() throws IOException {
        String day = AdrFixtures.A_DAY;
        Files.createDirectories(records());
        Files.writeString(
                record(named(3, OLDER.name())),
                aRecord(titled(3, OLDER.title()), row(Adr.STATUS, DECIDED), row(Adr.DATE, day)));

        run(Adr.LIST);

        assertEquals(lines(listed(3, DECIDED, day, OLDER.title())), printed());
    }

    @Test
    void decideAddsItsLineToTheChangelogUnderTheHeaderWithTheLabel() throws IOException {
        run(Adr.ADD, HAT.title());

        run(Adr.DECIDE);

        assertEquals(logged(decided(THE_USER)), changelog(HAT.file()));
        String written = Files.readString(record(HAT.file()));
        assertTrue(
                written.indexOf(row(Adr.APPROVED_BY, THE_USER)) < written.indexOf(Adr.CHANGELOG),
                written);
    }

    @Test
    void anApprovalOfARecordThatIsDecidedAddsItsOwnLineAfterTheFirst() throws IOException {
        run(Adr.ADD, HAT.title());
        run(List.of(GRETA.name()), Adr.DECIDE, FIRST);

        run(List.of(GRETA.name(), DIGBY.name()), Adr.DECIDE, FIRST);

        assertEquals(logged(decided(GRETA.name()), decided(DIGBY.name())), changelog(HAT.file()));
    }

    @Test
    void updateSendsADecidedRecordBackToReviewAndSaysSinceWhichCommit() throws IOException {
        run(Adr.ADD, HAT.title());
        run(List.of(GRETA.name()), Adr.DECIDE);
        gitHoldsTheDecisionOf(HAT.file());
        out.reset();

        run(Adr.UPDATE, FIRST);

        assertEquals(lines(record(HAT.file())), printed());
        assertEquals(stamped(IN_REVIEW, Adr.PENDING), stamp(HAT.file()));
        String written = Files.readString(record(HAT.file()));
        assertTrue(written.contains(signed(Adr.UPDATED, THE_USER)), written);
        assertEquals(
                logged(decided(GRETA.name()), updated(THE_USER, DECISION, 1)),
                changelog(HAT.file()));
    }

    @Test
    void updateTakesTheWordsOfTheAuthorAsTheSummary() throws IOException {
        run(Adr.ADD, HAT.title());
        run(Adr.DECIDE);
        gitHoldsTheDecisionOf(HAT.file());

        run(words(Adr.UPDATE, FIRST, sentence(SUMMARY)));

        assertTrue(
                changelog(HAT.file()).contains(lines(updated(THE_USER, DECISION, SUMMARY, 1))),
                changelog(HAT.file()));
    }

    @Test
    void updateWithAiSummaryAsksClaudeWithThePromptOfTheRecordsAndTheDiff() throws IOException {
        theSettingsSay(oneFolder().on(Brief.SECTION).text());
        run(Adr.ADD, HAT.title());
        run(Adr.DECIDE);
        gitHoldsTheDecisionOf(HAT.file());
        List<String> asked =
                List.of(
                        ofTheTool(Brief.PROGRAM),
                        Brief.PRINT,
                        Brief.PROMPT,
                        Adr.seed(),
                        WHAT_CHANGED);
        answers.put(typed(asked), lines("", sentence(SUMMARY_OF_CLAUDE)));

        run(asking(Adr.UPDATE, FIRST).withAiSummary());

        assertTrue(ran.contains(asked), ran.toString());
        assertTrue(
                changelog(HAT.file())
                        .contains(lines(updated(THE_USER, DECISION, SUMMARY_OF_CLAUDE, 1))),
                changelog(HAT.file()));
    }

    @Test
    void aSummaryOfClaudeNeedsTheBriefsOn() {
        run(Adr.ADD, HAT.title());
        run(Adr.DECIDE);
        gitHoldsTheDecisionOf(HAT.file());

        Refused refused =
                assertThrows(Refused.class, () -> run(asking(Adr.UPDATE, FIRST).withAiSummary()));

        assertEquals(
                Settings.ofOrDefaults(folder).off(Brief.SECTION).getMessage(),
                refused.getMessage());
    }

    @Test
    void aSummaryIsTheWordsOfTheAuthorOrTheOneOfClaudeAndBothAreRefusedWithTheUsage() {
        run(Adr.ADD, HAT.title());

        Refused refused =
                assertThrows(
                        Refused.class,
                        () -> run(asking(words(Adr.UPDATE, FIRST, SUMMARY)).withAiSummary()));

        assertEquals(usage(), refused.getMessage());
    }

    @Test
    void updateOfARecordThatIsNotDecidedYetWritesTheRowUpdatedAndAsksGitNothing()
            throws IOException {
        run(Adr.ADD, HAT.title());

        run(Adr.UPDATE, FIRST);

        assertEquals(stamped(DRAFT, Adr.PENDING), stamp(HAT.file()));
        String written = Files.readString(record(HAT.file()));
        assertTrue(written.contains(signed(Adr.UPDATED, THE_USER)), written);
        assertEquals("", changelog(HAT.file()));
        assertEquals(List.of(), ran);
    }

    @Test
    void updateOfARecordThatIsAsItWasDecidedIsRefused() throws IOException {
        run(Adr.ADD, HAT.title());
        run(Adr.DECIDE);
        gitHoldsTheDecisionOf(HAT.file());
        answers.put(difference(path(RECORDS, HAT.file()), DECISION), "");

        Refused refused = assertThrows(Refused.class, () -> run(Adr.UPDATE, FIRST));

        assertEquals(Adr.AS_DECIDED.formatted(FIRST, DECISION), refused.getMessage());
        assertEquals(stamped(DECIDED, THE_USER), stamp(HAT.file()));
    }

    @Test
    void diffPrintsWhatGitSaysOfARecordAgainstItsLastDecision() {
        run(Adr.ADD, HAT.title());
        gitHoldsTheDecisionOf(HAT.file());
        out.reset();

        run(Adr.DIFF, FIRST);

        assertEquals(WHAT_CHANGED, printed());
    }

    @Test
    void diffTakesItsCommitsBeforeTheDashesAsGitDoes() {
        String between = AdrFixtures.A_DIFFERENCE;
        run(Adr.ADD, HAT.title());
        answers.put(difference(path(RECORDS, HAT.file()), A_COMMIT, ANOTHER_COMMIT), between);
        out.reset();

        run(asking(Adr.DIFF, A_COMMIT, ANOTHER_COMMIT).afterTheDashes(FIRST));

        assertEquals(between, printed());
    }

    @Test
    void diffWithoutANumberTakesEveryRecordThatHasADecision() {
        run(Adr.ADD, HAT.title());
        run(Adr.ADD, BEARD.title());
        gitHoldsTheDecisionOf(HAT.file());
        answers.put(history(DECIDED, path(RECORDS, BEARD.file())), "");
        out.reset();

        run(Adr.DIFF);

        assertEquals(WHAT_CHANGED, printed());
    }

    @Test
    void diffOfARecordGitHoldsNoDecisionOfIsRefusedByItsNumber() {
        run(Adr.ADD, HAT.title());
        answers.put(history(DECIDED, path(RECORDS, HAT.file())), "");

        Refused refused = assertThrows(Refused.class, () -> run(Adr.DIFF, FIRST));

        assertEquals(Adr.NO_DECISION.formatted(FIRST, DECIDED), refused.getMessage());
    }

    @Test
    void addAlwaysAppendsTheNumberAfterTheLast() throws IOException {
        Files.createDirectories(records());
        Files.writeString(record(named(3, BEARD.name())), lines(titled(3, BEARD.title())));
        Files.writeString(record(OLDER.file()), lines(titled(OLDER.number(), OLDER.title())));

        run(Adr.ADD, HAT.title());

        assertTrue(Files.isRegularFile(record(named(OLDER.number() + 1, HAT.name()))), printed());
    }

    @Test
    void addWritesFromTheTemplateOfTheFolderWhenInitPutOneThere() throws IOException {
        String template = AdrFixtures.OF_THE_FOLDER;
        Files.createDirectories(records());
        Files.writeString(
                record(Adr.TEMPLATE),
                lines(template.formatted(Adr.THE_NUMBER, Adr.THE_TITLE, Adr.THE_DATE)));

        run(Adr.ADD, SHORT.title());

        assertEquals(
                lines(template.formatted(Adr.NUMBER.formatted(1), SHORT.title(), TODAY)),
                Files.readString(record(SHORT.file())));
    }

    @Test
    void theTemplateTheSettingsNameWinsAndOneThatIsNoFileIsRefused() throws IOException {
        Path mine = folder.resolve(AdrFixtures.MINE);
        String template = AdrFixtures.ITS_TEMPLATE;
        theSettingsSay(oneFolder(key(Adr.OWN_TEMPLATE), mine.getFileName().toString()).text());

        Refused refused = assertThrows(Refused.class, () -> run(Adr.ADD, SHORT.title()));
        assertEquals(
                Adr.NO_TEMPLATE.formatted(
                        Init.SETTINGS, Adr.OWN_TEMPLATE, Refused.noFile(mine).getMessage()),
                refused.getMessage());

        Files.writeString(mine, lines(template.formatted(Adr.THE_NUMBER)));
        run(Adr.ADD, SHORT.title());
        assertEquals(
                lines(template.formatted(Adr.NUMBER.formatted(1))),
                Files.readString(record(SHORT.file())));
    }

    @Test
    void withoutSettingsTheRecordsAreInDocsAdr() throws IOException {
        Files.delete(folder.resolve(Init.SETTINGS));

        run(Adr.ADD, HAT.title());

        assertTrue(
                Files.isRegularFile(folder.resolve(ofTheTool(Adr.RECORDS)).resolve(HAT.file())),
                printed());
    }

    private void theSettingsNameTwoSets() throws IOException {
        theSettingsSay(twoSets());
    }

    /// Runs the words on the set of that name, as `--records <name>` asks.
    private void runOn(String records, String... words) {
        run(asking(words).approvedBy(GRETA.name()).on(records));
    }

    private Path ofTheGuild(String name) {
        return folder.resolve(RECORDS_OF_THE_GUILD).resolve(name);
    }

    @Test
    void aCommandWithoutRecordsWorksOnTheFirstFolderTheSettingsName() throws IOException {
        theSettingsNameTwoSets();

        run(Adr.ADD, HAT.title());

        assertEquals(lines(record(HAT.file())), printed());
    }

    @Test
    void addWithRecordsWritesIntoThatFolderWithANumberOfItsOwn() throws IOException {
        theSettingsNameTwoSets();
        run(Adr.ADD, HAT.title());
        run(Adr.ADD, BEARD.title());
        out.reset();

        runOn(GUILD, Adr.ADD, PAGES.title());

        assertEquals(lines(ofTheGuild(PAGES.file())), printed());
    }

    @Test
    void listPrintsTheRecordsOfTheFirstFolderAndWithRecordsTheOnesOfThatFolder()
            throws IOException {
        theSettingsNameTwoSets();
        run(Adr.ADD, HAT.title());
        runOn(GUILD, Adr.ADD, PAGES.title());
        out.reset();

        run(Adr.LIST);
        assertEquals(lines(listed(1, DRAFT, TODAY, HAT.title())), printed());
        out.reset();

        runOn(GUILD, Adr.LIST);
        assertEquals(lines(listed(1, DRAFT, TODAY, PAGES.title())), printed());
    }

    @ParameterizedTest
    @ValueSource(strings = {Adr.REVIEW, Adr.DECIDE, Adr.UPDATE})
    void aSubcommandWithRecordsTakesTheRecordOfThatNumberInThatFolder(String subcommand)
            throws IOException {
        theSettingsNameTwoSets();
        run(Adr.ADD, HAT.title());
        runOn(GUILD, Adr.ADD, PAGES.title());
        out.reset();

        runOn(GUILD, subcommand, FIRST);

        assertEquals(lines(ofTheGuild(PAGES.file())), printed());
        assertEquals(stamped(DRAFT, Adr.PENDING), stamp(HAT.file()));
    }

    @Test
    void diffWithRecordsAsksGitForTheRecordOfThatFolder() throws IOException {
        String said = AdrFixtures.A_DIFFERENCE_OF_THE_GUILD;
        theSettingsNameTwoSets();
        runOn(GUILD, Adr.ADD, PAGES.title());
        answers.put(difference(path(RECORDS_OF_THE_GUILD, PAGES.file()), A_COMMIT), said);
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
                Adr.NO_RECORDS_NAMED.formatted(gnomes, Refused.listed(List.of(BURROW, GUILD))),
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
        runOn(GUILD, Adr.ADD, PAGES.title());

        runOn(GUILD, Adr.REVIEW, FIRST);
        assertEquals(PROPOSED, statusOfTheGuilds(PAGES.file()));

        runOn(GUILD, Adr.DECIDE, FIRST);
        assertEquals(ACCEPTED, statusOfTheGuilds(PAGES.file()));
    }

    @Test
    void theFirstSetKeepsTheWordsOfTheRepositoryBesideASetWithItsOwn() throws IOException {
        theGuildHasWordsOfItsOwn();
        run(Adr.ADD, HAT.title());

        run(Adr.REVIEW, FIRST);

        assertEquals(stamped(IN_REVIEW, Adr.PENDING), stamp(HAT.file()));
    }

    @Test
    void updateReadsTheDecisionOfASetInTheWordOfThatSet() throws IOException {
        theGuildHasWordsOfItsOwn();
        runOn(GUILD, Adr.ADD, PAGES.title());
        runOn(GUILD, Adr.DECIDE, FIRST);
        // git is asked for the word of the set, and holds no commit with it
        answers.put(history(ACCEPTED, path(RECORDS_OF_THE_GUILD, PAGES.file())), "");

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
        run(Adr.ADD, PAGES.title());
        run(Adr.ADD, HAT.title());
        out.reset();

        run(Adr.LIST);

        assertEquals(
                lines(listed(1, DRAFT, TODAY, PAGES.title()), listed(2, DRAFT, TODAY, HAT.title())),
                printed());
    }

    @Test
    void anApprovalOfANumberNoRecordHasIsRefused() {
        String seven = AdrFixtures.NO_RECORD;
        run(Adr.ADD, PAGES.title());

        Refused refused =
                assertThrows(Refused.class, () -> fix(List.of(ARCHIE.name()), Adr.DECIDE, seven));

        assertEquals(Adr.NO_RECORD.formatted(seven), refused.getMessage());
    }

    @Test
    void theUsageOfTheHelpSaysWhatEachFormDoesInOneColumn() {
        String usage = CommandFixtures.theUsageIn(Adr.HELP);
        Pattern said = Pattern.compile(CommandFixtures.SAID_OF_A_FORM);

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
