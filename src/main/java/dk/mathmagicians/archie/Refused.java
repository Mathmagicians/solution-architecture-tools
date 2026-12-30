package dk.mathmagicians.archie;

import java.util.Collection;

/// A command does not do what it was asked: the message says why, and the command ends with
/// [Archie#REFUSED].
public final class Refused extends RuntimeException {

    /// What is said of a file that is not written over.
    static final String IS_THERE = "%s is there, and stays as it is";

    static final String USAGE = "usage: %s";
    static final String NO_FILE = "%s is no file";
    static final String NOT_YET =
            "Archie is too busy digging an IT project out of a trench to have finished `%s`. It is"
                    + " on the roadmap.";
    private static final String IT_HAS = "; it has: %s";
    private static final String ENDED_WITH = "%s ended with %d";

    /// what a refusal says of a wait that was cut short
    public static final String INTERRUPTED = "interrupted";

    public Refused(String message) {
        super(message);
    }

    /// A refusal whose message is the format, filled in.
    public Refused(String format, Object... filled) {
        super(format.formatted(filled));
    }

    /// The refusal of a command that was not written as its usage says.
    public static Refused usage(String usage) {
        return new Refused(USAGE, usage);
    }

    /// The refusal of what was named as a file and is none.
    public static Refused noFile(Object named) {
        return new Refused(NO_FILE, named);
    }

    /// The refusal of a command the tool names and does not do yet.
    public static Refused notYet(String command) {
        return new Refused(NOT_YET, command);
    }

    /// The refusal of a program the tool started, which ended red.
    static Refused endedWith(String program, int code) {
        return new Refused(ENDED_WITH, program, code);
    }

    /// What ends a refusal of a name that is not there: the names that are, or nothing where none
    /// is.
    static String itHas(Collection<String> names) {
        return names.isEmpty() ? "" : IT_HAS.formatted(listed(names));
    }

    /// The names as a refusal lists them.
    public static String listed(Collection<String> names) {
        return String.join(Archie.BETWEEN, names);
    }
}
