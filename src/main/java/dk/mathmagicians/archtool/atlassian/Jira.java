package dk.mathmagicians.archtool.atlassian;

import dk.mathmagicians.archtool.Refused;
import java.io.PrintStream;
import java.nio.file.Path;

/// The commands of `arch-tool atlassian jira`.
public final class Jira {

    public static final String USAGE = "arch-tool atlassian jira render [--] <file>...";

    private Jira() {}

    /// Runs the command the arguments name, in the folder the tool is run in.
    public static void run(Path folder, PrintStream out, String... args) {
        if (args.length >= 2 && args[0].equals("render")) {
            for (int i = 1; i < args.length; i++) {
                out.print(Wiki.render(folder.resolve(args[i])));
            }
        } else if (args.length >= 1 && args[0].matches("status|push")) {
            throw Refused.notYet("arch-tool atlassian jira " + args[0]);
        } else {
            throw new Refused("usage: " + USAGE);
        }
    }
}
