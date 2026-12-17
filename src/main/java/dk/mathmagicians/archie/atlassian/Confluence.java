package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.Account;
import dk.mathmagicians.archie.Refused;
import dk.mathmagicians.archie.Settings;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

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
                  --pages <name>    The one set of pages status, diff, or pull works on
                  --read-children   With status: the tree Confluence has under your pages, and
                                    the sign ? on a page no file names. Nothing is written
              -h, --help            Show help for a command

            EXAMPLES
              $ archie confluence render -- adr/0001-we-mirror.md
              $ archie confluence status
            """;

    /// its subcommands, as they are typed
    public static final String RENDER = Atlassian.RENDER;

    public static final String STATUS = "status";
    public static final String PUSH = "push";
    public static final String PULL = "pull";
    public static final String DIFF = "diff";
    private static final List<String> SYNC = List.of(STATUS, DIFF, PULL, PUSH);
    private static final List<String> NOT_YET = List.of();
    private static final String SYNC_USAGE =
            "archie confluence status|diff|pull [--pages <name> | [--] <file>]\n"
                    + "       archie confluence status --read-children [--pages <name> | [--] <file>]\n"
                    + "       archie confluence push [--force] [--] [<file>]";
    private static final String EDITED =
            "nothing is pushed: edited in Confluence since the last push\n  %s\n"
                    + "pull brings an edit into its file, and push --force writes over it";
    public static final String DRAWIO_MACRO = "confluence.drawio-macro";

    public static final String HOST = "atlassian-host";

    public static final String ROOT_PAGE = "confluence.root-page";
    private static final String ANSWERS = "Confluence answers at %s: the pages hang under %s";
    public static final String DEFAULT_STATUS = "confluence.default-status";

    /// the account and its token, and the cloud id of the site, as `.archie` or the environment
    /// names them
    public static final String USER = "CONFLUENCE_USER";

    public static final String TOKEN = "CONFLUENCE_API_TOKEN";
    private static final String CLOUD_ID = "CONFLUENCE_CLOUD_ID";

    /// what a command of a site says without an account: the names of its user and of its token
    public static final String NO_ACCOUNT = Atlassian.NO_ACCOUNT;

    public static final String PAGES = "confluence.pages";
    public static final String PEOPLE = "confluence.people";
    public static final String JIRA_SERVER = "confluence.jira-server";
    public static final String MIRRORED_FILES = "confluence.mirrored-files";
    public static final String SIZES = "confluence.sizes";

    /// the flag that names one set of pages, for a command that takes every set without it
    public static final String PAGES_FLAG = "--pages";

    /// the flag of a status that lists the tree Confluence has, with the pages no file names
    public static final String CHILDREN_FLAG = "--read-children";

    /// the line the lines of a set stand under, where the pages are sets
    static final String HEADING = "%s:";

    static final String ITS_OWN_PAGE = "%s is the page of one folder: each set of %s names its own";
    static final String NO_SET = "no set of pages is named %s: %s names %s";
    static final String NOT_NAMED =
            "the pages are one folder, %s, which has no name: %s takes the name of a set of %s";
    static final String IN_NO_SET = "%s is in no folder of %s";

    /// A set of pages: the tree of its folder, under its page of Confluence. Its name is the one
    /// `archie.yaml` gives it, none where `confluence.pages` names one folder, and `written` its
    /// folder as the file writes it.
    record Tree(String name, String written, Path folder, String page) {}

    private Confluence() {}

    /// Runs the command the arguments name, in the folder of `archie.yaml`. The arguments are the
    /// words of the line, its flags read: a push is forced where the line said `--force`, and one
    /// set of pages is named where it said `--pages`.
    public static void run(
            Path folder,
            Account account,
            PrintStream out,
            boolean force,
            boolean children,
            String named,
            String... args) {
        if (args.length >= 1 && SYNC.contains(args[0])) {
            Settings.of(folder, account).needs(COMMAND);
            // one file, only a push is forced, and a set is named in place of a file, for what
            // writes nothing in Confluence
            boolean pushed = args[0].equals(PUSH);
            if (args.length > 2
                    || children && !args[0].equals(STATUS)
                    || force && !pushed
                    || named != null && (pushed || args.length == 2)) {
                throw Refused.usage(SYNC_USAGE);
            }
            sync(folder, site(folder, account), out, force, children, named, args);
            return;
        }
        if (named != null || children) {
            throw Refused.usage(SYNC_USAGE);
        }
        Atlassian.run(COMMAND, NOT_YET, folder, out, args, () -> renderer(folder));
    }

    /// The sets of pages a command works on, in the order of `archie.yaml`: every set, or the one
    /// the line names.
    static List<Tree> trees(Settings settings, String named) {
        List<Tree> trees = trees(settings);
        if (named == null) {
            return trees;
        }
        if (trees.get(0).name() == null) {
            throw new Refused(NOT_NAMED, trees.get(0).written(), PAGES_FLAG, PAGES);
        }
        return trees.stream()
                .filter(tree -> tree.name().equals(named))
                .findFirst()
                .map(List::of)
                .orElseThrow(
                        () ->
                                new Refused(
                                        NO_SET,
                                        named,
                                        PAGES,
                                        trees.stream()
                                                .map(Tree::name)
                                                .collect(Collectors.joining(Issues.AND))));
    }

    /// The sets of pages of `archie.yaml`: the one folder under `confluence.root-page`, or the sets
    /// `confluence.pages` names, each with its folder and its page.
    private static List<Tree> trees(Settings settings) {
        Map<String, Path> sets = settings.named(PAGES);
        if (sets.isEmpty()) {
            return List.of(
                    new Tree(
                            null,
                            settings.value(PAGES),
                            settings.path(PAGES),
                            settings.value(ROOT_PAGE)));
        }
        Iterator<String> pages = rootPages(settings).iterator();
        List<Tree> trees = new ArrayList<>();
        sets.forEach(
                (name, folder) ->
                        trees.add(
                                new Tree(
                                        name,
                                        settings.value(Settings.own(PAGES, name, Settings.FOLDER)),
                                        folder,
                                        pages.next())));
        return trees;
    }

    /// The page each set of pages hangs under, in the order of `archie.yaml`. A set names its own,
    /// so the page of one folder says nothing beside the sets, and is refused there.
    static List<String> rootPages(Settings settings) {
        Set<String> sets = settings.named(PAGES).keySet();
        if (sets.isEmpty()) {
            return List.of(settings.value(ROOT_PAGE));
        }
        if (settings.valueOr(ROOT_PAGE, null) != null) {
            throw new Refused(ITS_OWN_PAGE, ROOT_PAGE, PAGES);
        }
        return sets.stream()
                .map(name -> settings.value(Settings.own(PAGES, name, ROOT_PAGE)))
                .toList();
    }

    /// What a command of the sync does on the site: the plan of each set, printed, pulled, or
    /// pushed. A file is of the set whose folder holds it.
    static void sync(
            Path folder,
            Site site,
            PrintStream out,
            boolean force,
            boolean children,
            String named,
            String... args) {
        Settings settings = Settings.of(folder);
        Path only = args.length == 2 ? folder.resolve(args[1]) : null;
        List<Tree> trees =
                only == null
                        ? trees(settings, named)
                        : List.of(holding(trees(settings, null), only));
        if (children) {
            for (Tree tree : trees) {
                heading(tree, out);
                plan(folder, tree, site, out, null, false).tree(only);
            }
            return;
        }
        if (args[0].equals(PUSH)) {
            push(folder, site, out, force, trees, only);
            return;
        }
        Pull pull =
                args[0].equals(STATUS)
                        ? null
                        : new Pull(
                                site,
                                people(folder),
                                settings.value(HOST),
                                Storage.sizes(settings.byName(SIZES)));
        for (Tree tree : trees) {
            heading(tree, out);
            Plan plan = plan(folder, tree, site, out, null, false);
            if (args[0].equals(STATUS)) {
                plan.print(only);
            } else if (args[0].equals(PULL)) {
                plan.pull(pull, only);
            } else {
                plan.diff(pull, only);
            }
        }
    }

    /// A push is all or nothing, as one of git is: the plan of every set is read first, and a page
    /// that was edited in Confluence stops it before a page is written.
    private static void push(
            Path folder, Site site, PrintStream out, boolean force, List<Tree> trees, Path only) {
        PrintStream nowhere = new PrintStream(OutputStream.nullOutputStream());
        List<String> edited = new ArrayList<>();
        for (Tree tree : trees) {
            Plan read = plan(folder, tree, site, nowhere, null, force);
            read.print(only);
            edited.addAll(read.edited());
        }
        if (!edited.isEmpty()) {
            throw new Refused(EDITED, String.join("\n  ", edited));
        }
        String drawio = Settings.of(folder).valueOr(DRAWIO_MACRO, "");
        for (Tree tree : trees) {
            heading(tree, out);
            Push push = new Push(site, Plan.MIRRORED + tree.written(), drawio);
            plan(folder, tree, site, out, push, force).print(only);
        }
    }

    /// The name of a set, printed before its lines: two sets may each have a page of one title.
    private static void heading(Tree tree, PrintStream out) {
        if (tree.name() != null) {
            out.println(HEADING.formatted(tree.name()));
        }
    }

    /// The set whose folder holds the file. One folder without a name takes every file: its plan
    /// refuses the one that is no page of it.
    private static Tree holding(List<Tree> trees, Path file) {
        if (trees.get(0).name() == null) {
            return trees.get(0);
        }
        return trees.stream()
                .filter(tree -> holds(tree.folder(), file))
                .findFirst()
                .orElseThrow(() -> new Refused(IN_NO_SET, file, PAGES));
    }

    private static boolean holds(Path folder, Path file) {
        return file.toAbsolutePath().normalize().startsWith(folder.toAbsolutePath().normalize());
    }

    public static void check(Path folder, Account account, PrintStream out) {
        Settings settings = Settings.of(folder);
        // read before the account, so a site that is not named asks for no token
        String host = settings.value(HOST);
        List<String> rootPages = rootPages(settings);
        Site site = site(folder, account);
        rootPages.forEach(rootPage -> check(site, host, rootPage, out));
    }

    static void check(Site site, String host, String rootPage, PrintStream out) {
        String title = Site.text(site.get(Plan.PAGE.formatted(rootPage)).path("title"));
        out.println(ANSWERS.formatted(host, title));
    }

    private static Plan plan(
            Path folder, Tree tree, Site site, PrintStream out, Push push, boolean force) {
        return new Plan(
                site,
                storage(folder, tree.folder()),
                tree.folder(),
                tree.page(),
                Settings.of(folder).value(DEFAULT_STATUS),
                out,
                push,
                force);
    }

    private static Site site(Path folder, Account account) {
        return Atlassian.site(COMMAND, folder, account, List.of(USER), TOKEN, CLOUD_ID);
    }

    /// The folders of the pages, in the order of `archie.yaml`, read without the page of a set: a
    /// render needs none.
    private static List<Path> folders(Settings settings) {
        Map<String, Path> sets = settings.named(PAGES);
        return sets.isEmpty() ? List.of(settings.path(PAGES)) : List.copyOf(sets.values());
    }

    /// The file of the people, of the setting or beside the pages: where the pages are sets, in the
    /// folder of the first.
    static Path people(Path folder) {
        Settings settings = Settings.of(folder);
        return settings.pathOr(PEOPLE, folders(settings).get(0).resolve(People.FILE));
    }

    /// What renders a file: with the names and the images of the set whose folder holds it.
    private static Function<Path, String> renderer(Path folder) {
        Settings settings = Settings.of(folder);
        List<Path> folders = folders(settings);
        if (settings.named(PAGES).isEmpty()) {
            return storage(folder, folders.get(0))::render;
        }
        return file ->
                storage(
                                folder,
                                folders.stream()
                                        .filter(pages -> holds(pages, file))
                                        .findFirst()
                                        .orElseThrow(() -> new Refused(IN_NO_SET, file, PAGES)))
                        .render(file);
    }

    private static Storage storage(Path folder, Path pages) {
        Settings settings = Settings.of(folder);
        return new Storage(
                pages,
                people(folder),
                settings.valueOr(JIRA_SERVER, ""),
                settings.pathOr(MIRRORED_FILES, null),
                Storage.sizes(settings.byName(SIZES)));
    }
}
