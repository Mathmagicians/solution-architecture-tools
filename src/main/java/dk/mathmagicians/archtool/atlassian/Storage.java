package dk.mathmagicians.archtool.atlassian;

import dk.mathmagicians.archtool.Refused;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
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

    private static final Pattern IMAGE = Pattern.compile("!\\[[^\\]]*\\]\\([^)]+\\)");
    private static final Pattern LINK = Pattern.compile("\\[[^\\]]+\\]\\([^)]+\\)");
    private static final Pattern TO_JIRA =
            Pattern.compile("^https://[a-z0-9-]+\\.atlassian\\.net/(browse|secure|jira)/");
    private static final Pattern STATUS = Pattern.compile("\\{status:[^}]+\\}");
    private static final Pattern COLOUR = Pattern.compile(":[^:]*$");
    private static final Pattern BOLD = Pattern.compile("\\*\\*[^*]+\\*\\*");
    private static final Pattern MENTION =
            Pattern.compile("@([A-Za-z]+\\.[A-Za-z]+|[0-9A-Za-z]+:[0-9a-f-]+)");
    private static final Pattern NAMED_IN_BRACKETS = Pattern.compile("\\[\\[[^\\]]+\\]\\]");
    private static final Pattern DRAWING =
            Pattern.compile("^```mermaid [A-Za-z0-9][A-Za-z0-9._-]*\\.drawio$");
    private static final Pattern MIRRORED = Pattern.compile(" [A-Za-z0-9][A-Za-z0-9._-]*\\.ya?ml$");
    private static final Pattern HEADING = Pattern.compile("^#+ .*");
    private static final Pattern ITEM = Pattern.compile("^ *(-|[0-9]+\\.) .*");
    private static final Pattern SEPARATOR = Pattern.compile("^[-:| ]+$");
    private static final Pattern NUMBER =
            Pattern.compile("^\\s*[-+]?(\\d+\\.?\\d*|\\.\\d+)([eE][-+]?\\d+)?");
    private static final Pattern GEOMETRY = Pattern.compile("<mx(Geometry|Point) ");
    private static final String ESCAPED_PIPE = "\u001c";

    private final Map<String, String> people = new HashMap<>();
    private final String jiraServer;
    private final Path mirroredFiles;

    /// The title a page is named by in the text, and its whole title.
    private final Map<String, String> pages = new HashMap<>();

    /// The titles of several words, the longest first: each is a link where the text names it.
    private final List<String> named = new ArrayList<>();

    /// `pagesFolder` holds the pages, each a `.md` file whose first `# ` line is its title.
    /// `people` names a person per line, the name, a tab, the account id. `mirroredFiles`, which
    /// may be null, is where a file a fence names is found when it is not beside the page, a folder
    /// below it.
    Storage(Path pagesFolder, Path people, String jiraServer, Path mirroredFiles) {
        this.jiraServer = jiraServer;
        this.mirroredFiles = mirroredFiles;
        for (String line : Text.linesOrNone(people)) {
            String[] fields = line.split("\t", -1);
            if (fields.length == 2) {
                this.people.put(fields[0], fields[1]);
            }
        }
        for (String full : titles(pagesFolder)) {
            String name = full.replaceFirst("^.* \\| ", "");
            pages.put(name, full);
            // a title whose last part is one word is named in the text by the whole title
            if (!name.contains(" ") && !name.equals(full)) {
                name = full;
                pages.put(name, full);
            }
            if (name.contains(" ")) {
                int at = named.size();
                while (at > 0 && named.get(at - 1).length() < name.length()) {
                    at--;
                }
                named.add(at, name);
            }
        }
    }

    private static List<String> titles(Path pagesFolder) {
        List<String> titles = new ArrayList<>();
        try (Stream<Path> files = Files.walk(pagesFolder)) {
            for (Path file :
                    files.filter(f -> f.toString().endsWith(".md") && Files.isRegularFile(f))
                            .sorted()
                            .toList()) {
                Text.lines(file).stream()
                        .filter(line -> line.startsWith("# "))
                        .findFirst()
                        .ifPresent(line -> titles.add(line.substring(2)));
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
        return new Page(file).render(lines);
    }

    /// The paths the page names its images by, as written; an image named by its URL is none.
    static List<String> namedImages(List<String> lines) {
        List<String> paths = new ArrayList<>();
        boolean inCode = false;
        for (String line : lines) {
            if (line.startsWith("```")) {
                inCode = !inCode;
                continue;
            }
            if (inCode) {
                continue;
            }
            Matcher image = IMAGE.matcher(line);
            while (image.find()) {
                String link = image.group();
                String path = link.substring(link.indexOf("](") + 2, link.length() - 1);
                if (!path.matches("^https?:.*")) {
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
                throw new Refused(file + ": the image " + path + " is no file");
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
        private final StringBuilder out = new StringBuilder();
        private String own = "";
        private String ownFull = "";
        private boolean noLink;
        private String paragraph = "";
        private boolean inQuote;
        private String quote = "";
        private final List<String> lists = new ArrayList<>();
        private boolean inTable;
        private boolean headerColumn;

        Page(Path file) {
            this.file = file;
            this.folder = file.toAbsolutePath().getParent();
        }

        String render(List<String> lines) {
            boolean header = false;
            boolean titled = false;
            boolean inCode = false;
            boolean mirrored = false;
            boolean inJira = false;
            boolean inDrawing = false;
            int number = 0;
            for (String line : lines) {
                number++;
                if (number == 1 && line.equals("---")) {
                    header = true;
                } else if (header) {
                    header = !line.equals("---");
                } else if (inJira && line.startsWith("```")) {
                    inJira = false;
                } else if (inJira) {
                    if (!line.isEmpty()) {
                        issues(line);
                    }
                } else if (inDrawing) {
                    inDrawing = !line.startsWith("```");
                } else if (!inCode && DRAWING.matcher(line).matches()) {
                    closeAll();
                    drawing(line.substring(11));
                    inDrawing = true;
                } else if (!inCode && line.equals("```jira")) {
                    closeAll();
                    inJira = true;
                } else if (inCode && line.startsWith("```")) {
                    print("]]></ac:plain-text-body></ac:structured-macro>");
                    inCode = false;
                    mirrored = false;
                } else if (inCode) {
                    if (!mirrored) {
                        print(line.replace("]]>", "]]]]><![CDATA[>"));
                    }
                } else if (line.startsWith("```")) {
                    closeAll();
                    mirrored = fence(line.substring(3));
                    inCode = true;
                } else if (line.startsWith("# ") && !titled) {
                    titled = true;
                    ownFull = line.substring(2);
                    own = ownFull.replaceFirst("^.* \\| ", "");
                } else if (HEADING.matcher(line).matches()) {
                    closeAll();
                    int level = line.indexOf(' ');
                    noLink = true;
                    print(
                            "<h"
                                    + level
                                    + ">"
                                    + inline(line.substring(level + 1))
                                    + "</h"
                                    + level
                                    + ">");
                    noLink = false;
                    if (line.matches("^#+ Pages$")) {
                        print(
                                "<ac:structured-macro ac:name=\"children\"><ac:parameter"
                                        + " ac:name=\"all\">true</ac:parameter></ac:structured-macro>");
                    }
                } else if (line.startsWith("|")) {
                    flushParagraph();
                    closeLists();
                    row(line);
                } else if (ITEM.matcher(line).matches()) {
                    flushParagraph();
                    closeTable();
                    item(line);
                } else if (line.matches("^[ \\t]*$")) {
                    closeAll();
                } else if (line.startsWith("> ")) {
                    if (!inQuote) {
                        closeAll();
                        inQuote = true;
                        quote = "";
                    }
                    String text = line.replaceFirst("^> +", "");
                    quote = quote.isEmpty() ? text : quote + " " + text;
                } else if (!lists.isEmpty() && line.startsWith(" ")) {
                    print(" " + inline(line.replaceFirst("^ +", "")));
                } else {
                    closeQuote();
                    closeLists();
                    closeTable();
                    paragraph = paragraph.isEmpty() ? line : paragraph + " " + line;
                }
            }
            closeAll();
            return out.toString();
        }

        private void print(String line) {
            out.append(line).append('\n');
        }

        /// A fence ```jira: the issues of its JQL, as a table of Jira's.
        private void issues(String jql) {
            print(
                    "<ac:structured-macro ac:name=\"jira\"><ac:parameter ac:name=\"server\">System"
                            + " Jira</ac:parameter><ac:parameter ac:name=\"serverId\">"
                            + jiraServer
                            + "</ac:parameter><ac:parameter"
                            + " ac:name=\"columns\">key,summary,assignee,status,due</ac:parameter>"
                            + "<ac:parameter ac:name=\"maximumIssues\">50</ac:parameter><ac:parameter"
                            + " ac:name=\"jqlQuery\">"
                            + escape(jql)
                            + "</ac:parameter></ac:structured-macro>");
        }

        /// Opens the code macro of a fence, and says whether the fence mirrors a file: then the
        /// file's content is the body, and the lines of the fence are left out.
        private boolean fence(String opened) {
            String language = opened;
            String path = "";
            Matcher mirrors = MIRRORED.matcher(language);
            if (mirrors.find()) {
                path = language.substring(mirrors.start() + 1);
                language = language.substring(0, mirrors.start());
            }
            language = language.replaceAll("[^A-Za-z0-9]", "");
            List<String> content = path.isEmpty() ? List.of() : mirror(path);
            out.append("<ac:structured-macro ac:name=\"code\">");
            if (language.equals("mermaid")) {
                out.append("<ac:parameter ac:name=\"title\">mermaid</ac:parameter>");
            } else if (language.matches("^(bash|java|xml|yaml|sql)$")) {
                out.append("<ac:parameter ac:name=\"language\">")
                        .append(language)
                        .append("</ac:parameter>");
            }
            if (!path.isEmpty()) {
                out.append("<ac:parameter ac:name=\"title\">")
                        .append(path)
                        .append("</ac:parameter>");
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
                    throw new Refused(
                            file
                                    + ": "
                                    + path
                                    + " names "
                                    + found.size()
                                    + " files under "
                                    + mirroredFiles);
                }
                if (found.size() == 1) {
                    lines = Text.lines(found.get(0));
                }
            }
            if (lines.isEmpty()) {
                throw new Refused(
                        file
                                + ": "
                                + path
                                + " is missing or empty beside the page and under "
                                + mirroredFiles);
            }
            String status = "";
            List<String> content = new ArrayList<>();
            for (String line : lines) {
                if (status.isEmpty() && line.startsWith("status:")) {
                    status = line.replaceFirst("^status: *", "");
                }
                content.add(line.replace("]]>", "]]]]><![CDATA[>"));
            }
            out.append(
                    "<ac:structured-macro ac:name=\"warning\"><ac:rich-text-body><p><strong>AUTOMATICALLY"
                            + " GENERATED");
            if (!status.isEmpty()) {
                out.append(" · STATUS ").append(status.toUpperCase(Locale.ROOT));
            }
            print(
                    " · GENERATED @@GENERATED@@ · DO NOT EDIT"
                            + " HERE</strong></p></ac:rich-text-body></ac:structured-macro>");
            return content;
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
                throw new Refused(
                        file + ": " + path + " is missing beside the page, or draws nothing");
            }
            print(
                    "@@DRAWIO@@\t"
                            + path
                            + "\t"
                            + Checksum.of(drawn)
                            + "\t"
                            + (long) (right - left + 2)
                            + "\t"
                            + (long) (bottom - top + 2));
        }

        private static String attribute(String line, String name) {
            Matcher attribute = Pattern.compile(" " + name + "=\"([^\"]*)\"").matcher(line);
            return attribute.find() ? attribute.group(1) : "";
        }

        private static double number(String text) {
            Matcher number = NUMBER.matcher(text);
            return number.find() ? Double.parseDouble(number.group().strip()) : 0;
        }

        private void closeQuote() {
            if (inQuote) {
                print(
                        "<ac:structured-macro ac:name=\"info\"><ac:rich-text-body><p>"
                                + inline(quote)
                                + "</p></ac:rich-text-body></ac:structured-macro>");
                inQuote = false;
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
            while (!lists.isEmpty()) {
                print("</li></" + lists.remove(lists.size() - 1) + ">");
            }
        }

        private void closeTable() {
            if (inTable) {
                print("</tbody></table>");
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
            String line =
                    written.replace("\\|", ESCAPED_PIPE)
                            .replaceFirst("^\\| ?", "")
                            .replaceFirst(" ?\\|[ \\t]*$", "");
            if (inTable && SEPARATOR.matcher(line).matches() && line.contains("-")) {
                return;
            }
            String tag = "td";
            if (!inTable) {
                print("<table><tbody>");
                inTable = true;
                tag = "th";
                // a header row that is empty: the first column is the header
                if (line.matches("^[| \\t]*$")) {
                    headerColumn = true;
                    return;
                }
            }
            String[] cells = line.isEmpty() ? new String[0] : line.split("\\|", -1);
            out.append("<tr>");
            for (int i = 0; i < cells.length; i++) {
                String cell =
                        cells[i].replaceAll("^[ \\t]+|[ \\t]+$", "").replace(ESCAPED_PIPE, "|");
                if (headerColumn) {
                    tag = i == 0 ? "th" : "td";
                }
                out.append('<').append(tag).append('>').append(inline(cell));
                out.append("</").append(tag).append('>');
            }
            print("</tr>");
        }

        private void item(String written) {
            int indent = 0;
            while (written.charAt(indent) == ' ') {
                indent++;
            }
            String line = written.substring(indent);
            String type;
            if (line.startsWith("-")) {
                type = "ul";
                line = line.replaceFirst("^- ", "");
            } else {
                type = "ol";
                line = line.replaceFirst("^[0-9]+\\. ", "");
            }
            int level = indent / 2 + 1;
            while (lists.size() > level) {
                print("</li></" + lists.remove(lists.size() - 1) + ">");
            }
            if (lists.size() == level) {
                print("</li>");
            }
            while (lists.size() < level) {
                lists.add(type);
                print("<" + type + ">");
            }
            print("<li>" + inline(line));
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
                String link = image.group();
                int middle = link.indexOf("](");
                String alt = link.substring(2, middle).replace("\"", "&quot;");
                String path = link.substring(middle + 2, link.length() - 1);
                String shown =
                        path.matches("^https?:.*")
                                ? "<ri:url ri:value=\"" + path + "\"/>"
                                : "<ri:attachment ri:filename=\""
                                        + path.substring(path.lastIndexOf('/') + 1)
                                        + "\"/>";
                span.append(words(rest.substring(0, image.start())))
                        .append("<ac:image ac:alt=\"")
                        .append(alt)
                        .append("\">")
                        .append(shown)
                        .append("</ac:image>");
                rest = rest.substring(image.end());
                image = IMAGE.matcher(rest);
            }
            return span.append(words(rest)).toString();
        }

        private String words(String text) {
            StringBuilder linked = new StringBuilder();
            String rest = text;
            Matcher link = LINK.matcher(rest);
            while (link.find()) {
                String written = link.group();
                int middle = written.indexOf("](");
                String url = written.substring(middle + 2, written.length() - 1);
                String label = written.substring(1, middle);
                linked.append(linkPages(rest.substring(0, link.start())));
                // a link to Jira, an issue or a board, is a smart link: Confluence shows what it
                // leads to
                if (TO_JIRA.matcher(url).find()) {
                    linked.append("<a href=\"")
                            .append(url)
                            .append("\" data-card-appearance=\"inline\">")
                            .append(url)
                            .append("</a>");
                } else {
                    linked.append("<a href=\"")
                            .append(url)
                            .append("\">")
                            .append(label)
                            .append("</a>");
                }
                rest = rest.substring(link.end());
                link = LINK.matcher(rest);
            }
            String words =
                    linked.append(linkPages(rest))
                            .toString()
                            .replace("&lt;sub&gt;", "<sub>")
                            .replace("&lt;/sub&gt;", "</sub>");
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
                                + "<ac:structured-macro ac:name=\"status\"><ac:parameter"
                                + " ac:name=\"title\">"
                                + label
                                + "</ac:parameter>"
                                + (colour.isEmpty()
                                        ? ""
                                        : "<ac:parameter ac:name=\"colour\">"
                                                + colour
                                                + "</ac:parameter>")
                                + "</ac:structured-macro>"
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
                if (pages.containsKey(name)) {
                    held.add(pageLink(name));
                    marked.append('\u0001').append(held.size()).append('\u0002');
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
                        marked.append('\u0001').append(held.size()).append('\u0002');
                    } else {
                        marked.append(rest, 0, end);
                    }
                    rest = rest.substring(end);
                }
                rest = marked + rest;
            }
            for (int k = 1; k <= held.size(); k++) {
                String mark = "\u0001" + k + "\u0002";
                int at = rest.indexOf(mark);
                rest = rest.substring(0, at) + held.get(k - 1) + rest.substring(at + mark.length());
            }
            return rest;
        }

        private static boolean isWordCharacter(char c) {
            return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9');
        }

        private String pageLink(String name) {
            return "<ac:link><ri:page ri:content-title=\""
                    + pages.get(name)
                    + "\"/><ac:plain-text-link-body><![CDATA["
                    + name
                    + "]]></ac:plain-text-link-body></ac:link>";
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
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
