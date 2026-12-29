package dk.mathmagicians.archie;

import dk.mathmagicians.archie.atlassian.FileFixtures;
import java.util.List;
import java.util.stream.Stream;

/// The lines a test types at the tool and the ones it reads from it, built from the words the code
/// names: a line of words, a flag with its value, what the tool says under its name, and names as a
/// sentence lists them.
final class CommandFixtures {

    /// How the usage lists a command, and how the help of a command with subcommands opens its own.
    private static final String IN_THE_USAGE = "  %s:  ";

    private static final String USAGE_OF = "%s %s <subcommand> [flags] [--] ";

    /// the version of a build: three numbers, and the mark of a build between two releases
    static final String A_VERSION = "\\d+\\.\\d+\\.\\d+(-SNAPSHOT)?";

    /// what a faked program answers
    static final String NOTHING = "";

    /// Words no command and no flag of the tool is, and a word a line has too many or too few of.
    static final String NO_COMMAND = "fly";

    static final String NOR_THIS_COMMAND = "atlassian";
    static final String NO_FLAG = "--fly";
    static final String A_WORD = "now";

    /// What a line names of a site: a version of a page, the file of a page, one whose name starts
    /// with a dash, two files where one is taken, and a file that is not there.
    static final String VERSION_12 = "12";

    static final String A_PAGE = "ladder.md";
    static final String WITH_A_DASH = "-" + A_PAGE;
    static final String ONE = "one.md";
    static final String TWO = "two.md";
    static final String MISSING = "no-such.txt";

    /// an issue as a file holds it: its file, its title, and its text
    static final String AN_ISSUE_FILE = "issue.md";

    static final String ITS_TITLE = "An issue";
    static final String ITS_TEXT = "Its text.";

    private CommandFixtures() {}

    /// How the usage lists the command.
    static String inTheUsage(String command) {
        return IN_THE_USAGE.formatted(command);
    }

    /// How the help of a command with subcommands opens its usage.
    static String usageOf(String command) {
        return USAGE_OF.formatted(Archie.NAME, command);
    }

    /// A line as it is typed: its words, a space between them.
    static String line(String... words) {
        return String.join(" ", words);
    }

    /// The words of a line, as a shell hands them to the tool.
    static String[] words(String line) {
        return line.split(" ");
    }

    /// A flag and its value as one word.
    static String valued(String flag, String value) {
        return flag + Archie.IS + value;
    }

    /// What the tool says on standard error, each message a line under its name.
    static String said(String... messages) {
        return lines(Stream.of(messages).map(Archie::said).toArray(String[]::new));
    }

    /// What a command prints, each line closed.
    static String lines(String... lines) {
        return String.join("\n", lines) + "\n";
    }

    /// The names as a sentence lists them.
    static String listed(String... names) {
        List<String> all = List.of(names);
        return String.join(Archie.BETWEEN, all.subList(0, all.size() - 1))
                + Archie.BEFORE_THE_LAST
                + all.getLast();
    }

    /// What a check asks a program: its version, by the flag the tool takes too.
    static String version(String program) {
        return line(program, Archie.VERSION);
    }

    /// What the tool says of a section that is off.
    static String off(String section) {
        return Settings.OFF.formatted(section);
    }

    /// What it says of a section a variable of the environment turns off.
    static String offInTheEnvironment(String section) {
        String line = Settings.LINE.formatted(Settings.line(section), false, Account.ENVIRONMENT);
        return Settings.OFF_HERE.formatted(section, line);
    }

    /// What it says of a setting without a value.
    static String noValue(String setting) {
        return Settings.NO_VALUE.formatted(Init.SETTINGS, setting);
    }

    /// What `archie adr` says of a record no folder has.
    static String noRecord(String number) {
        return Adr.NO_RECORD.formatted(number);
    }

    /// What `archie adr` says of the one folder of the tool's own records, which has no name.
    static String notNamed() {
        String shelf = SettingsFixtures.OF_THE_TOOL.value(Adr.RECORDS);
        return Adr.NOT_NAMED.formatted(shelf, Adr.RECORDS, Init.SETTINGS);
    }

    /// The line of the check of the records, with what git answers.
    static String adrIsOn(String answer) {
        return Adr.ON.formatted(answer);
    }

    /// The line of the check of the briefs, with what the program answers.
    static String answers(String program, String answer) {
        return Brief.ANSWERS.formatted(program, answer);
    }

    /// The Markdown of an issue: the line of its title, and its text.
    static String issue(String title, String text) {
        return FileFixtures.file(FileFixtures.title(title), "", text);
    }
}
