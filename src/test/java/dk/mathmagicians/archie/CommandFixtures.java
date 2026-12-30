package dk.mathmagicians.archie;

import dk.mathmagicians.archie.atlassian.FileFixtures;
import java.util.List;
import java.util.stream.Stream;

/// The lines a test types at the tool and the ones it reads from it, built from the words the code
/// names: a line of words, a flag with its value, what the tool says under its name, and names as a
/// sentence lists them.
final class CommandFixtures {

    /// How the usage lists a command.
    private static final String IN_THE_USAGE = "  %s:  ";

    /// the version of a build: three numbers, and the mark of a build between two releases
    static final String A_VERSION = "\\d+\\.\\d+\\.\\d+(-SNAPSHOT)?";

    /// what ends a line the tool prints, as a pattern reads it
    static final String A_LINE_BREAK = "\\R";

    /// The headings the help of a command has its usage between, which the code spells in its text,
    /// and what a line of the usage says of its form, after three spaces.
    private static final String USAGE = "USAGE";

    private static final String COMMANDS = "COMMANDS";
    static final String SAID_OF_A_FORM = "(?<= {3})\\S";

    /// What the help of the decks says, which the code spells in its text: what the decks need, and
    /// the form that plays one.
    static final String NEEDS_DOCKER = "you need Docker installed";

    static final String PLAYS_A_DECK = "up <deck>:";

    /// what a faked program answers, and a name that is nothing but a space
    static final String NOTHING = "";

    static final String A_SPACE = " ";

    /// what a repository has git ignore already, as a file that is not closed, and as one that is
    static final String IGNORED = "build/";

    // a constant, since the annotation of a test takes it
    static final String IGNORED_AND_CLOSED = IGNORED + FileFixtures.LINE_BREAK;

    /// the word of ours a comment in a file of settings holds
    static final String OURS = "ours";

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

    /// How the tool opens the usage it answers a line of a command with.
    static String theUsageOf(String command) {
        return goingOn(Archie.said(Refused.USAGE.formatted(line(Archie.NAME, command))));
    }

    /// The forms of a command a text lists, a line each: the usage the tool answered with, or the
    /// help of the command, whose examples open with another sign.
    static List<String> theFormsOf(String command, String text) {
        String answered = Archie.said(Refused.USAGE.formatted(NOTHING));
        String opens = goingOn(line(Archie.NAME, command));
        return text.lines()
                .map(line -> line.strip().replace(answered, NOTHING))
                .filter(line -> line.startsWith(opens))
                .toList();
    }

    /// The usage of a help: from its heading to the heading of the commands.
    static String theUsageIn(String help) {
        return help.substring(help.indexOf(USAGE), help.indexOf(COMMANDS));
    }

    /// A line as it is typed: its words, a space between them.
    static String line(String... words) {
        return String.join(A_SPACE, words);
    }

    /// A word as it is typed with a space before and after it.
    static String spaced(String word) {
        return A_SPACE + word + A_SPACE;
    }

    /// How a line starts that goes on with more words.
    static String goingOn(String line) {
        return line + A_SPACE;
    }

    /// The text of a file, and what is added to it on the line after.
    static String under(String text, String added) {
        return text + FileFixtures.LINE_BREAK + added;
    }

    /// The words of a line, as a shell hands them to the tool.
    static String[] words(String line) {
        return line.split(A_SPACE);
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
        return FileFixtures.file((Object[]) lines);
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
