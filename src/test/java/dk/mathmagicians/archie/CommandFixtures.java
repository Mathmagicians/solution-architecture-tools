package dk.mathmagicians.archie;

import dk.mathmagicians.archie.atlassian.FileFixtures;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/// The lines a test types at the tool and the ones it reads from it, built from the words the code
/// names: a line of words, a flag with its value, what the tool says under its name, and names as a
/// sentence lists them.
final class CommandFixtures {

    private CommandFixtures() {}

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
        String shelf = Settings.ofOrDefaults(Path.of("")).value(Adr.RECORDS);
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
