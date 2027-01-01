package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.atlassian.Markdown.BOLD;
import static dk.mathmagicians.archie.atlassian.Markdown.FENCE;
import static dk.mathmagicians.archie.atlassian.Markdown.HEADING;
import static dk.mathmagicians.archie.atlassian.Markdown.ITEM;
import static dk.mathmagicians.archie.atlassian.Markdown.LINK;

import dk.mathmagicians.archie.Archie;
import dk.mathmagicians.archie.Refused;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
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
import java.util.stream.Stream;

/// A page's Markdown as Confluence storage format. The conventions of a page are the README's, How
/// a page is written; the storage format is held, to the byte, against the golden files of the
/// example.
final class Storage {

    /// An image: its alt text, its path or its URL, and the title that names its size, where it has
    /// one.
    private static final Pattern IMAGE =
            Pattern.compile("!\\[([^\\]]*)\\]\\(([^)\"]+?)(?:\\s+\"([^\"]*)\")?\\s*\\)");

    static final String NO_IMAGE = "%s: the image %s is no file";
    static final String NO_SIZE = "%s: the image %s names the size %s, which is none of %s: %s";
    static final String NO_WIDTH = "%s.%s is %s, and a width is a whole number";

    private static final String SEVERAL_FILES = "%s: %s names %s files under %s";
    private static final String NO_MIRRORED_FILE =
            "%s: %s is missing or empty beside the page and under %s";
    private static final String NOTHING_DRAWN =
            "%s: %s is missing beside the page, or draws nothing";

    /// what the header of a page says for two columns, its code in the right one
    static final String CODE_RIGHT = "code-right";

    static final String NO_COLUMNS = "%s: %s is %s, and the word it takes is %s";

    /// what opens a layout, a section of it, and a cell: the lines a page in columns starts with
    static final String LAYOUT_OPENS = "<ac:layout";

    static final String LAYOUT = "<ac:layout>\n%s</ac:layout>\n";
    static final String WIDE =
            "<ac:layout-section ac:type=\"single\"><ac:layout-cell>\n"
                    + "%s</ac:layout-cell></ac:layout-section>\n";
    static final String SIDE_BY_SIDE =
            "<ac:layout-section ac:type=\"two_equal\"><ac:layout-cell>\n"
                    + "%s</ac:layout-cell><ac:layout-cell>\n"
                    + "%s</ac:layout-cell></ac:layout-section>\n";

    /// What a part of a page is, for its place in a layout.
    private enum Kind {
        HEADING,
        CODE,
        TEXT
    }

    private record Block(Kind kind, StringBuilder text) {}

    private static final Pattern TO_JIRA =
            Pattern.compile("^https://[a-z0-9-]+\\.atlassian\\.net/(browse|secure|jira)/");
    private static final Pattern STATUS = Pattern.compile("\\{status:[^}]+\\}");
    private static final Pattern COLOUR = Pattern.compile(":[^:]*$");
    private static final Pattern MENTION =
            Pattern.compile("@([A-Za-z]+\\.[A-Za-z]+|[0-9A-Za-z]+:[0-9a-f-]+)");
    private static final Pattern NAMED_IN_BRACKETS = Pattern.compile("\\[\\[[^\\]]+\\]\\]");

    /// an anchor as a line holds it once its marks are escaped; group 1 is its name
    private static final Pattern ANCHOR = Markdown.anchor(escape(Markdown.ANCHOR));

    private static final Pattern DRAWING =
            Pattern.compile("^```mermaid [A-Za-z0-9][A-Za-z0-9._-]*\\.drawio$");
    private static final Pattern MIRRORED = Pattern.compile(" [A-Za-z0-9][A-Za-z0-9._-]*\\.ya?ml$");
    private static final Pattern NUMBER =
            Pattern.compile("^\\s*[-+]?(\\d+\\.?\\d*|\\.\\d+)([eE][-+]?\\d+)?");
    private static final Pattern GEOMETRY = Pattern.compile("<mx(Geometry|Point) ");

    /// the last part of a title, `Team | Topic | Page`, the name a text links the page by
    static final Pattern BEFORE_THE_LAST_PART = Pattern.compile("^.* \\| ");

    /// The names the storage format has: of its macros, of their parameters, and of its tags.
    interface Name {
        /// the attribute a macro and a parameter are named by
        String AC_NAME = "ac:name";

        /// the attributes of a link to an anchor: its anchor, and the title of the page it is on
        String AC_ANCHOR = "ac:anchor";

        String CONTENT_TITLE = "ri:content-title";
        String SPACE_KEY = "ri:space-key";

        /// of a macro
        String CODE = "code";

        String EXPAND = "expand";
        String INFO = "info";
        String WARNING = "warning";
        String STATUS = "status";
        String JIRA = "jira";
        String CHILDREN = "children";
        String ANCHOR = "anchor";

        /// of a parameter of a macro
        String TITLE = "title";

        String COLOUR = "colour";
        String LANGUAGE = "language";

        /// of the macro of Jira: its server, an issue, and the JQL of a list of issues
        String SERVER_ID = "serverId";

        String KEY = "key";
        String JQL = "jqlQuery";

        /// of a tag: the two cells of a table, and the two lists
        String TH = "th";

        String TD = "td";
        String OL = "ol";
        String UL = "ul";
    }

    /// how a macro opens, before its name, and how it closes
    static final String MACRO_OPENS = "<ac:structured-macro";

    static final String MACRO_END = "</ac:structured-macro>";
    private static final String MACRO = MACRO_OPENS + " " + Name.AC_NAME + "=\"%s\">";

    /// how a parameter of a macro opens, before its name, and how it closes
    static final String PARAMETER_OPENS = "<ac:parameter";

    static final String PARAMETER_END = "</ac:parameter>";

    /// after the name of an attribute: what it says, the end of its tag, and what the tag holds
    private static final String SAYS_AND_HOLDS = "=\"%s\">%s";

    private static final String PARAMETER =
            PARAMETER_OPENS + " " + Name.AC_NAME + SAYS_AND_HOLDS + PARAMETER_END;
    private static final String LINK_TO = "<a href=\"%s\"%s>%s</a>";

    /// how a link of Confluence opens, how it closes, and the two ends of the words it shows
    static final String LINK_OPENS = "<ac:link";

    static final String LINK_END = "</ac:link>";
    static final String LINK_BODY = "<ac:link-body>";
    static final String LINK_BODY_END = "</ac:link-body>";

    /// how a row of a table closes
    static final String ROW_END = "</tr>";

    /// the words of a link as plain text: how they open, and how they close
    static final String PLAIN_BODY = "<ac:plain-text-link-body><![CDATA[";

    static final String PLAIN_BODY_END = "]]></ac:plain-text-link-body>";

    /// a link to an anchor, as a site holds one: the anchor, the page it is on, none for the page
    /// that links, and the words of the link
    private static final String TO_AN_ANCHOR =
            LINK_OPENS
                    + " "
                    + Name.AC_ANCHOR
                    + SAYS_AND_HOLDS
                    + LINK_BODY
                    + "%s"
                    + LINK_BODY_END
                    + LINK_END;

    private static final String ON_THE_PAGE = "<ri:page " + Name.CONTENT_TITLE + "=\"%s\"/>";

    /// an element, by its tag and what it holds, and the two tags of one that holds lines
    static final String ELEMENT = "<%1$s>%2$s</%1$s>";

    static final String TAG = "<%s>";
    private static final String TAG_END = "</%s>";

    /// an item of a list, which holds the lists under it
    static final String LI = "<li>";

    static final String LI_END = "</li>";

    /// small text, as a file writes it and as a page holds it
    static final String SUB = "<sub>";

    static final String SUB_END = "</sub>";

    /// the marks of the format, as a text holds them
    static final String AMP = "&amp;";

    static final String LT = "&lt;";
    static final String GT = "&gt;";

    /// a quote as an attribute holds it
    static final String QUOT = "&quot;";

    /// what an attribute says, in its quotes, as a pattern after its name
    static final String IN_QUOTES = "=\"([^\"]*)\"";

    /// an image of the web, and one attached to the page
    private static final String OF_THE_WEB = "<ri:url ri:value=\"%s\"/>";

    private static final String ATTACHED = "<ri:attachment ri:filename=\"%s\"/>";

    /// the attribute of an image that says how wide it is shown
    private static final String WIDTH = " ac:width=\"%s\"";

    /// stands in the text for a link that is held, by its number: no name is found within a link
    private static final String MARK = "\u0001%s\u0002";

    /// how the fence that holds a JQL opens
    static final String FENCE_OF_JIRA = FENCE + "jira";

    private static String macro(String name) {
        return MACRO.formatted(name);
    }

    private static String parameter(String name, String value) {
        return PARAMETER.formatted(name, value);
    }

    private static String lastPart(String title) {
        return BEFORE_THE_LAST_PART.matcher(title).replaceFirst("");
    }

    /// A line of a code macro: what would end its CDATA is split over two.
    private static String inCdata(String line) {
        return line.replace(Kept.CDATA_END, "]]]]><![CDATA[>");
    }

    private final Map<String, String> people = new HashMap<>();
    private final Path fileOfThePeople;
    private final String jiraServer;
    private final Path mirroredFiles;

    /// How wide an image is shown, by the name its line gives the size.
    private final Map<String, Integer> sizes;

    /// The whole title of each page, by its file.
    private final Map<Path, String> titles;

    /// The title a page is named by in the text, and its whole title.
    private final Map<String, String> pages = new HashMap<>();

    /// The names of several words a text links a page by, its whole title and the last part of
    /// that, the longest first: each is a link where the text names it.
    private final List<String> named = new ArrayList<>();

    /// `pagesFolder` holds the pages, each a `.md` file whose first `# ` line is its title.
    /// `people` is the file of the people. `mirroredFiles`, which may be null, is where a file a
    /// fence names is found when it is not beside the page, a folder below it. `sizes` holds the
    /// width of an image by the name of its size.
    Storage(
            Path pagesFolder,
            Path people,
            String jiraServer,
            Path mirroredFiles,
            Map<String, Integer> sizes) {
        this.jiraServer = jiraServer;
        this.mirroredFiles = mirroredFiles;
        this.sizes = sizes;
        this.fileOfThePeople = people;
        this.people.putAll(People.of(people));
        this.titles = titles(pagesFolder);
        for (String full : titles.values()) {
            pages.put(lastPart(full), full);
            pages.put(full, full);
            // a whole title is one link, and so is its last part where that is several words
            for (String name : new LinkedHashSet<>(List.of(lastPart(full), full))) {
                if (name.contains(" ")) {
                    int at = named.size();
                    while (at > 0 && named.get(at - 1).length() < name.length()) {
                        at--;
                    }
                    named.add(at, name);
                }
            }
        }
    }

    /// A person the page of Confluence mentions is known from here on, as a pull learns one: a
    /// mention the page holds stays a mention where the file is rendered. It says whether a person
    /// was learned.
    boolean learn(Site site, String held) {
        if (!Pull.learn(site, fileOfThePeople, held)) {
            return false;
        }
        people.putAll(People.of(fileOfThePeople));
        return true;
    }

    /// The person of an account, as a page names one: learned from the site where the file of the
    /// people does not know the account, and the account itself where the site does not say.
    String who(Site site, String account) {
        if (Pull.learn(site, fileOfThePeople, List.of(account))) {
            people.putAll(People.of(fileOfThePeople));
        }
        return people.entrySet().stream()
                .filter(person -> person.getValue().equals(account))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(People.AT + account);
    }

    /// The sizes as the settings name them, each with its width as a number: what a push and a pull
    /// both take. A width that is no whole number is refused with its setting.
    static Map<String, Integer> sizes(Map<String, String> named) {
        Map<String, Integer> sizes = new LinkedHashMap<>();
        named.forEach(
                (name, width) -> {
                    if (!width.matches("[1-9][0-9]{0,5}")) {
                        throw new Refused(NO_WIDTH, Confluence.SIZES, name, width);
                    }
                    sizes.put(name, Integer.valueOf(width));
                });
        return sizes;
    }

    /// The file of each page by its whole title, as the file names it: from its own folder.
    Map<String, String> files(Path file) {
        Path folder = file.toAbsolutePath().normalize().getParent();
        Map<String, String> files = new HashMap<>();
        titles.forEach((page, title) -> files.putIfAbsent(title, Archie.path(folder, page)));
        return files;
    }

    private static Map<Path, String> titles(Path pagesFolder) {
        Map<Path, String> titles = new LinkedHashMap<>();
        try (Stream<Path> files = Files.walk(pagesFolder)) {
            for (Path file :
                    files.filter(f -> f.toString().endsWith(Pages.MD) && Files.isRegularFile(f))
                            .sorted()
                            .toList()) {
                Text.lines(file).stream()
                        .filter(line -> line.startsWith(Pages.TITLE))
                        .findFirst()
                        .ifPresent(
                                line ->
                                        titles.put(
                                                file.toAbsolutePath().normalize(),
                                                line.substring(Pages.TITLE.length())));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return titles;
    }

    /// The page of the file as storage format. A drawing the page names stays a line `@@DRAWIO@@`,
    /// and the day a mirrored file was generated `@@GENERATED@@`: a push fills them in.
    String render(Path file) {
        List<String> lines = Text.lines(file);
        checkImages(file, lines);
        String columns = Pages.header(file, Pages.COLUMNS);
        if (!columns.isEmpty() && !columns.equals(CODE_RIGHT)) {
            throw new Refused(NO_COLUMNS, file, Pages.COLUMNS, columns, CODE_RIGHT);
        }
        Page page = new Page(file);
        page.render(Markdown.shown(lines));
        return columns.isEmpty() ? page.topToBottom() : page.inColumns();
    }

    /// Lines of the file as storage format, top to bottom: what a block of the page says by itself,
    /// for a pull to compare with the block Confluence holds.
    String render(Path file, List<String> lines) {
        Page page = new Page(file);
        page.render(Markdown.shown(lines));
        return page.topToBottom();
    }

    /// What a push writes of a page: the storage format of its file, with each element the page
    /// holds that says the same left as Confluence holds it, and what it loses.
    Kept.Written kept(String held, String rendered) {
        return Kept.of(held, rendered, sizes, pages);
    }

    /// The paths the page names its images by, as written; an image named by its URL is none.
    static List<String> namedImages(List<String> lines) {
        List<String> paths = new ArrayList<>();
        boolean inCode = false;
        for (String line : Markdown.shown(lines)) {
            if (line.startsWith(FENCE)) {
                inCode = !inCode;
                continue;
            }
            if (inCode) {
                continue;
            }
            Matcher image = IMAGE.matcher(line);
            while (image.find()) {
                String path = image.group(2);
                if (!Markdown.web(path)) {
                    paths.add(path);
                }
            }
        }
        return paths;
    }

    private static void checkImages(Path file, List<String> lines) {
        Path folder = file.toAbsolutePath().getParent();
        Set<String> names = new HashSet<>();
        for (String path : new TreeSet<>(namedImages(lines))) {
            if (!Files.isRegularFile(folder.resolve(path))) {
                throw new Refused(NO_IMAGE, file, path);
            }
            String name = path.substring(path.lastIndexOf('/') + 1);
            if (!names.add(name)) {
                throw new Refused(file + ": two images are named " + name);
            }
        }
    }

    /// One page while it is rendered: what is open, a paragraph, a list, a table, a panel, a fence.
    private final class Page {

        private final Path file;
        private final Path folder;

        /// The page in the order it is written: a heading and a code block each a block of its own,
        /// and what stands between them one block of text. `out` is the block being written.
        private final List<Block> blocks = new ArrayList<>();

        private StringBuilder out;
        private String own = "";
        private String ownFull = "";
        private boolean noLink;
        private String paragraph = "";

        /// the lines of the quote that is open, without their marks
        private final List<String> quote = new ArrayList<>();

        /// what a quote holds is a page within its page: it has no header and no title of its own
        private final boolean within;

        private final List<String> lists = new ArrayList<>();
        private boolean inTable;
        private boolean headerColumn;

        Page(Path file) {
            this(file, false);
        }

        private Page(Path file, boolean within) {
            this.file = file;
            this.folder = file.toAbsolutePath().getParent();
            this.within = within;
            begin(Kind.TEXT);
        }

        private void begin(Kind kind) {
            out = new StringBuilder();
            blocks.add(new Block(kind, out));
        }

        /// The page as it is written, one block under the other.
        String topToBottom() {
            StringBuilder page = new StringBuilder();
            blocks.forEach(block -> page.append(block.text()));
            return page.toString();
        }

        /// The page in a layout: what stands before a code block is the left of two columns, and
        /// the code blocks that follow it the right; what no code block follows is as wide as the
        /// page. A page without such a pair has no layout.
        String inColumns() {
            List<Block> written = blocks.stream().filter(block -> !block.text().isEmpty()).toList();
            StringBuilder sections = new StringBuilder();
            StringBuilder wide = new StringBuilder();
            boolean sideBySide = false;
            int at = 0;
            while (at < written.size()) {
                Block block = written.get(at++);
                boolean explains =
                        block.kind() == Kind.TEXT
                                && at < written.size()
                                && written.get(at).kind() == Kind.CODE;
                if (!explains) {
                    wide.append(block.text());
                    continue;
                }
                StringBuilder code = new StringBuilder();
                while (at < written.size() && written.get(at).kind() == Kind.CODE) {
                    code.append(written.get(at++).text());
                }
                if (!wide.isEmpty()) {
                    sections.append(WIDE.formatted(wide));
                    wide.setLength(0);
                }
                sections.append(SIDE_BY_SIDE.formatted(block.text(), code));
                sideBySide = true;
            }
            if (!sideBySide) {
                return topToBottom();
            }
            if (!wide.isEmpty()) {
                sections.append(WIDE.formatted(wide));
            }
            return LAYOUT.formatted(sections);
        }

        void render(List<String> lines) {
            boolean header = false;
            boolean titled = within;
            boolean inCode = false;
            boolean mirrored = false;
            boolean inJira = false;
            boolean inDrawing = false;
            boolean opening = false;
            int number = 0;
            for (String line : lines) {
                number++;
                if (opening) {
                    // the macro names its title before its body, and the title is the next line
                    opening = false;
                    Matcher summary = Markdown.SUMMARY_OF.matcher(line);
                    boolean named = summary.matches();
                    print(
                            macro(Name.EXPAND)
                                    + (named ? parameter(Name.TITLE, escape(summary.group(1))) : "")
                                    + Kept.BODY);
                    if (named) {
                        continue;
                    }
                }
                if (number == 1 && !within && line.equals(Pages.HEADER)) {
                    header = true;
                } else if (header) {
                    header = !line.equals(Pages.HEADER);
                } else if (inJira && line.startsWith(FENCE)) {
                    inJira = false;
                } else if (inJira) {
                    if (!line.isEmpty()) {
                        issues(line);
                    }
                } else if (inDrawing) {
                    inDrawing = !line.startsWith(FENCE);
                } else if (!inCode && DRAWING.matcher(line).matches()) {
                    closeAll();
                    drawing(line.substring(11));
                    inDrawing = true;
                } else if (!inCode && line.startsWith(FromStorage.DRAWIO)) {
                    closeAll();
                    String name = line.substring(FromStorage.DRAWIO.length());
                    if (beside(name)) {
                        drawing(name);
                    } else {
                        print(String.join(Push.BETWEEN, Push.DRAWING, name));
                    }
                    inDrawing = true;
                } else if (!inCode && line.equals(FENCE_OF_JIRA)) {
                    closeAll();
                    inJira = true;
                } else if (inCode && line.startsWith(FENCE)) {
                    print("]]></ac:plain-text-body>" + MACRO_END);
                    begin(Kind.TEXT);
                    inCode = false;
                    mirrored = false;
                } else if (inCode) {
                    if (!mirrored) {
                        print(inCdata(line));
                    }
                } else if (line.startsWith(FENCE)) {
                    closeAll();
                    mirrored = fence(line.substring(3));
                    inCode = true;
                } else if (line.equals(Markdown.FOLD)) {
                    closeAll();
                    opening = true;
                } else if (line.equals(Markdown.FOLD_END)) {
                    closeAll();
                    print(Kept.BODY_END + MACRO_END);
                } else if (line.startsWith(Pages.TITLE) && !titled) {
                    titled = true;
                    ownFull = line.substring(Pages.TITLE.length());
                    own = lastPart(ownFull);
                } else if (HEADING.matcher(line).matches()) {
                    closeAll();
                    int level = line.indexOf(' ');
                    noLink = true;
                    begin(Kind.HEADING);
                    print(ELEMENT.formatted("h" + level, inline(line.substring(level + 1))));
                    noLink = false;
                    begin(Kind.TEXT);
                    if (Markdown.PLACED.matcher(line).replaceAll("").matches("^#+ Pages$")) {
                        print(
                                macro(Name.CHILDREN)
                                        + parameter("all", String.valueOf(true))
                                        + MACRO_END);
                    }
                } else if (line.startsWith(Markdown.BAR)) {
                    flushParagraph();
                    closeLists();
                    row(line);
                } else if (ITEM.matcher(line).matches()) {
                    flushParagraph();
                    closeTable();
                    item(line);
                } else if (Markdown.blank(line)) {
                    closeAll();
                } else if (Markdown.quoted(line)) {
                    if (quote.isEmpty()) {
                        closeAll();
                    }
                    quote.add(Markdown.unquoted(line));
                } else if (!lists.isEmpty() && line.startsWith(" ")) {
                    print(" " + inline(line.replaceFirst("^ +", "")));
                } else {
                    closeQuote();
                    closeLists();
                    closeTable();
                    String shown = Markdown.shown(line);
                    paragraph = paragraph.isEmpty() ? shown : paragraph + " " + shown;
                }
            }
            closeAll();
        }

        private void print(String line) {
            out.append(line).append('\n');
        }

        /// A fence ```jira: the issues of its JQL, as a table of Jira's.
        private void issues(String jql) {
            print(
                    macro(Name.JIRA)
                            + parameter("server", "System Jira")
                            + parameter(Name.SERVER_ID, jiraServer)
                            + parameter("columns", "key,summary,assignee,status,due")
                            + parameter("maximumIssues", "50")
                            + parameter(Name.JQL, escape(jql))
                            + MACRO_END);
        }

        /// Opens the code macro of a fence, and says whether the fence mirrors a file: then the
        /// file's content is the body, and the lines of the fence are left out.
        private boolean fence(String opened) {
            begin(Kind.CODE);
            String language = opened;
            String path = "";
            Matcher mirrors = MIRRORED.matcher(language);
            if (mirrors.find()) {
                path = language.substring(mirrors.start() + 1);
                language = language.substring(0, mirrors.start());
            }
            language = Markdown.language(language);
            List<String> content = path.isEmpty() ? List.of() : mirror(path);
            out.append(macro(Name.CODE));
            if (language.equals(Markdown.MERMAID)) {
                out.append(parameter(Name.TITLE, language));
            } else if (language.matches("^(bash|java|json|xml|yaml|sql)$")) {
                out.append(parameter(Name.LANGUAGE, language));
            }
            if (!path.isEmpty()) {
                out.append(parameter(Name.TITLE, path));
            }
            out.append("<ac:plain-text-body><![CDATA[");
            content.forEach(this::print);
            return !path.isEmpty();
        }

        /// The file a fence names, beside the page or else in a folder of the mirrored files: its
        /// lines, after the warning panel that says the page shows a generated copy.
        private List<String> mirror(String path) {
            List<String> lines = Text.linesOrNone(folder.resolve(path));
            if (lines.isEmpty() && mirroredFiles != null) {
                List<Path> found = new ArrayList<>();
                try (Stream<Path> folders = Files.list(mirroredFiles)) {
                    folders.sorted()
                            .map(below -> below.resolve(path))
                            .filter(Files::isRegularFile)
                            .forEach(found::add);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
                if (found.size() > 1) {
                    throw new Refused(SEVERAL_FILES, file, path, found.size(), mirroredFiles);
                }
                if (found.size() == 1) {
                    lines = Text.lines(found.get(0));
                }
            }
            if (lines.isEmpty()) {
                throw new Refused(NO_MIRRORED_FILE, file, path, mirroredFiles);
            }
            String status = "";
            List<String> content = new ArrayList<>();
            for (String line : lines) {
                if (status.isEmpty() && line.startsWith("status:")) {
                    status = line.replaceFirst("^status: *", "");
                }
                content.add(inCdata(line));
            }
            out.append(
                    macro(Name.WARNING) + "<ac:rich-text-body><p><strong>AUTOMATICALLY GENERATED");
            if (!status.isEmpty()) {
                out.append(" · STATUS ").append(status.toUpperCase(Locale.ROOT));
            }
            print(
                    " · GENERATED "
                            + Plan.GENERATED
                            + " · DO NOT EDIT HERE</strong></p></ac:rich-text-body>"
                            + MACRO_END);
            return content;
        }

        /// Whether the file of a drawing is beside the page: one that is on the page only has none.
        private boolean beside(String name) {
            try {
                return Files.isRegularFile(folder.resolve(name));
            } catch (InvalidPathException e) {
                return false;
            }
        }

        /// The line a push turns into the macro of draw.io: the file, its checksum, and the width
        /// and the height of what it draws.
        private void drawing(String path) {
            Path drawn = folder.resolve(path);
            double left = 0;
            double top = 0;
            double right = 0;
            double bottom = 0;
            boolean any = false;
            for (String line : Text.linesOrNone(drawn)) {
                if (!GEOMETRY.matcher(line).find() || line.contains("relative=\"1\"")) {
                    continue;
                }
                double x = number(attribute(line, "x"));
                double y = number(attribute(line, "y"));
                double width = number(attribute(line, "width"));
                double height = number(attribute(line, "height"));
                left = any ? Math.min(left, x) : x;
                top = any ? Math.min(top, y) : y;
                right = any ? Math.max(right, x + width) : x + width;
                bottom = any ? Math.max(bottom, y + height) : y + height;
                any = true;
            }
            if (!any) {
                throw new Refused(NOTHING_DRAWN, file, path);
            }
            print(
                    String.join(
                            Push.BETWEEN,
                            Push.DRAWING,
                            path,
                            String.valueOf(Checksum.of(drawn)),
                            String.valueOf((long) (right - left + 2)),
                            String.valueOf((long) (bottom - top + 2))));
        }

        private static String attribute(String line, String name) {
            Matcher attribute = Pattern.compile(" " + name + IN_QUOTES).matcher(line);
            return attribute.find() ? attribute.group(1) : "";
        }

        private static double number(String text) {
            Matcher number = NUMBER.matcher(text);
            return number.find() ? Double.parseDouble(number.group().strip()) : 0;
        }

        /// The quote that is open, as one info panel: its lines are rendered as a page is, so it
        /// holds its paragraphs, its lists, and its code blocks.
        private void closeQuote() {
            if (!quote.isEmpty()) {
                Page held = new Page(file, true);
                held.own = own;
                held.ownFull = ownFull;
                held.render(quote);
                quote.clear();
                print(
                        macro(Name.INFO)
                                + Kept.BODY
                                + held.topToBottom().stripTrailing()
                                + Kept.BODY_END
                                + MACRO_END);
            }
        }

        private void flushParagraph() {
            closeQuote();
            if (!paragraph.isEmpty()) {
                print("<p>" + inline(paragraph) + "</p>");
                paragraph = "";
            }
        }

        private void closeLists() {
            closeListsDeeperThan(0);
        }

        private void closeListsDeeperThan(int level) {
            while (lists.size() > level) {
                print(LI_END + TAG_END.formatted(lists.remove(lists.size() - 1)));
            }
        }

        private void closeTable() {
            if (inTable) {
                print(Plan.TABLE_END);
                inTable = false;
                headerColumn = false;
            }
        }

        private void closeAll() {
            flushParagraph();
            closeLists();
            closeTable();
        }

        private void row(String written) {
            String line = Markdown.row(written);
            if (inTable && Markdown.SEPARATOR.matcher(line).matches() && line.contains("-")) {
                return;
            }
            String tag = Name.TD;
            if (!inTable) {
                print(Plan.TABLE);
                inTable = true;
                tag = Name.TH;
                // a header row that is empty: the first column is the header
                if (line.matches("^[| \\t]*$")) {
                    headerColumn = true;
                    return;
                }
            }
            String[] cells = line.isEmpty() ? new String[0] : line.split("\\|", -1);
            out.append("<tr>");
            for (int i = 0; i < cells.length; i++) {
                String cell = Markdown.cell(cells[i], Markdown.BAR);
                if (headerColumn) {
                    tag = i == 0 ? Name.TH : Name.TD;
                }
                out.append(ELEMENT.formatted(tag, inline(cell)));
            }
            print(ROW_END);
        }

        private void item(String written) {
            int indent = 0;
            while (written.charAt(indent) == ' ') {
                indent++;
            }
            String line = written.substring(indent);
            String type;
            if (line.startsWith("-")) {
                type = Name.UL;
                line = Markdown.bulleted(line);
            } else {
                type = Name.OL;
                line = Markdown.numbered(line);
            }
            int level = indent / 2 + 1;
            closeListsDeeperThan(level);
            if (lists.size() == level) {
                print(LI_END);
            }
            while (lists.size() < level) {
                lists.add(type);
                print(TAG.formatted(type));
            }
            print(LI + inline(line));
        }

        /// A line of text: `code` as it stands, the rest with its images, links, and marks.
        private String inline(String text) {
            String[] parts = text.split("`", -1);
            StringBuilder inline = new StringBuilder();
            for (int i = 0; i < parts.length; i++) {
                inline.append(
                        i % 2 == 0
                                ? span(escape(parts[i]))
                                : "<code>" + escape(parts[i]) + "</code>");
            }
            return inline.toString();
        }

        /// The text with its images: an image is written as it is, the text between as words.
        private String span(String text) {
            StringBuilder span = new StringBuilder();
            String rest = text;
            Matcher image = IMAGE.matcher(rest);
            while (image.find()) {
                String alt = image.group(1).replace("\"", QUOT);
                String path = image.group(2);
                String shown =
                        Markdown.web(path)
                                ? OF_THE_WEB.formatted(path)
                                : ATTACHED.formatted(path.substring(path.lastIndexOf('/') + 1));
                span.append(anchored(rest.substring(0, image.start())))
                        .append("<ac:image ac:alt=\"")
                        .append(alt)
                        .append("\"")
                        .append(width(path, image.group(3)))
                        .append(">")
                        .append(shown)
                        .append("</ac:image>");
                rest = rest.substring(image.end());
                image = IMAGE.matcher(rest);
            }
            return span.append(anchored(rest)).toString();
        }

        /// The text with its anchors: an anchor is the macro in its place, the text between as
        /// words. The name is the one parameter of the macro, which has no name of its own.
        private String anchored(String text) {
            StringBuilder anchored = new StringBuilder();
            Matcher anchor = ANCHOR.matcher(text);
            int from = 0;
            while (anchor.find()) {
                anchored.append(words(text.substring(from, anchor.start())))
                        .append(macro(Name.ANCHOR))
                        .append(parameter("", anchor.group(1)))
                        .append(MACRO_END);
                from = anchor.end();
            }
            return anchored.append(words(text.substring(from))).toString();
        }

        /// The width of the size an image names, as the attribute of its tag, and nothing where it
        /// names none. A height is never written, so the picture keeps its ratio.
        private String width(String path, String size) {
            if (size == null) {
                return "";
            }
            if (!sizes.containsKey(size)) {
                throw new Refused(
                        NO_SIZE,
                        file,
                        path,
                        size,
                        Confluence.SIZES,
                        Refused.listed(sizes.keySet()));
            }
            return WIDTH.formatted(sizes.get(size));
        }

        private String words(String text) {
            StringBuilder linked = new StringBuilder();
            String rest = text;
            Matcher link = LINK.matcher(rest);
            while (link.find()) {
                String written = link.group();
                int middle = written.indexOf("](");
                String url = Markdown.leadsTo(written);
                String label = written.substring(1, middle);
                linked.append(linkPages(rest.substring(0, link.start())));
                // a link to Jira, an issue or a board, is a smart link: Confluence shows what it
                // leads to
                linked.append(
                        TO_JIRA.matcher(url).find()
                                ? LINK_TO.formatted(url, " data-card-appearance=\"inline\"", url)
                                : link(url, label));
                rest = rest.substring(link.end());
                link = LINK.matcher(rest);
            }
            String words =
                    linked.append(linkPages(rest))
                            .toString()
                            .replace(escape(SUB), SUB)
                            .replace(escape(SUB_END), SUB_END);
            Matcher status = STATUS.matcher(words);
            while (status.find()) {
                String label = words.substring(status.start() + 8, status.end() - 1);
                String colour = "";
                Matcher coloured = COLOUR.matcher(label);
                if (coloured.find()) {
                    colour = label.substring(coloured.start() + 1);
                    label = label.substring(0, coloured.start());
                }
                words =
                        words.substring(0, status.start())
                                + macro(Name.STATUS)
                                + parameter(Name.TITLE, label)
                                + (colour.isEmpty() ? "" : parameter(Name.COLOUR, colour))
                                + MACRO_END
                                + words.substring(status.end());
                status = STATUS.matcher(words);
            }
            Matcher bold = BOLD.matcher(words);
            while (bold.find()) {
                words =
                        words.substring(0, bold.start())
                                + "<strong>"
                                + words.substring(bold.start() + 2, bold.end() - 2)
                                + "</strong>"
                                + words.substring(bold.end());
                bold = BOLD.matcher(words);
            }
            return mentions(words);
        }

        /// A link with its words: to an anchor of this page, or of another page, a link to that
        /// anchor; any other as it is typed.
        private String link(String url, String label) {
            String names = Markdown.namedIn(url);
            String title = names == null ? null : titled(unescape(names));
            if (title == null) {
                return LINK_TO.formatted(url, "", label);
            }
            String page = title.isEmpty() ? "" : ON_THE_PAGE.formatted(inAnAttribute(title));
            return TO_AN_ANCHOR.formatted(Markdown.anchorIn(url), page, label);
        }

        /// The whole title of the page a link to an anchor names, empty for this page: the title of
        /// the file it names from the folder of this one, or what it names where that is no file,
        /// as a pull names a page no file holds. null for a file that is no page, and for an
        /// address: of the web, or a path, which is what holds a slash.
        private String titled(String names) {
            if (names.isEmpty()) {
                return "";
            }
            Path named = Anchors.named(file, names);
            String title = named == null ? null : titles.get(named);
            if (title != null
                    || Markdown.web(names)
                    || names.endsWith(Pages.MD)
                    || names.indexOf('/') >= 0) {
                return title;
            }
            return named != null && Files.exists(named) ? null : Markdown.asThePageHasIt(names);
        }

        /// A page of the mirror named in the text is a link to it: `[[Title]]` always, and a title
        /// of several words as it stands. A heading, and the page itself, stay text.
        private String linkPages(String text) {
            if (noLink) {
                return text;
            }
            List<String> held = new ArrayList<>();
            StringBuilder marked = new StringBuilder();
            String rest = text;
            Matcher brackets = NAMED_IN_BRACKETS.matcher(rest);
            while (brackets.find()) {
                String name = rest.substring(brackets.start() + 2, brackets.end() - 2);
                marked.append(rest, 0, brackets.start());
                // a whole title names its page as its last part does
                if (name.equals(pages.get(lastPart(name)))) {
                    name = lastPart(name);
                }
                if (pages.containsKey(name)) {
                    held.add(pageLink(name));
                    marked.append(MARK.formatted(held.size()));
                } else {
                    marked.append(name);
                }
                rest = rest.substring(brackets.end());
                brackets = NAMED_IN_BRACKETS.matcher(rest);
            }
            rest = marked + rest;
            for (String name : named) {
                if (name.equals(own) || name.equals(ownFull)) {
                    continue;
                }
                marked = new StringBuilder();
                int at;
                while ((at = rest.indexOf(name)) >= 0) {
                    int end = at + name.length();
                    boolean startsAWord = at == 0 || !isWordCharacter(rest.charAt(at - 1));
                    boolean endsAWord = end == rest.length() || !isWordCharacter(rest.charAt(end));
                    if (startsAWord && endsAWord) {
                        held.add(pageLink(name));
                        marked.append(rest, 0, at);
                        marked.append(MARK.formatted(held.size()));
                    } else {
                        marked.append(rest, 0, end);
                    }
                    rest = rest.substring(end);
                }
                rest = marked + rest;
            }
            for (int k = 1; k <= held.size(); k++) {
                String mark = MARK.formatted(k);
                int at = rest.indexOf(mark);
                rest = rest.substring(0, at) + held.get(k - 1) + rest.substring(at + mark.length());
            }
            return rest;
        }

        private static boolean isWordCharacter(char c) {
            return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9');
        }

        private String pageLink(String name) {
            return LINK_OPENS
                    + ">"
                    + ON_THE_PAGE.formatted(inAnAttribute(pages.get(name)))
                    + PLAIN_BODY
                    + name
                    + PLAIN_BODY_END
                    + LINK_END;
        }

        /// `@First.Last` is a mention of the person the file of the people names, and `@<account
        /// id>` of that account.
        private String mentions(String text) {
            StringBuilder mentioned = new StringBuilder();
            Matcher mention = MENTION.matcher(text);
            int from = 0;
            while (mention.find()) {
                String name = mention.group();
                String account = people.get(name);
                if (account == null && name.contains(":")) {
                    account = name.substring(1);
                }
                mentioned.append(text, from, mention.start());
                mentioned.append(
                        account == null
                                ? name
                                : "<ac:link><ri:user ri:account-id=\""
                                        + account
                                        + "\"/></ac:link>");
                from = mention.end();
            }
            return mentioned.append(text.substring(from)).toString();
        }
    }

    static String escape(String text) {
        return text.replace("&", AMP).replace("<", LT).replace(">", GT);
    }

    /// The text as an attribute holds it: a quote would close the attribute.
    static String inAnAttribute(String text) {
        return escape(text).replace("\"", QUOT);
    }

    /// The text as it is typed, of what `escape` made of it.
    private static String unescape(String text) {
        return text.replace(LT, "<").replace(GT, ">").replace(AMP, "&");
    }
}
