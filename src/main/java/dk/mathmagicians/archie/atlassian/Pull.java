package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.Archie;
import dk.mathmagicians.archie.Refused;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/// What a pull reads: a page of Confluence as the Markdown its file holds, and the difference of
/// the two as git shows one.
final class Pull {

    static final String PAGE = Plan.STORAGE_OF;

    /// a page as it was at a version
    static final String VERSION_OF = PAGE + "&version=%s";

    static final String USERS = "/wiki/api/v2/users-bulk";
    private static final Pattern ACCOUNT = Pattern.compile("ri:account-id=\"([^\"]*)\"");
    private static final Pattern DRAWING_FENCE = Pattern.compile("^```mermaid ([^ ]+\\.drawio)$");

    /// how the fence of a drawing opens where the file has its Mermaid
    static final String OF_MERMAID = Markdown.FENCE + "mermaid ";

    private static final String NOT_LETTERS = "[^A-Za-z]";

    /// the two sides of a difference, as the lines of git name them
    static final String THEIRS = "confluence";

    static final String OURS = "files";

    /// the side of a version of the page
    private static final String AT_VERSION = THEIRS + "@%s";

    private static final String NO_GIT = "git shows the difference, and did not run: %s";

    private final Site site;
    private final Path people;
    private final String host;
    private final Map<String, Integer> sizes;

    /// what a push writes of the files of a set of pages, none where no set is named yet
    private final Storage storage;

    /// The file of the people gets a line per person a pulled page mentions and it does not know;
    /// the host is where an issue is linked; the sizes are the width of an image by its name.
    Pull(Site site, Path people, String host, Map<String, Integer> sizes) {
        this(site, people, host, sizes, null);
    }

    private Pull(Site site, Path people, String host, Map<String, Integer> sizes, Storage storage) {
        this.site = site;
        this.people = people;
        this.host = Site.bare(host);
        this.sizes = sizes;
        this.storage = storage;
    }

    /// The pull of a set of pages: a block of a file that says what the page says stays as the file
    /// writes it, where `storage` is what a push writes of the files of that set.
    Pull of(Storage storage) {
        return new Pull(site, people, host, sizes, storage);
    }

    /// The page as Markdown, its title the first line, its images by the paths the file names them
    /// by. A fence that names a drawing holds the text the file has in its fence of that name:
    /// Confluence holds the drawing only. A drawing the file has no Mermaid of is a fence of
    /// draw.io, and no Mermaid is made of it. A comment of the file stays, since a page holds none.
    String markdown(String id, Path file) {
        return read(PAGE.formatted(id), file, true);
    }

    /// The page as it was at a version, as the same Markdown.
    String markdown(String id, Path file, String version) {
        return read(VERSION_OF.formatted(id, version), file, true);
    }

    /// The page as a push of the file leaves it: an anchor the file does not hold stays on the
    /// page, so a block that differs by one is as the file writes it.
    private String asAPushLeavesIt(String path, Path file) {
        return read(path, file, false);
    }

    private String read(String path, Path file, boolean anchored) {
        List<String> lines = Text.lines(file);
        List<String> kept = page(path, file, lines);
        if (storage != null) {
            Function<List<String>, String> unanchored =
                    anchored ? block -> null : says(file, lines, false);
            kept = Markdown.withTheBlocksOf(ours(lines), kept, says(file, lines, true), unanchored);
        }
        return String.join("\n", kept) + "\n";
    }

    /// The file of each page of the set by its whole title, as the file names it: none where no set
    /// is named.
    private Map<String, String> pages(Path file) {
        return storage == null ? Map.of() : storage.files(file);
    }

    /// The page the site has at the path as lines of Markdown, with the comments and the fences of
    /// the lines of its file.
    private List<String> page(String path, Path file, List<String> lines) {
        InConfluence.Page page = InConfluence.page(site, path);
        String storage = page.storage();
        learn(site, people, storage);
        Map<String, StringBuilder> fences = new HashMap<>();
        String name = "";
        for (String line : lines) {
            Matcher fence = DRAWING_FENCE.matcher(line);
            if (!name.isEmpty() && line.startsWith(Markdown.FENCE)) {
                name = "";
            } else if (!name.isEmpty()) {
                fences.get(name).append(line).append('\n');
            } else if (fence.matches()) {
                name = fence.group(1);
                fences.put(name, new StringBuilder());
            }
        }
        StringBuilder markdown = new StringBuilder(Pages.TITLE + page.title() + "\n\n");
        String pulled =
                FromStorage.of(
                        storage,
                        who(),
                        List.copyOf(new TreeSet<>(Storage.namedImages(lines))),
                        pages(file),
                        host,
                        sizes);
        for (String line : pulled.lines().toList()) {
            if (line.startsWith(FromStorage.DRAWIO)
                    && fences.containsKey(line.substring(FromStorage.DRAWIO.length()))) {
                markdown.append(OF_MERMAID)
                        .append(line.substring(FromStorage.DRAWIO.length()))
                        .append('\n');
            } else if (line.startsWith(FromStorage.DRAWN)) {
                markdown.append(
                        fences.getOrDefault(
                                line.substring(FromStorage.DRAWN.length()), new StringBuilder()));
            } else {
                markdown.append(line).append('\n');
            }
        }
        return Markdown.withTheCommentsOf(lines, Text.lines(markdown.toString()));
    }

    /// The page of the lines of a file: what stands under its header.
    private static List<String> ours(List<String> lines) {
        return lines.subList(Pages.body(lines), lines.size());
    }

    /// What a pull reads of a block once a push wrote it, for each block of the lines of the file
    /// or of its page: nothing where no set of pages is named. Not `anchored`, it is what a file
    /// that holds no anchor says of the block: an anchor left out, a link to one as its words.
    private Function<List<String>, String> says(Path file, List<String> lines, boolean anchored) {
        if (storage == null) {
            return block -> null;
        }
        List<String> images = List.copyOf(new TreeSet<>(Storage.namedImages(lines)));
        List<String> ours = ours(lines);
        // the title is of the page and of no block: a block is read as one of that page
        List<String> titled = ours.isEmpty() ? List.of() : List.of(ours.get(0), "");
        return block -> says(file, titled, block, images, anchored);
    }

    /// What a pull reads of a block once a push wrote it, without the way its lines are broken:
    /// null where the lines are no block a push writes by itself.
    private String says(
            Path file,
            List<String> titled,
            List<String> block,
            List<String> images,
            boolean anchored) {
        List<String> lines = new ArrayList<>(titled);
        lines.addAll(block);
        try {
            String written = storage.render(file, lines);
            Map<String, String> pages = pages(file);
            String pushed =
                    anchored
                            ? FromStorage.of(written, who(), images, pages, host, sizes)
                            : FromStorage.withoutAnchors(
                                    written, who(), images, pages, host, sizes);
            return Markdown.said(Text.lines(pushed));
        } catch (Refused e) {
            return null;
        }
    }

    /// The file holds the page and what the file changed since the version it last held, as git
    /// merges the two. It says whether a block edited in both places is left between the marks.
    boolean write(String id, Path file, String version) {
        List<String> lines = Text.lines(file);
        List<String> merged =
                Markdown.merged(
                        ours(lines),
                        page(VERSION_OF.formatted(id, version), file, lines),
                        page(PAGE.formatted(id), file, lines),
                        says(file, lines, true),
                        says(file, lines, false));
        write(file, lines, String.join("\n", merged) + "\n");
        return Markdown.marked(merged);
    }

    /// The file holds the page: its header as it is, and the Markdown of the page after it.
    void write(String id, Path file) {
        write(file, Text.lines(file), markdown(id, file));
    }

    private static void write(Path file, List<String> lines, String markdown) {
        StringBuilder text = new StringBuilder();
        for (String line : lines.subList(0, Pages.body(lines))) {
            text.append(line).append('\n');
        }
        try {
            Files.writeString(file, text + markdown);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// The page and its file side by side under the folder, by the name of the file, for git to
    /// show the difference of.
    void sideBySide(String id, Path file, Path name, Path folder) {
        String theirs = asAPushLeavesIt(PAGE.formatted(id), file);
        beside(folder.resolve(THEIRS).resolve(name.toString()), theirs);
        beside(folder.resolve(OURS).resolve(name.toString()), ours(file));
    }

    /// A version of the page beside a later one, or beside its file where no later one is named,
    /// under the folder, by the name of the file; it answers the two sides, as git names them.
    /// Beside its file a version is read as a push of the file leaves it, as the page is.
    List<String> sideBySide(
            String id, Path file, Path name, Path folder, String version, String later) {
        String from = AT_VERSION.formatted(version);
        String to = later == null ? OURS : AT_VERSION.formatted(later);
        beside(
                folder.resolve(from).resolve(name.toString()),
                later == null
                        ? asAPushLeavesIt(VERSION_OF.formatted(id, version), file)
                        : markdown(id, file, version));
        beside(
                folder.resolve(to).resolve(name.toString()),
                later == null ? ours(file) : markdown(id, file, later));
        return List.of(from, to);
    }

    /// The page of a file, as its text.
    private static String ours(Path file) {
        return String.join("\n", ours(Text.lines(file))) + "\n";
    }

    private static void beside(Path side, String markdown) {
        try {
            Files.createDirectories(side.getParent());
            Files.writeString(side, markdown);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// What a push changes, as git shows a difference: a line of Confluence that goes, `-`, and a
    /// line of the file that comes, `+`.
    static void difference(Path folder, PrintStream out) {
        difference(folder, THEIRS, OURS, out);
    }

    /// The difference of two sides under the folder, as git shows one: a line of the first that
    /// goes, `-`, and a line of the second that comes, `+`.
    static void difference(Path folder, String from, String to, PrintStream out) {
        if (!Files.isDirectory(folder.resolve(from))) {
            return;
        }
        try {
            Process git =
                    new ProcessBuilder(Archie.GIT, Archie.DIFF, "--no-index", "--", from, to)
                            .directory(folder.toFile())
                            .redirectErrorStream(true)
                            .start();
            out.print(new String(git.getInputStream().readAllBytes(), StandardCharsets.UTF_8));
            git.waitFor();
        } catch (IOException e) {
            throw new Refused(NO_GIT, e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new Refused(NO_GIT, Refused.INTERRUPTED);
        }
    }

    /// The people by their account id, as the file of the people names them.
    private Map<String, String> who() {
        return who(people);
    }

    private static Map<String, String> who(Path people) {
        Map<String, String> who = new HashMap<>();
        People.of(people).forEach((name, account) -> who.put(account, name));
        return who;
    }

    /// A person a page mentions and the file of the people does not know gets a line there, as
    /// `@First.Last`, where the site says the name. It says whether a person got a line.
    static boolean learn(Site site, Path people, String storage) {
        List<String> accounts = new ArrayList<>();
        Matcher account = ACCOUNT.matcher(storage);
        while (account.find()) {
            accounts.add(account.group(1));
        }
        return learn(site, people, accounts);
    }

    /// The same for the accounts: of the people a page mentions, or of the one who wrote a version.
    static boolean learn(Site site, Path people, List<String> accounts) {
        Map<String, String> who = who(people);
        boolean learned = false;
        for (String id : accounts) {
            if (who.containsKey(id)) {
                continue;
            }
            String name;
            try {
                name = InConfluence.person(site, USERS, id);
            } catch (Refused e) {
                // a token that may not read the people leaves the mention as its account id
                continue;
            }
            String[] words = Markdown.wordsOf(name);
            String first = words[0].replaceAll(NOT_LETTERS, "");
            String last = words[words.length - 1].replaceAll(NOT_LETTERS, "");
            if (words.length < 2 || first.isEmpty() || last.isEmpty()) {
                continue;
            }
            String handle = People.AT + first + "." + last;
            if (who.containsValue(handle)) {
                continue;
            }
            who.put(id, handle);
            People.add(people, handle, id);
            learned = true;
        }
        return learned;
    }
}
