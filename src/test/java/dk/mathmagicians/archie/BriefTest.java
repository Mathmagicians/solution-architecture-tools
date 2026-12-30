package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.AdrFixtures.key;
import static dk.mathmagicians.archie.AdrFixtures.lines;
import static dk.mathmagicians.archie.AdrFixtures.ofTheTool;
import static dk.mathmagicians.archie.BriefFixtures.ANOTHER;
import static dk.mathmagicians.archie.BriefFixtures.ANSWERED;
import static dk.mathmagicians.archie.BriefFixtures.ANSWERED_WITH_MORE;
import static dk.mathmagicians.archie.BriefFixtures.A_PROMPT;
import static dk.mathmagicians.archie.BriefFixtures.A_VERSION;
import static dk.mathmagicians.archie.BriefFixtures.ENDED_RED;
import static dk.mathmagicians.archie.BriefFixtures.NOR_THIS_DETAIL;
import static dk.mathmagicians.archie.BriefFixtures.NO_DETAIL;
import static dk.mathmagicians.archie.BriefFixtures.NO_SIZE;
import static dk.mathmagicians.archie.BriefFixtures.NO_SUCH_PROGRAM;
import static dk.mathmagicians.archie.BriefFixtures.OF_THIS_REPOSITORY;
import static dk.mathmagicians.archie.BriefFixtures.THE_NAMED_BRIEF;
import static dk.mathmagicians.archie.BriefFixtures.WHAT_IS_BRIEFED;
import static dk.mathmagicians.archie.BriefFixtures.WORDS;
import static dk.mathmagicians.archie.BriefFixtures.opens;
import static dk.mathmagicians.archie.SettingsFixtures.NOWHERE;
import static dk.mathmagicians.archie.SettingsFixtures.OURS;
import static dk.mathmagicians.archie.SettingsFixtures.settings;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class BriefTest {

    @TempDir Path folder;

    private final Printed out = new Printed();
    private final List<List<String>> commands = new ArrayList<>();

    /// the code the program ends with
    private int ended = 0;

    private int program(List<String> command) {
        commands.add(command);
        return ended;
    }

    /// The settings with the briefs on, and what else the section says: a key and what it says.
    private void theBriefsAreOn(String... keysAndValues) throws IOException {
        Files.writeString(
                folder.resolve(Init.SETTINGS), settings().on(Brief.SECTION, keysAndValues).text());
    }

    private void theSkillOfTheFolderIs(String prompt) throws IOException {
        Path skill = folder.resolve(Brief.SKILL);
        Files.createDirectories(skill.getParent());
        Files.writeString(skill, prompt);
    }

    private void brief(String size, String detail, String... words) {
        Brief.run(folder, AccountTest.of(folder), this::program, size, detail, List.of(words));
    }

    private List<String> given() {
        assertEquals(1, commands.size(), commands.toString());
        return commands.get(0);
    }

    /// The prompt the program was given: the word after its flag.
    private String prompt() {
        List<String> given = given();
        return given.get(given.indexOf(Brief.PROMPT) + 1);
    }

    @Test
    void theProgramGetsThePromptAndWhatIsBriefedWithTheSizeAndTheDetailOfTheTool()
            throws IOException {
        theBriefsAreOn();

        brief(null, null, WORDS.toArray(String[]::new));

        String asked =
                Brief.ASKED.formatted(
                        ofTheTool(Brief.SIZE), ofTheTool(Brief.DETAIL), WHAT_IS_BRIEFED);
        assertEquals(
                List.of(ofTheTool(Brief.PROGRAM), Brief.PRINT, Brief.PROMPT, Brief.seed(), asked),
                given());
    }

    @Test
    void theOptionsWinOverTheSettingsAndTheSettingsOverTheTool() throws IOException {
        String size = Brief.SIZES.getLast();
        String detail = Brief.DETAILS.getFirst();
        String sizeAsked = Brief.SIZES.getFirst();
        String detailAsked = Brief.DETAILS.getLast();
        theBriefsAreOn(
                key(Brief.SIZE), size, key(Brief.DETAIL), detail, key(Brief.PROGRAM), ANOTHER);

        brief(null, null, WHAT_IS_BRIEFED);
        brief(sizeAsked, detailAsked, WHAT_IS_BRIEFED);

        assertEquals(ANOTHER, commands.getFirst().getFirst());
        assertEquals(
                Brief.ASKED.formatted(size, detail, WHAT_IS_BRIEFED),
                commands.getFirst().getLast());
        assertEquals(
                Brief.ASKED.formatted(sizeAsked, detailAsked, WHAT_IS_BRIEFED),
                commands.getLast().getLast());
    }

    @Test
    void thePromptIsTheSkillOfTheFolderBeforeTheOneOfTheTool() throws IOException {
        theBriefsAreOn();
        theSkillOfTheFolderIs(OURS);

        brief(null, null, WHAT_IS_BRIEFED);

        assertEquals(OURS, prompt());
    }

    @Test
    void thePromptIsTheFileTheSettingNamesBeforeTheSkillOfTheFolder() throws IOException {
        theBriefsAreOn(key(Brief.AI_PROMPT), A_PROMPT);
        theSkillOfTheFolderIs(OURS);
        Path file = folder.resolve(A_PROMPT);
        Files.createDirectories(file.getParent());
        Files.writeString(file, THE_NAMED_BRIEF);

        brief(null, null, WHAT_IS_BRIEFED);

        assertEquals(THE_NAMED_BRIEF, prompt());
    }

    @Test
    void aPromptTheSettingNamesThatIsNotThereIsRefusedWithTheSetting() throws IOException {
        theBriefsAreOn(key(Brief.AI_PROMPT), NOWHERE);

        Refused refused = assertThrows(Refused.class, () -> brief(null, null, WHAT_IS_BRIEFED));

        String noFile = Refused.noFile(folder.resolve(NOWHERE)).getMessage();
        assertEquals(
                Brief.NO_PROMPT.formatted(Init.SETTINGS, Brief.AI_PROMPT, noFile),
                refused.getMessage());
        assertEquals(List.of(), commands);
    }

    @Test
    void thePromptTheToolBringsIsTheSkillAndNamesNobody() {
        String seed = Brief.seed();

        assertTrue(seed.startsWith(opens(Brief.NAME)), seed.substring(0, 40));
        for (String named : OF_THIS_REPOSITORY) {
            assertFalse(seed.contains(named), named);
        }
    }

    @Test
    void aBriefOfASectionThatIsOffIsRefusedAndTheProgramIsNotCalled() {
        Refused refused = assertThrows(Refused.class, () -> brief(null, null, WHAT_IS_BRIEFED));

        assertEquals(
                Settings.ofOrDefaults(folder).off(Brief.SECTION).getMessage(),
                refused.getMessage());
        assertEquals(List.of(), commands);
    }

    static Stream<Arguments> aSizeOrADetailThatIsNone() {
        String size = ofTheTool(Brief.SIZE);
        String detail = ofTheTool(Brief.DETAIL);
        return Stream.of(
                Arguments.of(NO_SIZE, detail),
                Arguments.of(size, NO_DETAIL),
                Arguments.of(size, NOR_THIS_DETAIL));
    }

    @ParameterizedTest
    @MethodSource("aSizeOrADetailThatIsNone")
    void aSizeOrADetailThatIsNoneIsRefusedWithTheUsage(String size, String detail)
            throws IOException {
        theBriefsAreOn();

        Refused refused = assertThrows(Refused.class, () -> brief(size, detail, WHAT_IS_BRIEFED));

        assertEquals(Refused.usage(Brief.USAGE).getMessage(), refused.getMessage());
        assertEquals(List.of(), commands);
    }

    @Test
    void withoutWhatIsBriefedTheUsageIsTheRefusal() throws IOException {
        theBriefsAreOn();

        Refused refused = assertThrows(Refused.class, () -> brief(null, null));

        assertEquals(Refused.usage(Brief.USAGE).getMessage(), refused.getMessage());
    }

    @Test
    void aProgramThatEndsRedIsRefusedWithItsCode() throws IOException {
        theBriefsAreOn();
        ended = ENDED_RED;

        Refused refused = assertThrows(Refused.class, () -> brief(null, null, WHAT_IS_BRIEFED));

        assertEquals(
                Refused.endedWith(ofTheTool(Brief.PROGRAM), ended).getMessage(),
                refused.getMessage());
    }

    @Test
    void aProgramThatIsNotOnTheMachineIsRefusedWithTheSettingThatNamesIt() throws IOException {
        theBriefsAreOn(key(Brief.PROGRAM), NO_SUCH_PROGRAM);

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
                                        List.of(WHAT_IS_BRIEFED)));

        assertEquals(Brief.notThere(NO_SUCH_PROGRAM).getMessage(), refused.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {ANSWERED, ANSWERED_WITH_MORE})
    void checkSaysTheVersionTheProgramAnswersWith(String answered) throws IOException {
        theBriefsAreOn();
        String program = ofTheTool(Brief.PROGRAM);
        List<String> asked = new ArrayList<>();

        Brief.check(
                folder,
                command -> {
                    asked.addAll(command);
                    return new Slidev.Docker.Answer(0, answered);
                },
                out.stream());

        assertEquals(List.of(program, Archie.VERSION), asked);
        assertEquals(lines(Brief.ANSWERS.formatted(program, A_VERSION)), out.portable());
    }
}
