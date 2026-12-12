package dk.mathmagicians.archtool.atlassian;

import dk.mathmagicians.archtool.Refused;
import dk.mathmagicians.archtool.Settings;
import java.io.PrintStream;
import java.nio.file.Path;

/// The commands of `arch-tool atlassian confluence`.
public final class Confluence {

    public static final String USAGE = "arch-tool atlassian confluence render [--] <file>...";

    private Confluence() {}

    /// Runs the command the arguments name, in the folder of `arch-tool.yaml`.
    public static void run(Path folder, PrintStream out, String... args) {
        if (args.length >= 2 && args[0].equals("render")) {
            Storage storage = storage(folder);
            for (int i = 1; i < args.length; i++) {
                out.print(storage.render(folder.resolve(args[i])));
            }
        } else if (args.length >= 1 && args[0].matches("status|pull|push")) {
            throw Refused.notYet("arch-tool atlassian confluence " + args[0]);
        } else {
            throw new Refused("usage: " + USAGE);
        }
    }

    private static Storage storage(Path folder) {
        Settings settings = Settings.of(folder);
        Path pages = settings.path("confluence.pages");
        return new Storage(
                pages,
                settings.pathOr("confluence.people", pages.resolve("people.tsv")),
                settings.valueOr("confluence.jira-server", ""),
                settings.pathOr("confluence.mirrored-files", null));
    }
}
