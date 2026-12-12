package dk.mathmagicians.archtool.atlassian;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;

/// The commands of `archie atlassian jira`.
public final class Jira {

    public static final String COMMAND = "jira";
    public static final String USAGE = Atlassian.usage(COMMAND);

    private static final List<String> NOT_YET = List.of("status", "push");

    private Jira() {}

    /// Runs the command the arguments name, in the folder the tool is run in.
    public static void run(Path folder, PrintStream out, String... args) {
        Atlassian.run(COMMAND, NOT_YET, folder, out, args, () -> Wiki::render);
    }
}
