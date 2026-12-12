package dk.mathmagicians.archtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AdrTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 12);

    @TempDir Path folder;

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final List<Path> opened = new ArrayList<>();
    private String githubUser = "archie";

    @BeforeEach
    void theSettingsNameTheFolderOfTheRecords() throws IOException {
        Files.writeString(folder.resolve("arch-tool.yaml"), "adr:\n  records: pages/adr\n");
    }

    private void run(String... words) {
        run(List.of(), words);
    }

    private void run(List<String> approvers, String... words) {
        Adr.run(
                folder,
                new PrintStream(out, true, StandardCharsets.UTF_8),
                TODAY,
                opened::add,
                new Account(folder, folder.resolve("home"), name -> null),
                () -> githubUser,
                approvers,
                List.of(words));
    }

    private String status(String name) throws IOException {
        return Files.readAllLines(record(name)).stream()
                .filter(line -> line.startsWith("| Status |") || line.startsWith("| Approved by |"))
                .reduce("", (rows, row) -> rows + row + "\n");
    }

    @Test
    void reviewMovesADraftToInReviewAndPrintsItsFile() throws IOException {
        run("add", "The hat is pointed");
        out.reset();

        run("review");

        assertEquals(record("adr001-the-hat-is-pointed.md") + "\n", printed());
        assertEquals(
                "| Status | In review |\n| Approved by | Pending |\n",
                status("adr001-the-hat-is-pointed.md"));
    }

    @Test
    void reviewLeavesARecordThatIsDecidedAndPrintsNothing() throws IOException {
        run("add", "The hat is pointed");
        run("decide");
        out.reset();

        run("review");

        assertEquals("", printed());
        assertTrue(status("adr001-the-hat-is-pointed.md").startsWith("| Status | Decided |"));
    }

    @Test
    void reviewWithANumberMovesThatRecordOnly() throws IOException {
        run("add", "The hat is pointed");
        run("add", "The beard is white");

        run("review", "2");

        assertTrue(status("adr001-the-hat-is-pointed.md").startsWith("| Status | Draft |"));
        assertTrue(status("adr002-the-beard-is-white.md").startsWith("| Status | In review |"));
    }

    @Test
    void decideMovesARecordInReviewToDecidedApprovedByTheUserOfGitHub() throws IOException {
        run("add", "The hat is pointed");
        run("review");

        run("decide");

        assertEquals(
                "| Status | Decided |\n| Approved by | @archie |\n",
                status("adr001-the-hat-is-pointed.md"));
    }

    @Test
    void theSettingSaysHowTheApproverIsSpelledBeforeTheUserOfGitHub() throws IOException {
        AccountTest.own(folder, "ADR_APPROVER=@Archie.Diagnome\n");
        run("add", "The hat is pointed");

        run("decide");

        assertTrue(
                status("adr001-the-hat-is-pointed.md")
                        .endsWith("| Approved by | @Archie.Diagnome |\n"));
    }

    @Test
    void theFlagNamesTheApproverBeforeTheSetting() throws IOException {
        run("add", "The hat is pointed");

        run(List.of("@Greta.Gnome"), "decide");

        assertTrue(
                status("adr001-the-hat-is-pointed.md")
                        .endsWith("| Approved by | @Greta.Gnome |\n"));
    }

    @Test
    void decideWithNoApproverToNameIsRefusedAndMovesNothing() throws IOException {
        githubUser = null;
        run("add", "The hat is pointed");

        Refused refused = assertThrows(Refused.class, () -> run("decide"));

        assertTrue(refused.getMessage().contains("ADR_APPROVER"), refused.getMessage());
        assertTrue(status("adr001-the-hat-is-pointed.md").startsWith("| Status | Draft |"));
    }

    @Test
    void aStatusTheSettingsNameWinsOverTheOneOfTheTool() throws IOException {
        Files.writeString(
                folder.resolve("arch-tool.yaml"),
                "adr:\n  records: pages/adr\n  in-review: Under review\n");
        run("add", "The hat is pointed");

        run("review");

        assertTrue(status("adr001-the-hat-is-pointed.md").startsWith("| Status | Under review |"));
    }

    @Test
    void editWithApproversWritesThemIntoTheRecordAndOpensNoEditor() throws IOException {
        run("add", "Archie mirrors her pages");
        out.reset();

        run(List.of("@Archie.Diagnome", "@Greta.Gnome"), "edit", "1");

        Path edited = record("adr001-archie-mirrors-her-pages.md");
        assertEquals(edited + "\n", printed());
        assertTrue(
                Files.readString(edited)
                        .contains("| Approved by | @Archie.Diagnome, @Greta.Gnome |"),
                Files.readString(edited));
        assertEquals(List.of(), opened);
    }

    private String printed() {
        return out.toString(StandardCharsets.UTF_8);
    }

    private Path record(String name) {
        return folder.resolve("pages/adr").resolve(name);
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

    @Test
    void theTemplateOfTheToolHasTheQualitiesAtAGlance() {
        String template = Adr.template();

        assertTrue(template.startsWith("# ADR<number>: <title>\n"), template);
        assertTrue(
                template.contains(
                        "| Usability | Simplicity | Reliability | Security | Evolvability | In total |"),
                template);
        assertTrue(template.contains("## Context"), template);
        assertTrue(template.contains("## Decision"), template);
        assertTrue(template.contains("## Consequences"), template);
    }

    @Test
    void addWritesTheTemplateWithItsNumberItsTitleAndTheDay() throws IOException {
        run("add", "Archie", "mirrors", "her", "pages");

        Path added = record("adr001-archie-mirrors-her-pages.md");
        assertEquals(added + "\n", printed());
        String written = Files.readString(added);
        assertTrue(written.startsWith("# ADR001: Archie mirrors her pages\n"), written);
        assertTrue(written.contains("| Date | 2026-12-12 |"), written);
        assertTrue(written.contains("| Status | Draft |"), written);
    }

    @Test
    void addAlwaysAppendsTheNumberAfterTheLast() throws IOException {
        Files.createDirectories(record(""));
        Files.writeString(record("adr003-the-third.md"), "# ADR003: The third\n");
        Files.writeString(record("adr012-an-older-one.md"), "# ADR012: An older one\n");

        run("add", "The hat is pointed");

        assertTrue(Files.isRegularFile(record("adr013-the-hat-is-pointed.md")), printed());
    }

    @Test
    void addWritesFromTheTemplateOfTheFolderWhenInitPutOneThere() throws IOException {
        Files.createDirectories(record(""));
        Files.writeString(record(Adr.TEMPLATE), "# <number> <title>, <date>\n");

        run("add", "Short");

        assertEquals("# 001 Short, 2026-12-12\n", Files.readString(record("adr001-short.md")));
    }

    @Test
    void theTemplateTheSettingsNameWinsAndOneThatIsNoFileIsRefused() throws IOException {
        Files.writeString(
                folder.resolve("arch-tool.yaml"),
                "adr:\n  records: pages/adr\n  template: mine.md\n");

        Refused refused = assertThrows(Refused.class, () -> run("add", "Short"));
        assertTrue(
                refused.getMessage().startsWith("arch-tool.yaml: adr.template: "),
                refused.getMessage());

        Files.writeString(folder.resolve("mine.md"), "mine <number>\n");
        run("add", "Short");
        assertEquals("mine 001\n", Files.readString(record("adr001-short.md")));
    }

    @Test
    void withoutSettingsTheRecordsAreInDocsAdr() throws IOException {
        Files.delete(folder.resolve("arch-tool.yaml"));

        run("add", "The hat is pointed");

        assertTrue(
                Files.isRegularFile(folder.resolve("docs/adr/adr001-the-hat-is-pointed.md")),
                printed());
    }

    @Test
    void listPrintsALinePerRecordByNumberWithStatusDateAndTitle() {
        run("add", "Archie mirrors her pages");
        run("add", "The hat is pointed");
        out.reset();

        run("list");

        assertEquals(
                "001\tDraft\t2026-12-12\tArchie mirrors her pages\n"
                        + "002\tDraft\t2026-12-12\tThe hat is pointed\n",
                printed());
    }

    @Test
    void editOpensTheRecordOfTheNumberAndRefusesANumberNoRecordHas() {
        run("add", "Archie mirrors her pages");

        run("edit", "1");

        assertEquals(List.of(record("adr001-archie-mirrors-her-pages.md")), opened);
        Refused refused = assertThrows(Refused.class, () -> run("edit", "7"));
        assertEquals("no record has the number 7", refused.getMessage());
    }
}
