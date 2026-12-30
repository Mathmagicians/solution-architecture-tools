package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.Account;
import dk.mathmagicians.archie.Archie;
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
import java.util.regex.Pattern;

/// The commands of `archie confluence`.
public final class Confluence {

    public static final String COMMAND = "confluence";

    /// the example the help of the tool shows too: the record its `adr add` wrote, as a page
    public static final String EXAMPLE =
            "archie confluence render -- adr/adr001-we-mirror-our-pages-from-markdown.md";

    /// the forms of the command, as its usage answers with them and its help lists them
    private static final List<String> FORMS =
            Atlassian.forms(
                    COMMAND,
                    "archie confluence status|list|diff|pull [--pages <name> | [--] <file>]",
                    "archie confluence push [--force] [--pages <name> | [--] <file>]",
                    "archie confluence log [--] <file>",
                    "archie confluence diff <version> [<version>] [--] <file>");

    public static final String HELP =
            """
            Mirror the pages of Confluence.

            USAGE
              %s

            SUBCOMMANDS
              render:   A page as Confluence gets it, nothing sent
              status:   What a push changes, a line per page, nothing written
              list:     The tree Confluence has under your pages, a line per page, with the
                        sign ? on a page no file names, nothing written
              log:      The versions Confluence has of a page, a line each: its number, when
                        it was written, who wrote it, and its message, nothing written
              diff:     What a push changes in a page, as git shows a difference; after a
                        version or two, what changed from the one to the other, or to the file
              pull:     Each page edited in Confluence, merged into its file as git merges; a
                        block edited in both places stands between marks, and ends it red
              push:     The pages as the files; --force writes over an edit in Confluence, and
                        writes a page that loses what its file cannot hold

            LETTERS
              A line starts with a letter, as a line of git status does. Its page:
              %s

            FLAGS
                  --pages <name>   The one set of pages a command works on
              -h, --help           Show help for a command

            EXAMPLES
              $ %s
              $ archie confluence status
              $ archie confluence list --pages guild
              $ archie confluence log -- pages/trench/the-way-out.md
              $ archie confluence diff 12 14 -- pages/trench/the-way-out.md
            """
                    .formatted(
                            Atlassian.listed(FORMS),
                            Plan.Sign.explained(Plan.Sign.values()),
                            EXAMPLE);

    /// its subcommands, as they are typed
    public static final String RENDER = Atlassian.RENDER;

    public static final String STATUS = Archie.STATUS;
    public static final String LIST = Archie.LIST;
    public static final String LOG = "log";
    public static final String PUSH = Atlassian.PUSH;
    public static final String PULL = Atlassian.PULL;
    public static final String DIFF = Archie.DIFF;
    private static final List<String> SYNC = List.of(STATUS, LIST, LOG, DIFF, PULL, PUSH);
    private static final List<String> NOT_YET = List.of();
    private static final String USAGE = Atlassian.usage(FORMS);

    /// a version of a page, as a line names one
    private static final Pattern A_VERSION = Pattern.compile("[0-9]+");

    private static final String EDITED =
            "nothing is pushed: edited in Confluence since the last push\n  %s\n"
                    + "pull brings an edit into its file, and push --force writes over it";

    /// what a push is refused with over what it loses, a line each: the file, what its page holds
    /// that no file holds, and the line it stands in
    static final String LOST =
            "nothing is pushed: a push loses what a file cannot hold\n  %s\n"
                    + "change the line in Confluence and pull, or push --force writes the page"
                    + " without it";

    /// what is said of the files a pull left a mark in, with the two marks and the files
    private static final String BOTH_EDITS =
            "both edits are in the file, between the marks %s and %s\n  %s\n"
                    + "keep what is right, take the marks out, and push";

    static final String CONFLICT = "edited in the file and in Confluence: " + BOTH_EDITS;
    static final String MARKED = "nothing is pushed: " + BOTH_EDITS;
    public static final String DRAWIO_MACRO = "confluence.drawio-macro";

    public static final String HOST = "atlassian-host";

    public static final String ROOT_PAGE = "confluence.root-page";
    static final String ANSWERS = "Confluence answers at %s: the pages hang under %s";
    public static final String DEFAULT_STATUS = "confluence.default-status";

    /// the account and its token, and the cloud id of the site, as `.archie` or the environment
    /// names them
    public static final String USER = "CONFLUENCE_USER";

    public static final String TOKEN = "CONFLUENCE_API_TOKEN";
    private static final String CLOUD_ID = "CONFLUENCE_CLOUD_ID";

    /// what a command of a site says without an account: the names of its user and of its token
    public static final String NO_ACCOUNT = Atlassian.NO_ACCOUNT;

    public static final String PAGES = "confluence.pages";
    public static final String JIRA_SERVER = "confluence.jira-server";
    public static final String MIRRORED_FILES = "confluence.mirrored-files";
    public static final String SIZES = "confluence.sizes";

    /// the flag that names one set of pages, for a command that takes every set without it
    public static final String PAGES_FLAG = "--pages";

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
    /// set of pages is named where it said `--pages`. Where `--` was typed, the words from
    /// `filesFrom` on are files; without it, `filesFrom` is negative.
    public static void run(
            Path folder,
            Account account,
            PrintStream out,
            boolean force,
            String named,
            int filesFrom,
            String... args) {
        if (args.length >= 1 && SYNC.contains(args[0])) {
            Settings.of(folder, account).needs(COMMAND);
            // one file, only a push is forced, and a set is named in place of a file; a log is of
            // one page, and a difference of one too where it names a version or two before it;
            // two dashes with no file after them name no page, never every page
            int versions = versions(args);
            if (args.length > 2 + versions
                    || force && !args[0].equals(PUSH)
                    || named != null && args.length >= 2
                    || args[0].equals(LOG) && args.length != 2
                    || Atlassian.namesNoFile(filesFrom, args)) {
                throw Refused.usage(USAGE);
            }
            sync(folder, site(folder, account), out, force, named, args);
            return;
        }
        if (named != null) {
            throw Refused.usage(USAGE);
        }
        Atlassian.run(COMMAND, NOT_YET, USAGE, folder, out, args, () -> renderer(folder));
    }

    /// How many versions a line names between `diff` and its file: one, or two, and none where the
    /// words before the file are not all numbers.
    private static int versions(String[] args) {
        if (!args[0].equals(DIFF) || args.length < 3 || args.length > 4) {
            return 0;
        }
        for (int at = 1; at < args.length - 1; at++) {
            if (!A_VERSION.matcher(args[at]).matches()) {
                return 0;
            }
        }
        return args.length - 2;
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
                                        Refused.listed(trees.stream().map(Tree::name).toList())));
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

    /// What a command of the sync does on the site: the plan of each set, printed, listed, pulled,
    /// or pushed. A file is of the set whose folder holds it.
    static void sync(
            Path folder, Site site, PrintStream out, boolean force, String named, String... args) {
        Settings settings = Settings.of(folder);
        Path only = args.length >= 2 ? folder.resolve(args[args.length - 1]) : null;
        List<Tree> trees =
                only == null
                        ? trees(settings, named)
                        : List.of(holding(trees(settings, null), only));
        if (args[0].equals(LIST)) {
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
                args[0].equals(STATUS) || args[0].equals(LOG)
                        ? null
                        : new Pull(
                                site,
                                people(folder),
                                settings.value(HOST),
                                Storage.sizes(settings.byName(SIZES)));
        List<Path> marked = new ArrayList<>();
        for (Tree tree : trees) {
            heading(tree, out);
            Plan plan = plan(folder, tree, site, out, null, false);
            if (args[0].equals(LOG)) {
                plan.log(only);
            } else if (args.length > 2) {
                plan.diff(pull, only, args[1], args.length == 4 ? args[2] : null);
            } else if (args[0].equals(STATUS)) {
                plan.print(only);
            } else if (args[0].equals(PULL)) {
                plan.pull(pull, only);
                marked.addAll(plan.marked());
            } else {
                plan.diff(pull, only);
            }
        }
        settled(CONFLICT, marked);
    }

    /// A file a pull left a mark in ends the command red, by its name: a block of it is edited in
    /// both places, and which edit stays is for the one who reads the two.
    private static void settled(String refusal, List<Path> marked) {
        if (!marked.isEmpty()) {
            String files =
                    String.join(Archie.A_LINE_EACH, marked.stream().map(Path::toString).toList());
            throw new Refused(refusal, Markdown.OURS_MARK, Markdown.THEIRS_MARK, files);
        }
    }

    /// A push is all or nothing, as one of git is: the plan of each set it takes is read first, and
    /// a page that was edited in Confluence stops it before a page is written. So does a page that
    /// loses what its file cannot hold, unless the push is forced.
    private static void push(
            Path folder, Site site, PrintStream out, boolean force, List<Tree> trees, Path only) {
        PrintStream nowhere = new PrintStream(OutputStream.nullOutputStream());
        List<String> edited = new ArrayList<>();
        List<String> lost = new ArrayList<>();
        List<Path> marked = new ArrayList<>();
        for (Tree tree : trees) {
            Plan read = plan(folder, tree, site, nowhere, null, force);
            read.print(only);
            edited.addAll(read.edited());
            lost.addAll(read.lost());
            marked.addAll(read.marked());
        }
        settled(MARKED, marked);
        if (!edited.isEmpty()) {
            throw new Refused(EDITED, String.join(Archie.A_LINE_EACH, edited));
        }
        if (!lost.isEmpty() && !force) {
            throw new Refused(LOST, String.join(Archie.A_LINE_EACH, lost));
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
        String title = InConfluence.page(site, Plan.PAGE.formatted(rootPage)).title();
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

    /// The folders of the pages, in the order of `archie.yaml`: one per set, or the one folder, and
    /// none where the file names none. They are read without the page of a set: a render and a lint
    /// need none.
    public static List<Path> folders(Settings settings) {
        Map<String, Path> sets = settings.named(PAGES);
        if (!sets.isEmpty()) {
            return List.copyOf(sets.values());
        }
        return settings.valueOr(PAGES, null) == null ? List.of() : List.of(settings.path(PAGES));
    }

    /// The file of the people: the cache beside `archie.yaml`, one for every set of pages.
    static Path people(Path folder) {
        return folder.resolve(People.FILE);
    }

    /// What renders a file: with the names and the images of the set whose folder holds it.
    private static Function<Path, String> renderer(Path folder) {
        Settings settings = Settings.of(folder);
        if (settings.named(PAGES).isEmpty()) {
            return storage(folder, settings.path(PAGES))::render;
        }
        List<Path> folders = folders(settings);
        return file ->
                storage(
                                folder,
                                folders.stream()
                                        .filter(pages -> holds(pages, file))
                                        .findFirst()
                                        .orElseThrow(() -> new Refused(IN_NO_SET, file, PAGES)))
                        .render(file);
    }

    static Storage storage(Path folder, Path pages) {
        Settings settings = Settings.of(folder);
        return new Storage(
                pages,
                people(folder),
                settings.valueOr(JIRA_SERVER, ""),
                settings.pathOr(MIRRORED_FILES, null),
                Storage.sizes(settings.byName(SIZES)));
    }
}
