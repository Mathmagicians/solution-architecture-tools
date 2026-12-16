package dk.mathmagicians.archie;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/// The program gets no token from the tool: it answers on the login of the person who runs it.
final class Brief {

    static final String HELP =
            """
            Ask for an architecture brief of what you name: what is, what could be, which of two,
            or how it is built. The brief is asked of claude, the command line of Claude Code, in
            this folder, and what claude prints is what archie prints. The prompt is the skill
            .claude/skills/archie-brief/SKILL.md of this repository, which archie init brief
            writes, to change as your own.

            USAGE
              archie brief [flags] [--] <what is briefed>...

            FLAGS
              -s, --size <size>       How much the brief says: xs, a tweet, s, m, l, xl, or xxl,
                                      an explainer. Without it, the setting brief.size
              -d, --detail <detail>   How deep the brief goes: from 1, the model, to 5, the library
                                      underneath. Without it, the setting brief.detail
              -h, --help              Show help for a command

            EXAMPLES
              $ archie brief how a page is pushed
              $ archie brief -s xs -d 4 which class refuses a page edited in Confluence
              $ archie brief --size l the pipeline, from a merge to the release > brief.md
            """;

    static final String SECTION = "brief";

    /// where Claude Code looks for a skill of a repository, by its name
    private static final String SKILL_OF = ".claude/skills/%s/SKILL.md";

    /// the build packs a skill of this repository under this name
    private static final String PACKED = "%s.md";

    private static final String NAME = "archie-brief";
    static final String SKILL = skill(NAME);
    private static final String SEED = packed(NAME);

    static final String PROGRAM = "brief.program";

    static final String AI_PROMPT = "brief.ai-prompt";
    private static final String SIZE = "brief.size";
    private static final String DETAIL = "brief.detail";

    private static final List<String> SIZES = List.of("xs", "s", "m", "l", "xl", "xxl");
    private static final List<String> DETAILS = List.of("1", "2", "3", "4", "5");

    private static final String USAGE =
            "archie brief [-s|--size xs|s|m|l|xl|xxl] [-d|--detail 1|2|3|4|5] [--]"
                    + " <what is briefed>...";

    /// flags of claude: with -p it prints its answer and ends, and --append-system-prompt adds the
    /// prompt after the one claude brings
    private static final String PRINT = "-p";

    private static final String PROMPT = "--append-system-prompt";
    private static final String VERSION = "--version";

    /// the form the skill documents under Called as
    private static final String ASKED = "archie-brief --size %s --detail %s %s";

    private static final String ANSWERS = "%s answers: %s";
    private static final String NO_PROMPT = "%s: %s: %s";
    private static final String NOT_THERE =
            "%1$s is not on this machine, and archie brief asks it for the brief: the setting "
                    + PROGRAM
                    + " names another, and archie init brief --off turns the briefs off";

    interface Program {
        /// Answers the code the command ended with.
        int run(List<String> command);
    }

    private Brief() {}

    /// A null `size` or `detail` takes the setting.
    static void run(
            Path folder,
            Account account,
            Program program,
            String size,
            String detail,
            List<String> words) {
        Settings settings = Settings.ofOrDefaults(folder, account);
        settings.needs(SECTION);
        String sized = size != null ? size : settings.value(SIZE);
        String detailed = detail != null ? detail : settings.value(DETAIL);
        if (words.isEmpty() || !SIZES.contains(sized) || !DETAILS.contains(detailed)) {
            throw Refused.usage(USAGE);
        }
        String named = settings.value(PROGRAM);
        int code =
                program.run(
                        List.of(
                                named,
                                PRINT,
                                PROMPT,
                                prompt(folder, settings),
                                ASKED.formatted(sized, detailed, String.join(" ", words))));
        if (code != 0) {
            throw Refused.endedWith(named, code);
        }
    }

    static void check(Path folder, Slidev.Docker machine, PrintStream out) {
        String named = Settings.ofOrDefaults(folder).value(PROGRAM);
        Slidev.Docker.Answer answer = machine.run(List.of(named, VERSION));
        if (answer.code() != 0) {
            throw Refused.endedWith(named, answer.code());
        }
        out.println(ANSWERS.formatted(named, answer.printed().lines().findFirst().orElse("")));
    }

    static Refused notThere(String program) {
        return new Refused(NOT_THERE, program);
    }

    /// What the program answers to a question, asked with a prompt of its own, as a brief is: the
    /// first line it prints.
    static String answer(
            Path folder,
            Account account,
            Slidev.Docker machine,
            String setting,
            String skill,
            String seed,
            String question) {
        Settings settings = Settings.ofOrDefaults(folder, account);
        settings.needs(SECTION);
        String named = settings.value(PROGRAM);
        Slidev.Docker.Answer answer =
                machine.run(
                        List.of(
                                named,
                                PRINT,
                                PROMPT,
                                prompt(folder, settings, setting, skill, seed),
                                question));
        if (answer.code() != 0) {
            throw Refused.endedWith(named, answer.code());
        }
        return answer.printed().lines().filter(line -> !line.isBlank()).findFirst().orElse("");
    }

    private static String prompt(Path folder, Settings settings) {
        return prompt(folder, settings, AI_PROMPT, SKILL, SEED);
    }

    /// The file the setting names, else the skill of the folder, else the one the tool brings.
    private static String prompt(
            Path folder, Settings settings, String setting, String skill, String seed) {
        Path named = settings.pathOr(setting, null);
        if (named != null && !Files.isRegularFile(named)) {
            throw new Refused(
                    NO_PROMPT, Init.SETTINGS, setting, Refused.noFile(named).getMessage());
        }
        Path own = named != null ? named : folder.resolve(skill);
        if (!Files.isRegularFile(own)) {
            return seed(seed);
        }
        try {
            return Files.readString(own, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static String seed() {
        return seed(SEED);
    }

    static String skill(String name) {
        return SKILL_OF.formatted(name);
    }

    static String packed(String name) {
        return PACKED.formatted(name);
    }

    /// A prompt the tool brings, by the name the build packs it under.
    static String seed(String name) {
        try (InputStream seed = Archie.resource(name)) {
            return new String(seed.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
