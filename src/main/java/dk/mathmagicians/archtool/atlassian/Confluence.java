package dk.mathmagicians.archtool.atlassian;

import dk.mathmagicians.archtool.Settings;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;

/// The commands of `archie atlassian confluence`.
public final class Confluence {

    public static final String COMMAND = "confluence";
    public static final String USAGE = Atlassian.usage(COMMAND);

    private static final List<String> NOT_YET = List.of("status", "pull", "push");

    private static final String PAGES = "confluence.pages";
    private static final String PEOPLE = "confluence.people";
    private static final String JIRA_SERVER = "confluence.jira-server";
    private static final String MIRRORED_FILES = "confluence.mirrored-files";

    /// the people of the pages, where no setting names another file
    private static final String PEOPLE_OF_THE_PAGES = "people.tsv";

    private Confluence() {}

    /// Runs the command the arguments name, in the folder of `archie.yaml`.
    public static void run(Path folder, PrintStream out, String... args) {
        Atlassian.run(COMMAND, NOT_YET, folder, out, args, () -> storage(folder)::render);
    }

    private static Storage storage(Path folder) {
        Settings settings = Settings.of(folder);
        Path pages = settings.path(PAGES);
        return new Storage(
                pages,
                settings.pathOr(PEOPLE, pages.resolve(PEOPLE_OF_THE_PAGES)),
                settings.valueOr(JIRA_SERVER, ""),
                settings.pathOr(MIRRORED_FILES, null));
    }
}
