package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.Account;
import dk.mathmagicians.archie.Refused;
import dk.mathmagicians.archie.Settings;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;

/// The commands of `archie confluence`.
public final class Confluence {

    public static final String COMMAND = "confluence";

    public static final String HELP =
            """
            Mirror the pages of Confluence.

            USAGE
              archie confluence <subcommand> [flags] [--] [<file>...]

            SUBCOMMANDS
              render:   A page as Confluence gets it, nothing sent
              status:   What a push changes, a line per page, nothing written
              diff:     What a push changes in a page, as git shows a difference
              pull:     Each page edited in Confluence, into its file
              push:     The pages as the files; --force writes over an edit in Confluence

            FLAGS
              -h, --help   Show help for a command

            EXAMPLES
              $ archie confluence render -- adr/0001-we-mirror.md
              $ archie confluence status
            """;

    private static final String STATUS = "status";
    private static final String PUSH = "push";
    private static final String FORCE = "--force";
    private static final String PULL = "pull";
    private static final String DIFF = "diff";
    private static final List<String> SYNC = List.of(STATUS, DIFF, PULL, PUSH);
    private static final List<String> NOT_YET = List.of();
    private static final String SYNC_USAGE =
            "archie confluence status|diff|pull [--] [<file>]\n"
                    + "       archie confluence push [--force] [--] [<file>]";
    private static final String EDITED =
            "nothing is pushed: edited in Confluence since the last push\n  %s\n"
                    + "pull brings an edit into its file, and push --force writes over it";
    private static final String DRAWIO_MACRO = "confluence.drawio-macro";

    public static final String HOST = "host";

    private static final String ROOT_PAGE = "confluence.root-page";
    private static final String ANSWERS = "Confluence answers at %s: the pages hang under %s";
    private static final String DEFAULT_STATUS = "confluence.default-status";

    /// the account and its token, and the cloud id of the site, as `.archie` or the environment
    /// names them
    private static final String USER = "CONFLUENCE_USER";

    private static final String TOKEN = "CONFLUENCE_API_TOKEN";
    private static final String CLOUD_ID = "CONFLUENCE_CLOUD_ID";
    private static final String NO_ACCOUNT =
            "no account: %s and %s are named in .archie, beside archie.yaml or in your home"
                    + " folder, or in the environment; example/.archie.sample of the tool lists"
                    + " them, with the scopes the token needs";

    public static final String PAGES = "confluence.pages";
    public static final String PEOPLE = "confluence.people";
    private static final String JIRA_SERVER = "confluence.jira-server";
    public static final String MIRRORED_FILES = "confluence.mirrored-files";
    public static final String SIZES = "confluence.sizes";

    /// the people of the pages, where no setting names another file
    private static final String PEOPLE_OF_THE_PAGES = "people.tsv";

    private Confluence() {}

    /// Runs the command the arguments name, in the folder of `archie.yaml`.
    public static void run(Path folder, Account account, PrintStream out, String... args) {
        if (args.length >= 1 && SYNC.contains(args[0])) {
            Settings.of(folder, account).needs(COMMAND);
            boolean force = false;
            Path only = null;
            boolean files = false;
            for (String arg : List.of(args).subList(1, args.length)) {
                if (!files && arg.equals("--")) {
                    files = true;
                } else if (!files && arg.equals(FORCE) && args[0].equals(PUSH)) {
                    force = true;
                } else if (only == null && (files || !arg.startsWith("-"))) {
                    only = folder.resolve(arg);
                } else {
                    throw Refused.usage(SYNC_USAGE);
                }
            }
            Site site = site(folder, account);
            if (args[0].equals(STATUS)) {
                plan(folder, site, out, null, false).print(only);
                return;
            }
            if (!args[0].equals(PUSH)) {
                Settings settings = Settings.of(folder);
                Pull pull =
                        new Pull(
                                site,
                                settings.pathOr(
                                        PEOPLE, settings.path(PAGES).resolve(PEOPLE_OF_THE_PAGES)),
                                settings.value(HOST),
                                Storage.sizes(settings.byName(SIZES)));
                Plan plan = plan(folder, site, out, null, false);
                if (args[0].equals(PULL)) {
                    plan.pull(pull, only);
                } else {
                    plan.diff(pull, only);
                }
                return;
            }
            // a push is all or nothing, as one of git is: the plan is read first, and a page that
            // was edited in Confluence stops it before a page is written
            Plan read =
                    plan(
                            folder,
                            site,
                            new PrintStream(OutputStream.nullOutputStream()),
                            null,
                            force);
            read.print(only);
            if (!read.edited().isEmpty()) {
                throw new Refused(EDITED, String.join("\n  ", read.edited()));
            }
            Settings settings = Settings.of(folder);
            Push push =
                    new Push(
                            site,
                            Plan.MIRRORED + settings.value(PAGES),
                            settings.valueOr(DRAWIO_MACRO, ""));
            plan(folder, site, out, push, force).print(only);
            return;
        }
        Atlassian.run(COMMAND, NOT_YET, folder, out, args, () -> storage(folder)::render);
    }

    public static void check(Path folder, Account account, PrintStream out) {
        Settings settings = Settings.of(folder);
        // read before the account, so a site that is not named asks for no token
        String host = settings.value(HOST);
        String rootPage = settings.value(ROOT_PAGE);
        check(site(folder, account), host, rootPage, out);
    }

    static void check(Site site, String host, String rootPage, PrintStream out) {
        String title = Site.text(site.get(Plan.PAGE.formatted(rootPage)).path("title"));
        out.println(ANSWERS.formatted(host, title));
    }

    private static Plan plan(Path folder, Site site, PrintStream out, Push push, boolean force) {
        Settings settings = Settings.of(folder);
        return new Plan(
                site,
                storage(folder),
                settings.path(PAGES),
                settings.value(ROOT_PAGE),
                settings.value(DEFAULT_STATUS),
                out,
                push,
                force);
    }

    /// The site of the settings, asked with the account of `.archie` or of the environment.
    private static Site site(Path folder, Account account) {
        String user = account.valueOr(USER, null);
        String token = account.valueOr(TOKEN, null);
        if (user == null || token == null) {
            throw new Refused(NO_ACCOUNT, USER, TOKEN);
        }
        return Site.of(
                COMMAND,
                Settings.of(folder).value(HOST),
                user,
                token,
                account.valueOr(CLOUD_ID, null));
    }

    /// The file of the people, of the setting or beside the pages.
    static Path people(Path folder) {
        Settings settings = Settings.of(folder);
        return settings.pathOr(PEOPLE, settings.path(PAGES).resolve(PEOPLE_OF_THE_PAGES));
    }

    private static Storage storage(Path folder) {
        Settings settings = Settings.of(folder);
        Path pages = settings.path(PAGES);
        return new Storage(
                pages,
                settings.pathOr(PEOPLE, pages.resolve(PEOPLE_OF_THE_PAGES)),
                settings.valueOr(JIRA_SERVER, ""),
                settings.pathOr(MIRRORED_FILES, null),
                Storage.sizes(settings.byName(SIZES)));
    }
}
