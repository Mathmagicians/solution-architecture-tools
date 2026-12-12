package dk.mathmagicians.archtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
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

    private static final Pattern STAMP =
            Pattern.compile("^\\| (?:Status|Approved by) \\| (.*) \\|$");

    @TempDir Path folder;

    private final Printed out = new Printed();
    private final List<Path> opened = new ArrayList<>();
    private String githubUser = "archie";

    @BeforeEach
    void theSettingsNameTheFolderOfTheRecords() throws IOException {
        Files.writeString(folder.resolve(SETTINGS), SETTINGS_OF_THE_RECORDS);
    }

    private void run(String... words) {
        run(List.of(), words);
    }

    private void run(List<String> approvers, String... words) {
        Adr.run(
                folder,
                out.stream(),
                TODAY,
                opened::add,
                new Account(folder, folder.resolve("home"), name -> null),
                () -> githubUser,
                approvers,
                List.of(words));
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
    void decideWithoutANumberStampsNoRecordThatIsDecidedAlready() throws IOException {
        run("add", HAT_TITLE);
        run(List.of(GRETA), "decide");

        run(List.of(DIGBY), "decide");

        assertEquals("Decided, " + GRETA, stamp(HAT));
    }

    @Test
    void decideWithNoApproverToNameIsRefusedAndMovesNothing() throws IOException {
        githubUser = null;
        run("add", HAT_TITLE);

        Refused refused = assertThrows(Refused.class, () -> run("decide"));

        assertTrue(refused.getMessage().contains(Adr.APPROVER), refused.getMessage());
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
    void editWithApproversWritesThemIntoTheRecordAndOpensNoEditor() throws IOException {
        run("add", PAGES_TITLE);
        out.reset();

        run(List.of(ARCHIE, GRETA), "edit", "1");

        assertEquals(record(PAGES) + "\n", printed());
        assertEquals("Draft, " + ARCHIE + ", " + GRETA, stamp(PAGES));
        assertEquals(List.of(), opened);
    }

    @Test
    void initWritesTheTemplateOfTheToolIntoTheFolderAndLeavesOneThatIsThere() throws IOException {
        run("init");

        assertEquals(record(Adr.TEMPLATE) + "\n", printed());
        assertEquals(Adr.template(), Files.readString(record(Adr.TEMPLATE)));
        Refused refused = assertThrows(Refused.class, () -> run("init"));
        assertTrue(
                refused.getMessage().endsWith("is there, and stays as it is"),
                refused.getMessage());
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
        assertTrue(written.contains("| Date | " + TODAY + " |"), written);
        assertEquals("Draft, Pending", stamp(PAGES));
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
    void editOpensTheRecordOfTheNumberAndRefusesANumberNoRecordHas() {
        run("add", PAGES_TITLE);

        run("edit", "1");

        assertEquals(List.of(record(PAGES)), opened);
        Refused refused = assertThrows(Refused.class, () -> run("edit", "7"));
        assertEquals("no record has the number 7", refused.getMessage());
    }
}
