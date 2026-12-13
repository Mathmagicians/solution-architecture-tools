package dk.mathmagicians.archie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class BriefTest {

    private static final String SETTINGS = "archie.yaml";
    private static final String ON = "brief:\n  enabled: true\n";
    private static final String SKILL = ".claude/skills/archie-brief/SKILL.md";
    private static final String ASKED = "the pages of Confluence";

    @TempDir Path folder;

    private final Printed out = new Printed();
    private final List<List<String>> commands = new ArrayList<>();

    /// the code the program ends with
    private int ended = 0;

    private int program(List<String> command) {
        commands.add(command);
        return ended;
    }

    private void settings(String yaml) throws IOException {
        Files.writeString(folder.resolve(SETTINGS), yaml);
    }

    private void brief(String size, String detail, String... words) {
        Brief.run(folder, AccountTest.of(folder), this::program, size, detail, List.of(words));
    }

    private List<String> given() {
        assertEquals(1, commands.size(), commands.toString());
        return commands.get(0);
    }

    @Test
    void theProgramGetsThePromptAndWhatIsBriefedWithTheSizeAndTheDetailOfTheTool()
            throws IOException {
        settings(ON);

        brief(null, null, "the pages", "of Confluence");

        assertEquals(
                List.of(
                        "claude",
                        "-p",
                        "--append-system-prompt",
                        Brief.seed(),
                        "archie-brief --size s --detail 2 " + ASKED),
                given());
    }

    @Test
    void theOptionsWinOverTheSettingsAndTheSettingsOverTheTool() throws IOException {
        settings(ON + "  size: l\n  detail: 4\n  program: another\n");

        brief(null, null, ASKED);
        brief("xs", "5", ASKED);

        assertEquals("another", commands.get(0).get(0));
        assertEquals("archie-brief --size l --detail 4 " + ASKED, commands.get(0).get(4));
        assertEquals("archie-brief --size xs --detail 5 " + ASKED, commands.get(1).get(4));
    }

    @Test
    void thePromptIsTheSkillOfTheFolderBeforeTheOneOfTheTool() throws IOException {
        settings(ON);
        Files.createDirectories(folder.resolve(SKILL).getParent());
        Files.writeString(folder.resolve(SKILL), "our own brief\n");

        brief(null, null, ASKED);

        assertEquals("our own brief\n", given().get(3));
    }

    @Test
    void thePromptIsTheFileTheSettingNamesBeforeTheSkillOfTheFolder() throws IOException {
        settings(ON + "  ai-prompt: docs/brief.md\n");
        Files.createDirectories(folder.resolve(SKILL).getParent());
        Files.writeString(folder.resolve(SKILL), "our own brief\n");
        Files.createDirectories(folder.resolve("docs"));
        Files.writeString(folder.resolve("docs/brief.md"), "the named brief\n");

        brief(null, null, ASKED);

        assertEquals("the named brief\n", given().get(3));
    }

    @Test
    void aPromptTheSettingNamesThatIsNotThereIsRefusedWithTheSetting() throws IOException {
        settings(ON + "  ai-prompt: nowhere.md\n");

        Refused refused = assertThrows(Refused.class, () -> brief(null, null, ASKED));

        assertTrue(
                refused.getMessage().startsWith(SETTINGS + ": brief.ai-prompt: "),
                refused.getMessage());
        assertEquals(List.of(), commands);
    }

    @Test
    void thePromptTheToolBringsIsTheSkillAndNamesNobody() {
        String seed = Brief.seed();

        assertTrue(seed.startsWith("---\nname: archie-brief\n"), seed.substring(0, 40));
        assertFalse(seed.contains("themathmagician"));
        assertFalse(seed.contains("CLAUDE.md"));
    }

    @Test
    void aBriefOfASectionThatIsOffIsRefusedAndTheProgramIsNotCalled() {
        Refused refused = assertThrows(Refused.class, () -> brief(null, null, ASKED));

        assertEquals("brief is off: archie init brief turns it on", refused.getMessage());
        assertEquals(List.of(), commands);
    }

    @ParameterizedTest
    @CsvSource({"huge,2", "s,6", "s,deep"})
    void aSizeOrADetailThatIsNoneIsRefusedWithTheUsage(String size, String detail)
            throws IOException {
        settings(ON);

        Refused refused = assertThrows(Refused.class, () -> brief(size, detail, ASKED));

        assertTrue(refused.getMessage().startsWith("usage: archie brief "), refused.getMessage());
        assertEquals(List.of(), commands);
    }

    @Test
    void withoutWhatIsBriefedTheUsageIsTheRefusal() throws IOException {
        settings(ON);

        Refused refused = assertThrows(Refused.class, () -> brief(null, null));

        assertTrue(refused.getMessage().startsWith("usage: archie brief "), refused.getMessage());
    }

    @Test
    void aProgramThatEndsRedIsRefusedWithItsCode() throws IOException {
        settings(ON);
        ended = 3;

        Refused refused = assertThrows(Refused.class, () -> brief(null, null, ASKED));

        assertEquals("claude ended with 3", refused.getMessage());
    }

    @Test
    void aProgramThatIsNotOnTheMachineIsRefusedWithTheSettingThatNamesIt() throws IOException {
        settings(ON + "  program: archie-has-no-such-program\n");

        Refused refused =
                assertThrows(
                        Refused.class,
                        () ->
                                Brief.run(
                                        folder,
                                        AccountTest.of(folder),
                                        Archie::atTheTerminal,
                                        null,
                                        null,
                                        List.of(ASKED)));

        assertTrue(
                refused.getMessage().startsWith("archie-has-no-such-program is not on this"),
                refused.getMessage());
        assertTrue(refused.getMessage().contains("brief.program"), refused.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"2.1.0 (Claude Code)\n", "2.1.0 (Claude Code)\nand a second line\n"})
    void checkSaysTheVersionTheProgramAnswersWith(String answered) throws IOException {
        settings(ON);
        List<String> asked = new ArrayList<>();

        Brief.check(
                folder,
                command -> {
                    asked.addAll(command);
                    return new Slidev.Docker.Answer(0, answered);
                },
                out.stream());

        assertEquals(List.of("claude", "--version"), asked);
        assertEquals("claude answers: 2.1.0 (Claude Code)\n", out.portable());
    }
}
