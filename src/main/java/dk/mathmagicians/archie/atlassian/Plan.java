package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.Archie;
import dk.mathmagicians.archie.Refused;
import dk.mathmagicians.archie.Sha256;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/// The plan of the pages of a folder against the pages under the root page in Confluence: a line
/// per page with a sign, and nothing written. A page is the same when the property the last push
/// left on it holds the hash of what the file gives now, and it was edited in Confluence when its
/// version is another than the one that push wrote.
final class Plan {

    /// the properties a push leaves on a page: the hash of what it wrote, and the version it wrote
    static final String HASH = "comms-sync-hash";

    static final String WRITTEN = "comms-sync-version";

    /// how the message of a version a push wrote starts
    static final String MIRRORED = "mirrored from ";

    /// The signs a line of the plan starts with, and what each says of its page.
    enum Sign {
        SAME(' ', ""),
        CREATE('A', "is created"),
        UPDATE('M', "is updated"),
        MOVE('R', "is moved"),
        STATUS('T', "gets another status"),
        EDITED('U', "was edited in Confluence since the last push"),
        LOSES('!', "loses what its file cannot hold, which stops a push"),
        PULLED('<', "was pulled into its file, a line of pull"),
        ATTACH('+', "gets an image attached"),
        NOT_OURS('?', "is in Confluence under your pages, and no file names it, a line of list");

        final char sign;
        final String says;

        Sign(char sign, String says) {
            this.sign = sign;
            this.says = says;
        }

        /// The signs as a help explains them, a line each under its heading: a page that is the
        /// same has no line, and no sign to explain.
        static String explained(Sign... signs) {
            return Stream.of(signs)
                    .filter(sign -> sign != SAME)
                    .map(sign -> EXPLAINED.formatted(sign.sign, sign.says))
                    .collect(Collectors.joining(Archie.A_LINE_EACH));
        }
    }

    /// a line of a help that explains a sign: the sign, and what it says
    private static final String EXPLAINED = "%s   %s";

    static final String LINE = "%s %s";
    static final String OF_A_PAGE = "%s: %s";
    static final String SEEN = "%s: version %s of %s in Confluence, page id %s";

    /// a page of the tree Confluence has, its id and its title, a level deeper than its parent
    static final String LISTED = "%s %s";

    static final String DEEPER = "  ";

    /// a version of a page: its number, when it was written, who wrote it, and its message
    static final String VERSION = "%s  %s  %s  %s";

    /// when a version was written: its day, and its time as the site says it
    static final String WHEN = "%s %s";

    static final String NOT_THERE_YET = "%s is not in Confluence: a push creates its page";
    static final String NOTHING = "nothing to push, the pages are as the files";
    static final String NOTHING_TO_PULL = "nothing to pull, no page was edited in Confluence";
    static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    static final String NO_SUCH_PAGE =
            "%s: confluence-id %s is no page under the root; a page that is gone leaves the header";
    static final String HANGS_ON_NO_PAGE =
            "%s: a tree hangs on the page its header names with confluence-id";
    static final String NO_PAGE_OF = "%s is no page of %s";
    static final String PARENT_FIRST = "%s: its parent %s is not in Confluence, push it first: %s";

    static final String PAGES = "/wiki/api/v2/pages";
    static final String PAGE = PAGES + "/%s";
    static final String STORAGE_OF = PAGE + "?body-format=storage";
    static final String CHILDREN = PAGE + "/direct-children?limit=250";
    static final String VERSIONS = PAGE + "/versions?limit=250";
    static final String PROPERTIES = PAGE + "/properties";

    /// the property of a page that has the key
    static final String PROPERTY = PROPERTIES + "?key=%s";

    static final String STATE = "/wiki/rest/api/content/%s/state";

    static final String TABLE_OPENS = "<table";
    static final String TABLE_BODY = "<tbody>";
    static final String TABLE = TABLE_OPENS + ">" + TABLE_BODY;
    static final String TABLE_END = "</tbody></table>";
    private static final Pattern HEADED = Pattern.compile("^<tr><th>.*<td>.*");
    static final String UPDATED_LINE = "<p>Updated: %s</p>";
    static final String UPDATED_ROW = "<tr><%1$s>Updated</%1$s><td>%2$s</td></tr>";
    static final String GENERATED = "@@GENERATED@@";

    private static final Pattern STATUS_ROW =
            Pattern.compile("^\\| *status *\\|([^|]*)", Pattern.CASE_INSENSITIVE);
    private static final Pattern LABEL = Pattern.compile("^\\{status:(.*?)(:[^:}]*)?\\}$");

    /// The statuses the tool knows, as a page says them.
    static final String DRAFT = "Draft";

    static final String READY_FOR_REVIEW = "Ready for review";
    static final String IN_REVIEW = "In review";
    static final String IN_PROGRESS = "In progress";
    static final String APPROVED = "Approved";
    static final String DECIDED = "Decided";
    private static final List<String> STATUSES =
            List.of(DRAFT, READY_FOR_REVIEW, IN_REVIEW, IN_PROGRESS, APPROVED, DECIDED);

    /// A page as Confluence has it: its id, the id of its parent, and its title.
    private record Remote(String id, String parent, String title) {}

    private final Site site;
    private final Storage storage;
    private final Path folder;
    private final String rootId;
    private final String defaultStatus;
    private final PrintStream out;

    private final Map<String, Remote> remote = new LinkedHashMap<>();
    private final Set<String> hung = new HashSet<>();
    private final Set<String> kept = new HashSet<>();
    private int said;
    private final Map<Path, String> ids = new HashMap<>();
    private final List<String> edited = new ArrayList<>();
    private final List<String> lost = new ArrayList<>();
    private final Set<Path> marked = new LinkedHashSet<>();
    private final Push push;
    private final boolean force;
    private String spaceId = "";
    private Pull pull;
    private Path sideBySide;

    /// With a push the plan is carried out as it is printed; forced, a page that was edited in
    /// Confluence is written over.
    Plan(
            Site site,
            Storage storage,
            Path folder,
            String rootId,
            String defaultStatus,
            PrintStream out,
            Push push,
            boolean force) {
        this.push = push;
        this.force = force;
        this.site = site;
        this.storage = storage;
        this.folder = folder;
        this.rootId = rootId;
        this.defaultStatus = defaultStatus;
        this.out = out;
    }

    /// Each page edited in Confluence since the last push is written into its file, and printed.
    void pull(Pull pull, Path only) {
        this.pull = pull.of(storage);
        print(only);
    }

    /// What a push changes in each page Confluence has, as git shows a difference.
    void diff(Pull pull, Path only) {
        this.pull = pull.of(storage);
        try {
            sideBySide = Files.createTempDirectory(Archie.NAME);
            print(only);
            Pull.difference(sideBySide, out);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// What changed in the page of the file from a version to a later one, or from a version to the
    /// file where no later one is named, as git shows a difference.
    void diff(Pull pull, Path only, String version, String later) {
        String id = theIdOf(only);
        Path name = folder.toAbsolutePath().relativize(only.toAbsolutePath());
        try {
            Path sides = Files.createTempDirectory(Archie.NAME);
            List<String> named = pull.of(storage).sideBySide(id, only, name, sides, version, later);
            Pull.difference(sides, named.get(0), named.get(1), out);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// Prints the versions Confluence has of the page of the file, the latest first: the number of
    /// each, when it was written, who wrote it, and its message. It reads, and no page is written.
    void log(Path only) {
        String id = theIdOf(only);
        List<InConfluence.Version> versions = InConfluence.versions(site, VERSIONS.formatted(id));
        versions.sort(Comparator.comparingLong(InConfluence.Version::count).reversed());
        for (InConfluence.Version version : versions) {
            String at = version.at();
            String when = at.length() < 16 ? at : WHEN.formatted(day(at), at.substring(11, 16));
            String who = storage.who(site, version.author());
            String message = version.message();
            out.println(VERSION.formatted(version.number(), when, who, message).stripTrailing());
        }
    }

    /// The id Confluence has for the page of the file. A file that is no page of the folder is
    /// refused, and so is a page Confluence does not have yet.
    private String theIdOf(Path only) {
        List<Pages.Page> pages = Pages.of(folder);
        readRemote(pages);
        Pages.Page one =
                pages.stream()
                        .filter(page -> same(page.file(), only))
                        .findFirst()
                        .orElseThrow(() -> new Refused(NO_PAGE_OF, only, folder));
        String id = idOf(one);
        if (id.isEmpty()) {
            throw new Refused(NOT_THERE_YET, only);
        }
        return id;
    }

    /// The day of a time as the site says it, as a plan prints a day.
    private static String day(String at) {
        return at.length() < 10
                ? at
                : at.substring(8, 10) + "-" + at.substring(5, 7) + "-" + at.substring(0, 4);
    }

    /// Prints the tree Confluence has under the root page and under each page a folder hangs on, or
    /// under the page of the one file: a line per page, under its parent, and the sign of a page no
    /// file names. It reads, and nothing is written: such a page is a colleague's.
    void tree(Path only) {
        List<Pages.Page> pages = Pages.of(folder);
        readRemote(pages);
        Set<String> ours = new HashSet<>();
        String top = null;
        for (Pages.Page page : pages) {
            String id = idOf(page);
            ours.add(id);
            if (only != null && same(page.file(), only)) {
                top = id;
            }
        }
        if (only != null && top == null) {
            throw new Refused(NO_PAGE_OF, only, folder);
        }
        if (only != null && top.isEmpty()) {
            throw new Refused(NOT_THERE_YET, only);
        }
        Map<String, List<Remote>> under = new HashMap<>();
        for (Remote page : remote.values()) {
            under.computeIfAbsent(page.parent(), parent -> new ArrayList<>()).add(page);
        }
        List<Remote> tops =
                only == null ? under.getOrDefault("", List.of()) : List.of(remote.get(top));
        tops.forEach(page -> list(page, "", ours, under));
    }

    /// The id of the page of a file in Confluence, empty where Confluence has none.
    private String idOf(Pages.Page page) {
        if (page.isRoot()) {
            return rootId;
        }
        return page.hangs()
                ? Pages.header(page.file(), Pages.ID)
                : pageOf(page.file(), page.title());
    }

    private void list(Remote page, String deep, Set<String> ours, Map<String, List<Remote>> under) {
        Sign sign = ours.contains(page.id()) ? Sign.SAME : Sign.NOT_OURS;
        out.println(LINE.formatted(sign.sign, deep + LISTED.formatted(page.id(), page.title())));
        for (Remote child : under.getOrDefault(page.id(), List.of())) {
            list(child, deep + DEEPER, ours, under);
        }
    }

    /// Prints the plan of every page, or of the page of the one file.
    void print(Path only) {
        List<Pages.Page> pages = Pages.of(folder);
        Pages.Page root = pages.get(0);
        readRemote(pages);
        if (only != null) {
            pages = List.of(theOne(pages, root, only));
        }
        for (Pages.Page page : pages) {
            if (page.hangs()) {
                ids.put(page.file(), Pages.header(page.file(), Pages.ID));
            } else {
                plan(page);
            }
        }
        if (said == 0 && sideBySide == null) {
            out.println(pull == null ? NOTHING : NOTHING_TO_PULL);
        }
    }

    /// The page of the one file, with the id of its parent as Confluence has it.
    private Pages.Page theOne(List<Pages.Page> pages, Pages.Page root, Path only) {
        Pages.Page one =
                pages.stream()
                        .filter(page -> same(page.file(), only))
                        .findFirst()
                        .orElseThrow(() -> new Refused(NO_PAGE_OF, only, folder));
        if (root.file().equals(one.parent())) {
            ids.put(root.file(), rootId);
        } else if (one.parent() != null) {
            String parentTitle = Pages.title(one.parent());
            String parentId = pageOf(one.parent(), parentTitle);
            if (parentId.isEmpty()) {
                throw new Refused(PARENT_FIRST, one.title(), parentTitle, one.parent());
            }
            ids.put(one.parent(), parentId);
        }
        return one;
    }

    private static boolean same(Path a, Path b) {
        try {
            return Files.exists(b) && Files.isSameFile(a, b);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// The pages under the root in Confluence, and under each page a tree hangs on.
    private void readRemote(List<Pages.Page> pages) {
        InConfluence.Page root = InConfluence.page(site, PAGE.formatted(rootId));
        spaceId = root.space();
        remote.put(rootId, new Remote(rootId, "", root.title()));
        Deque<String> queue = new ArrayDeque<>(List.of(rootId));
        for (Pages.Page page : pages) {
            if (page.hangs()) {
                String id = Pages.header(page.file(), Pages.ID);
                if (id.isEmpty()) {
                    throw new Refused(HANGS_ON_NO_PAGE, page.file());
                }
                remote.put(id, new Remote(id, "", titleOf(id)));
                hung.add(id);
                queue.add(id);
            }
        }
        Set<String> visited = new HashSet<>();
        while (!queue.isEmpty()) {
            String parent = queue.remove();
            // a page a tree hangs on may be under the root as well: its children are listed once
            if (!visited.add(parent)) {
                continue;
            }
            for (InConfluence.Page child : InConfluence.pages(site, CHILDREN.formatted(parent))) {
                String id = child.id();
                queue.add(id);
                if (hung.contains(parent)) {
                    hung.add(id);
                }
                remote.putIfAbsent(id, new Remote(id, parent, child.title()));
            }
        }
    }

    private String titleOf(String id) {
        return InConfluence.page(site, PAGE.formatted(id)).title();
    }

    /// The id of the page of a file in Confluence: the one its header names, or the one with its
    /// title; empty where Confluence has no such page.
    private String pageOf(Path file, String title) {
        String id = Pages.header(file, Pages.ID);
        if (id.isEmpty()) {
            return remote.values().stream()
                    .filter(page -> page.title().equals(title))
                    .map(Remote::id)
                    .findFirst()
                    .orElse("");
        }
        if (!remote.containsKey(id)) {
            throw new Refused(NO_SUCH_PAGE, file, id);
        }
        return id;
    }

    private void plan(Pages.Page page) {
        Path file = page.file();
        if (Markdown.marked(Text.lines(file))) {
            marked.add(file);
        }
        String title = page.title();
        List<Path> images = images(file);
        String hash = hash(file, images);
        String parentId = page.parent() == null ? "" : ids.getOrDefault(page.parent(), "");

        String id = page.isRoot() ? rootId : pageOf(file, title);
        String state = "";
        InConfluence.Property hashed = InConfluence.Property.none();
        InConfluence.Property writtenAs = InConfluence.Property.none();
        if (pull != null && (id.isEmpty() || sideBySide != null)) {
            // a page Confluence does not have is not pulled, and has no difference to show
            if (!id.isEmpty()) {
                pull.sideBySide(
                        id,
                        file,
                        folder.toAbsolutePath().relativize(file.toAbsolutePath()),
                        sideBySide);
            }
            ids.put(file, id.isEmpty() ? Pages.NEW + title : id);
            return;
        }
        if (id.isEmpty()) {
            say(Sign.CREATE, title);
            attached(title, images);
            String body = dated(file);
            Push.drawable(file, body);
            id =
                    push == null
                            ? Pages.NEW + title
                            : push.create(spaceId, parentId, title, file, body, images);
        } else {
            kept.add(id);
            Remote there = remote.get(id);
            hashed = InConfluence.property(site, PROPERTY.formatted(id, HASH));
            writtenAs = InConfluence.property(site, PROPERTY.formatted(id, WRITTEN));
            InConfluence.Version asItIs = InConfluence.page(site, PAGE.formatted(id)).version();
            String version = asItIs.number();
            String written = writtenAs.value();
            // a page of a push that kept the hash only: the push wrote its version when it
            // created it, or left its message
            if (written.isEmpty() && !hashed.id().isEmpty()) {
                if (asItIs.message().startsWith(MIRRORED) || version.equals("1")) {
                    written = version;
                }
            }
            boolean editedThere = !version.equals(written);
            if (editedThere && !force) {
                String day = day(asItIs.at());
                String seen = SEEN.formatted(title, version, day, id);
                if (pull == null) {
                    say(Sign.EDITED, seen);
                    edited.add(seen);
                } else {
                    say(Sign.PULLED, seen);
                    boolean merged = !written.isEmpty();
                    if (merged && pull.write(id, file, written)) {
                        marked.add(file);
                    } else if (!merged) {
                        pull.write(id, file);
                    }
                    Push.keep(site, id, WRITTEN, version, writtenAs);
                }
                ids.put(file, id);
                return;
            }
            if (pull != null) {
                ids.put(file, id);
                return;
            }
            state = InConfluence.state(site, STATE.formatted(id));

            // the hash says the file changed since the last push, and the page whether a push
            // writes; forced, a page that was edited in Confluence is held to its file too
            boolean differs = editedThere || !hashed.value().equals(hash);
            boolean named = !there.title().equals(title);
            boolean moved = !there.parent().equals(parentId);
            String held = "";
            String body = "";
            List<String> loses = List.of();
            List<Path> unsent = List.of();
            if (differs || named || moved) {
                held = InConfluence.page(site, STORAGE_OF.formatted(id)).storage();
                // a file that names a person the page mentions says what the page says
                if (storage.learn(site, held)) {
                    hash = hash(file, images);
                    differs = editedThere || !hashed.value().equals(hash);
                }
                body = held;
                if (differs) {
                    Kept.Written kept = storage.kept(held, dated(file));
                    body = kept.storage();
                    loses = kept.lost();
                }
                Push.drawable(file, body);
                unsent = differs ? Push.unsent(site, id, images) : unsent;
            }
            boolean rewritten = !body.equals(held) || named || moved;
            Sign change = rewritten || !unsent.isEmpty() ? Sign.UPDATE : Sign.SAME;
            if (moved) {
                change = Sign.MOVE;
            }
            say(change, title);
            attached(title, unsent);
            for (String what : loses) {
                String line = OF_A_PAGE.formatted(file, what);
                say(Sign.LOSES, line);
                lost.add(line);
            }
            if (push != null && rewritten) {
                push.update(id, parentId, title, file, body, unsent, Long.parseLong(version));
            } else if (push != null) {
                push.attach(id, unsent);
            }
        }
        ids.put(file, id);
        if (push != null && !page.isRoot() && !Pages.header(file, Pages.ID).equals(id)) {
            Push.nameThePage(file, id);
        }

        String status = status(file, defaultStatus);
        if (!state.equals(status)) {
            say(Sign.STATUS, OF_A_PAGE.formatted(title, status));
            if (push != null) {
                push.status(id, status);
            }
        }
        if (push != null) {
            push.remember(id, file, hash, hashed, writtenAs);
        }
    }

    /// The storage format of the file, with today as the day it is written.
    private String dated(Path file) {
        return stamped(storage.render(file), LocalDate.now().format(DAY));
    }

    /// The pages that were edited in Confluence since the last push, a line each.
    List<String> edited() {
        return edited;
    }

    /// What a push loses with an element it writes, a line each: the file, what its page holds that
    /// no file holds, and the line it stands in.
    List<String> lost() {
        return lost;
    }

    /// The files a pull left a mark in: a block of each is edited in both places, and not settled.
    List<Path> marked() {
        return List.copyOf(marked);
    }

    /// Prints a line of the plan; a page that is the same has none, as a file of git has none.
    private void say(Sign sign, String what) {
        if (sign == Sign.SAME) {
            return;
        }
        said++;
        out.println(LINE.formatted(sign.sign, what));
    }

    private void attached(String title, List<Path> images) {
        for (Path image : images) {
            say(Sign.ATTACH, OF_A_PAGE.formatted(title, image.getFileName()));
        }
    }

    /// The files of the images a page names, each once, by the path the page names it by.
    static List<Path> images(Path file) {
        Path beside = file.toAbsolutePath().getParent();
        List<Path> images = new ArrayList<>();
        for (String path : new TreeSet<>(Storage.namedImages(Text.lines(file)))) {
            images.add(beside.resolve(path));
        }
        return images;
    }

    /// The hash of what the file gives: of its storage format with the day left empty, and of its
    /// images where it has some, so a page with images is the same when its images are.
    String hash(Path file, List<Path> images) {
        String undated = stamped(storage.render(file), "");
        String hash = Sha256.of(undated.getBytes(StandardCharsets.UTF_8));
        if (images.isEmpty()) {
            return hash;
        }
        StringBuilder hashed = new StringBuilder(undated);
        for (Path image : images) {
            try {
                hashed.append(Sha256.of(Files.readAllBytes(image))).append('\n');
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return Sha256.of(hashed.toString().getBytes(StandardCharsets.UTF_8));
    }

    /// The storage format with the day it is written: the last row of the table a page opens with,
    /// or its first line, and where a mirrored file says when it was generated. A page in a layout
    /// opens in its first cell.
    static String stamped(String storage, String day) {
        List<String> all = Text.lines(storage);
        StringBuilder stamped = new StringBuilder();
        int top = 0;
        while (top < all.size() && all.get(top).startsWith(Storage.LAYOUT_OPENS)) {
            stamped.append(all.get(top++)).append('\n');
        }
        List<String> lines = all.subList(top, all.size());
        boolean open = !lines.isEmpty() && lines.get(0).equals(TABLE);
        if (!lines.isEmpty() && !open) {
            stamped.append(UPDATED_LINE.formatted(day)).append('\n');
        }
        String cell =
                open && lines.size() > 1 && HEADED.matcher(lines.get(1)).matches() ? "th" : "td";
        for (String line : lines) {
            if (open && line.equals(TABLE_END)) {
                stamped.append(UPDATED_ROW.formatted(cell, day)).append('\n');
                open = false;
            }
            stamped.append(line.replace(GENERATED, day)).append('\n');
        }
        return stamped.toString();
    }

    /// The status of a page: what the row Status of its file says, in the words Confluence shows it
    /// by, or the default where the file has no such row.
    static String status(Path file, String defaultStatus) {
        for (String line : Text.lines(file)) {
            Matcher row = STATUS_ROW.matcher(line);
            if (!row.find()) {
                continue;
            }
            String said = row.group(1).replaceAll("^[ \\t*]+|[ \\t*]+$", "");
            Matcher label = LABEL.matcher(said);
            if (label.matches()) {
                said = label.group(1);
            }
            String key = said.toLowerCase(Locale.ROOT);
            for (String status : STATUSES) {
                if (status.toLowerCase(Locale.ROOT).equals(key)) {
                    return status;
                }
            }
            return said.isEmpty() ? defaultStatus : said;
        }
        return defaultStatus;
    }
}
