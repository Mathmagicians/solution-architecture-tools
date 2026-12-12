package dk.mathmagicians.archtool.atlassian;

import dk.mathmagicians.archtool.Refused;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/// What the commands of `archie atlassian` share: each renders its files, names the subcommands it
/// does not do yet, and refuses the rest with its usage.
final class Atlassian {

    private static final String RENDER = "render";
    private static final String USAGE = "archie atlassian %s " + RENDER + " [--] <file>...";
    private static final String SUBCOMMAND = "archie atlassian %s %s";

    private Atlassian() {}

    static String usage(String command) {
        return USAGE.formatted(command);
    }

    /// Runs the subcommand the arguments name. The renderer is asked for once, when there is a file
    /// to render, and gives what a file is sent as.
    static void run(
            String command,
            List<String> notYet,
            Path folder,
            PrintStream out,
            String[] args,
            Supplier<Function<Path, String>> renderer) {
        if (args.length >= 2 && args[0].equals(RENDER)) {
            Function<Path, String> rendered = renderer.get();
            for (int i = 1; i < args.length; i++) {
                out.print(rendered.apply(folder.resolve(args[i])));
            }
        } else if (args.length >= 1 && notYet.contains(args[0])) {
            throw Refused.notYet(SUBCOMMAND.formatted(command, args[0]));
        } else {
            throw Refused.usage(usage(command));
        }
    }
}
