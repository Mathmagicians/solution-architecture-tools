package dk.mathmagicians.archtool.atlassian;

import dk.mathmagicians.archtool.Refused;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/// The pages of a folder as a tree: one `.md` file in the folder is the root page, a folder below
/// it is a page, `<folder>/<folder>.md`, with the other files and folders in it as its children. A
/// file opens with a header between two lines `---`, which names the page of Confluence it is.
final class Pages {

    private static final String MD = ".md";
    private static final String HEADER = "---";
    private static final String TITLE = "# ";

    /// the keys of the header of a file
    static final String ID = "confluence-id";

    static final String WIDTH = "confluence-width";
    private static final String SYNC = "confluence-sync";

    /// what `confluence-sync` says of a page a tree of its own hangs on: the page stays as it is
    private static final String CHILDREN = "children";

    private static final String ONE_ROOT = "%s holds one root page, a single .md file";
    private static final String NO_PAGE = "%s has no page: %s is missing";
    private static final String NO_TITLE =
            "no title, a first line after the header starting with '# ': %s";
    private static final String TWICE = "a title names one page: %s";

    /// A page of the folder: its file, the file of its parent, none for the root page and for a
    /// page a tree hangs on, and its title.
    record Page(Path file, Path parent, boolean hangs, String title) {
        boolean isRoot() {
            return parent == null && !hangs;
        }
    }

    private Pages() {}

    /// The pages of the folder, a parent before its children.
    static List<Page> of(Path folder) {
        List<Path> roots = files(folder).stream().filter(Pages::isPage).toList();
        if (roots.size() != 1) {
            throw new Refused(ONE_ROOT, folder);
        }
        Path root = roots.get(0);
        List<Page> pages = new ArrayList<>();
        pages.add(new Page(root, null, false, title(root)));
        for (Path sub : files(folder)) {
            if (Files.isDirectory(sub)) {
                Path page = pageOf(sub);
                boolean hangs = Files.isRegularFile(page) && CHILDREN.equals(header(page, SYNC));
                walk(sub, hangs ? null : root, hangs, pages);
            }
        }
        Set<String> titles = new HashSet<>();
        for (Page page : pages) {
            if (page.title().isEmpty()) {
                throw new Refused(NO_TITLE, page.file());
            }
            if (!titles.add(page.title())) {
                throw new Refused(TWICE, page.title());
            }
        }
        return pages;
    }

    private static void walk(Path folder, Path parent, boolean hangs, List<Page> pages) {
        Path page = pageOf(folder);
        if (!Files.isRegularFile(page)) {
            throw new Refused(NO_PAGE, folder, page.getFileName());
        }
        pages.add(new Page(page, parent, hangs, title(page)));
        List<Path> files = files(folder);
        for (Path file : files) {
            if (isPage(file) && !file.equals(page)) {
                pages.add(new Page(file, page, false, title(file)));
            }
        }
        for (Path sub : files) {
            if (Files.isDirectory(sub)) {
                walk(sub, page, false, pages);
            }
        }
    }

    private static Path pageOf(Path folder) {
        return folder.resolve(folder.getFileName() + MD);
    }

    private static boolean isPage(Path file) {
        return file.getFileName().toString().endsWith(MD) && Files.isRegularFile(file);
    }

    /// What a folder holds, by name, without what a name hides with a dot.
    private static List<Path> files(Path folder) {
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(file -> !file.getFileName().toString().startsWith("."))
                    .sorted(
                            (a, b) ->
                                    a.getFileName()
                                            .toString()
                                            .compareTo(b.getFileName().toString()))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// The title of a page: its first line after the header, where that line starts with `# `.
    static String title(Path file) {
        List<String> lines = Text.lines(file);
        int at = body(lines);
        return at < lines.size() && lines.get(at).startsWith(TITLE)
                ? lines.get(at).substring(TITLE.length())
                : "";
    }

    /// Where the header of a file ends and its page starts.
    static int body(List<String> lines) {
        if (lines.isEmpty() || !lines.get(0).equals(HEADER)) {
            return 0;
        }
        int at = 1;
        while (at < lines.size() && !lines.get(at).equals(HEADER)) {
            at++;
        }
        return Math.min(at + 1, lines.size());
    }

    /// The value the header of a file gives a key, empty where it gives none.
    static String header(Path file, String key) {
        List<String> lines = Text.lines(file);
        for (int at = 1; at < body(lines) - 1; at++) {
            String[] words = lines.get(at).strip().split("\\s+");
            if (words.length > 1 && words[0].equals(key + ":")) {
                return words[1];
            }
        }
        return "";
    }
}
