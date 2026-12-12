package dk.mathmagicians.archtool;

/// A command does not do what it was asked: the message says why, and the command ends with
/// [ArchTool#REFUSED].
public final class Refused extends RuntimeException {

    public Refused(String message) {
        super(message);
    }

    /// The refusal of a command the tool names and does not do yet.
    public static Refused notYet(String command) {
        return new Refused(
                "Archie is too busy digging an IT project out of a trench to have finished `"
                        + command
                        + "`. It is on the roadmap.");
    }
}
