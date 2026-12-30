package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.atlassian.Storage.Name;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/// The storage format of a page of Confluence as Markdown, the way back of [Storage]: a heading, a
/// paragraph wrapped at the width of a line, a table, a list, a code block, a panel, a fold, a
/// status, a mention, a link, an image, and the macro of draw.io as the fence that names its
/// drawing.
final class FromStorage {

    /// the line that stands for the text of a drawing: Confluence holds the drawing only
    static final String DRAWN = "@@MERMAID@@ ";

    /// how the fence of a drawing of draw.io opens, before its name
    static final String DRAWIO = Markdown.FENCE + "drawio ";

    private static final int WIDTH = 115;
    private static final Pattern ISSUE = Pattern.compile("/browse/[A-Z][A-Z0-9]+-[0-9]+$");
    private static final Pattern MIRRORED = Pattern.compile("^[A-Za-z0-9][A-Za-z0-9._-]*\\.ya?ml$");
    private static final Pattern UPDATED =
            Pattern.compile("^(\\| Updated \\| [0-9-]+ \\||Updated: [0-9-]+)$");

    /// an entity: a name, or a number in tens or in sixteens
    private static final Pattern ENTITY =
            Pattern.compile("&(#[0-9]{1,7}|#x[0-9A-Fa-f]{1,6}|[A-Za-z][A-Za-z0-9]*);");

    /// the names HTML gives the letters and the signs of Latin-1, in their order from 160 on
    private static final int FIRST_OF_LATIN_1 = 160;

    private static final List<String> LATIN_1 =
            List.of(
                    ("nbsp iexcl cent pound curren yen brvbar sect uml copy ordf laquo not shy reg"
                                    + " macr deg plusmn sup2 sup3 acute micro para middot cedil"
                                    + " sup1 ordm raquo frac14 frac12 frac34 iquest Agrave Aacute"
                                    + " Acirc Atilde Auml Aring AElig Ccedil Egrave Eacute Ecirc"
                                    + " Euml Igrave Iacute Icirc Iuml ETH Ntilde Ograve Oacute"
                                    + " Ocirc Otilde Ouml times Oslash Ugrave Uacute Ucirc Uuml"
                                    + " Yacute THORN szlig agrave aacute acirc atilde auml aring"
                                    + " aelig ccedil egrave eacute ecirc euml igrave iacute icirc"
                                    + " iuml eth ntilde ograve oacute ocirc otilde ouml divide"
                                    + " oslash ugrave uacute ucirc uuml yacute thorn yuml")
                            .split(" "));

    /// an image: its alt text, its path or its URL, and the title that names its size
    private static final String IMAGE = "![%s](%s%s)";

    /// a link: what it shows, and where it leads
    static final String LINKED = "[%s](%s)";

    /// what closes a cell of a row; after a bar alone, it is a cell that holds nothing
    private static final String CELL_END = " " + Markdown.BAR;

    /// before the name of a tag that closes, and at the end of a tag that holds nothing
    private static final String CLOSES = "/";

    private final Map<String, String> who;
    private final Map<String, String> where = new HashMap<>();
    private final Map<String, String> pages;
    private final String host;
    private final Map<String, Integer> sizes;

    /// whether an anchor and a link to one are read: a file that holds none says its page without
    private final boolean anchors;

    private final List<String> printed = new ArrayList<>();
    private StringBuilder buf = new StringBuilder();
    private boolean inParam;
    private StringBuilder param = new StringBuilder();
    private String paramName = "";
    private String macro = "";
    private StringBuilder code = new StringBuilder();
    private String lang = "";
    private String path = "";
    private int depth;
    private final Map<Integer, String> kind = new HashMap<>();
    private final Map<Integer, Integer> count = new HashMap<>();
    private boolean inCell;
    private boolean inWarning;
    private boolean inImage;
    private String alt = "";
    private String size = "";
    private String toPage = "";
    private int pageMark;

    /// the anchor the link that is open leads to, where its words start, and the title of the page
    /// the anchor is on, none for the page itself
    private String anchor = "";

    private int anchorMark;
    private String onPage = "";
    private String href = "";
    private int mark;
    private boolean card;
    private int rows;
    private String row = "";
    private int cells;
    private String first = "";
    private boolean hasCell;
    private String statusTitle = "";
    private String statusColour = "";
    private String diagram = "";
    private boolean inFallback;
    private int macros;

    /// how deep each fold that is open stands in the macros: a macro in its body ends before it
    private final Deque<Integer> folds = new ArrayDeque<>();

    /// each info panel that is open: a macro in its body ends before it, and what is printed since
    /// it opened is its quote
    private final Deque<Panel> panels = new ArrayDeque<>();

    /// An info panel that is open: how deep it stands in the macros, and the first line of it.
    private record Panel(int macro, int from) {}

    /// the macros no file holds, by their names: a pull reads the words of one, and never the macro
    private final List<String> unread = new ArrayList<>();

    /// The people by their account id, the paths the file names its images by, the file of a page
    /// by its whole title, as the file names it, the host an issue is linked at, and the width of
    /// an image by the name of its size.
    private FromStorage(
            Map<String, String> who,
            List<String> images,
            Map<String, String> pages,
            String host,
            Map<String, Integer> sizes,
            boolean anchors) {
        this.who = who;
        this.pages = pages;
        this.host = host;
        this.sizes = sizes;
        this.anchors = anchors;
        for (String image : images) {
            where.put(image.substring(image.lastIndexOf('/') + 1), image);
        }
    }

    /// The Markdown of the storage format, without the line that says when the page was updated.
    static String of(
            String storage,
            Map<String, String> who,
            List<String> images,
            Map<String, String> pages,
            String host,
            Map<String, Integer> sizes) {
        return of(storage, who, images, pages, host, sizes, false, true);
    }

    /// The Markdown of the storage format, the line that says when the page was updated included.
    static String dated(String storage, Map<String, Integer> sizes) {
        return of(storage, Map.of(), List.of(), Map.of(), "", sizes, true, true);
    }

    /// The Markdown of the storage format as a file that holds no anchor says it, with the line
    /// that says when the page was updated where it is `dated`: an anchor is left out, and a link
    /// to one is its words.
    static String withoutAnchors(String storage, Map<String, Integer> sizes, boolean dated) {
        return of(storage, Map.of(), List.of(), Map.of(), "", sizes, dated, false);
    }

    /// The same, of a page whose people, images, and pages are named as its file names them.
    static String withoutAnchors(
            String storage,
            Map<String, String> who,
            List<String> images,
            Map<String, String> pages,
            String host,
            Map<String, Integer> sizes) {
        return of(storage, who, images, pages, host, sizes, false, false);
    }

    /// what a pull does not read is called: a macro by its name, and an element by its tag
    static final String A_MACRO = "the macro %s";

    static final String AN_ELEMENT = "the element %s";

    /// the elements a pull reads through: each holds what its parts hold, and nothing of its own
    private static final Set<String> READ_THROUGH =
            Set.of(
                    "tbody",
                    "thead",
                    "tfoot",
                    "colgroup",
                    "col",
                    "ac:link-body",
                    "ac:plain-text-link-body",
                    "ac:rich-text-body",
                    "ac:plain-text-body",
                    "ac:layout",
                    "ac:layout-section",
                    "ac:layout-cell",
                    "ac:inline-comment-marker",
                    "ac:adf-node",
                    "ac:adf-content",
                    "ac:task",
                    "ac:task-id",
                    "ac:task-status",
                    "ac:task-body");

    /// What of the storage format a pull does not read, a macro and an element as each is called,
    /// in their order, one as often as it stands there.
    static List<String> unread(String storage) {
        FromStorage markdown = new FromStorage(Map.of(), List.of(), Map.of(), "", Map.of(), false);
        markdown.read(storage);
        return markdown.unread;
    }

    private static String of(
            String storage,
            Map<String, String> who,
            List<String> images,
            Map<String, String> pages,
            String host,
            Map<String, Integer> sizes,
            boolean dated,
            boolean anchors) {
        FromStorage markdown = new FromStorage(who, images, pages, host, sizes, anchors);
        markdown.read(storage);
        StringBuilder text = new StringBuilder();
        boolean stamped = dated;
        boolean blank = false;
        boolean seen = false;
        for (String line : markdown.printed) {
            if (!stamped && UPDATED.matcher(line).matches()) {
                stamped = true;
            } else if (line.isEmpty()) {
                blank = true;
            } else {
                if (blank && seen) {
                    text.append('\n');
                }
                blank = false;
                seen = true;
                text.append(line).append('\n');
            }
        }
        return text.toString();
    }

    private void read(String s) {
        int at = 0;
        while (at < s.length()) {
            int open = s.indexOf('<', at);
            if (open < 0) {
                text(s.substring(at));
                break;
            }
            if (open > at) {
                text(s.substring(at, open));
            }
            if (s.startsWith(Kept.CDATA, open)) {
                int end = s.indexOf(Kept.CDATA_END, open);
                String data = s.substring(open + 9, end);
                if (macro.equals(Name.CODE)) {
                    code.append(data);
                } else {
                    text(data);
                }
                at = end + 3;
                continue;
            }
            int close = s.indexOf('>', open);
            String tag = s.substring(open + 1, close);
            at = close + 1;
            boolean closing = tag.startsWith(CLOSES);
            if (closing) {
                tag = tag.substring(1);
            }
            tag(tag, closing, tag.endsWith(CLOSES), tag.replaceFirst("(?s)[ /\\n].*", ""));
        }
        flush();
    }

    private void tag(String tag, boolean closing, boolean selfClosing, String name) {
        if (name.matches("h[1-6]")) {
            if (!closing) {
                flush();
            } else {
                print("#".repeat(name.charAt(1) - '0') + " " + trimmed());
                print("");
                clear();
            }
        } else if (name.equals("p")) {
            if (inCell || depth > 0 || inWarning) {
                if (closing) {
                    buf.append(' ');
                }
            } else {
                flush();
            }
        } else if (name.equals("strong") || name.equals("b")) {
            buf.append("**");
        } else if (name.equals("code")) {
            buf.append('`');
        } else if (name.equals("sub")) {
            buf.append(closing ? Storage.SUB_END : Storage.SUB);
        } else if (name.equals("br")) {
            buf.append(' ');
        } else if (name.equals("ri:user")) {
            String account = attribute(tag, "ri:account-id");
            buf.append(who.getOrDefault(account, People.AT + account));
        } else if (name.equals("ri:page")) {
            String whole = attribute(tag, Name.CONTENT_TITLE);
            if (!anchor.isEmpty()) {
                onPage = whole;
                return;
            }
            toPage = Storage.BEFORE_THE_LAST_PART.matcher(whole).replaceFirst("");
            if (!toPage.contains(" ")) {
                toPage = whole;
            }
            pageMark = buf.length();
        } else if (name.equals("ac:link")) {
            pageLink(tag, closing);
        } else if (name.equals("ac:image")) {
            inImage = !closing;
            if (inImage) {
                alt = attribute(tag, "ac:alt");
                size = sized(attribute(tag, "ac:width"));
            }
        } else if (inImage && name.equals("ri:attachment")) {
            String attached = attribute(tag, "ri:filename");
            buf.append(IMAGE.formatted(alt, where.getOrDefault(attached, attached), size));
        } else if (inImage && name.equals("ri:url")) {
            buf.append(IMAGE.formatted(alt, attribute(tag, "ri:value"), size));
        } else if (name.equals("a")) {
            link(tag, closing);
        } else if (name.equals("table")) {
            if (!closing) {
                flush();
                rows = 0;
            } else {
                print("");
            }
        } else if (name.equals("tr")) {
            row(closing);
        } else if (name.equals(Name.TH) || name.equals(Name.TD)) {
            cell(name, closing, selfClosing);
        } else if (name.equals(Name.UL) || name.equals(Name.OL)) {
            if (!closing) {
                if (depth > 0) {
                    item();
                } else {
                    flush();
                }
                depth++;
                kind.put(depth, name);
                count.put(depth, 0);
            } else {
                depth--;
                if (depth == 0) {
                    print("");
                }
            }
        } else if (name.equals("li")) {
            if (!closing) {
                clear();
            } else {
                item();
            }
        } else if (name.equals("ac:structured-macro")) {
            macro(tag, closing);
        } else if (name.equals("ac:adf-extension")) {
            // the macro of draw.io is the fence that names its drawing; the text of the fence is
            // the file's
            if (!closing) {
                flush();
                diagram = "";
            } else {
                if (!diagram.isEmpty()) {
                    print(DRAWIO + diagram);
                    print(DRAWN + diagram);
                    print(Markdown.FENCE);
                    print("");
                }
                clear();
                inFallback = false;
            }
        } else if (name.equals("ac:adf-fallback")) {
            inFallback = !closing;
        } else if (name.equals("ac:adf-attribute")
                || name.equals("ac:adf-parameter")
                || name.equals("ac:adf-parameter-value")) {
            if (selfClosing) {
                return;
            }
            if (!closing) {
                open(attribute(tag, "key"));
            } else {
                inParam = false;
                if (paramName.equals(Push.Drawio.NAME) && !inFallback) {
                    diagram = param.toString();
                }
                paramName = "";
            }
        } else if (name.equals("ac:parameter")) {
            if (!closing) {
                open(attribute(tag, Name.AC_NAME));
            } else {
                parameter();
            }
        } else if (!closing && !READ_THROUGH.contains(name)) {
            unread.add(AN_ELEMENT.formatted(name));
        }
    }

    private void open(String name) {
        inParam = true;
        param = new StringBuilder();
        paramName = name;
    }

    /// A link of Confluence: one to an anchor is the link of a file, to the file of its page and
    /// the anchor, and one to a page the name of that page.
    private void pageLink(String tag, boolean closing) {
        if (!closing) {
            anchor = attribute(tag, Name.AC_ANCHOR);
            anchorMark = buf.length();
            onPage = "";
        } else if (!anchor.isEmpty()) {
            if (anchors) {
                String words = buf.substring(anchorMark);
                buf.setLength(anchorMark);
                // a page no file names is named by its title: the link keeps where it leads
                String page = pages.getOrDefault(onPage, Markdown.asALinkNamesIt(onPage));
                String leadsTo = page + Markdown.AT_ANCHOR + anchor;
                buf.append(LINKED.formatted(words.isEmpty() ? anchor : words, leadsTo));
            }
            anchor = "";
        } else if (!toPage.isEmpty()) {
            if (buf.length() == pageMark) {
                buf.append(toPage);
            }
            String linked = buf.substring(pageMark);
            if (!linked.contains(" ")) {
                buf.setLength(pageMark);
                buf.append(Markdown.IN_BRACKETS.formatted(linked));
            }
            toPage = "";
        }
    }

    private void link(String tag, boolean closing) {
        if (!closing) {
            href = attribute(tag, "href");
            mark = buf.length();
            card = tag.contains("data-card-appearance");
        } else if (!href.isEmpty()) {
            String shown = buf.substring(mark);
            if (card && ISSUE.matcher(href).find()) {
                shown = href.substring(href.lastIndexOf('/') + 1);
            }
            buf.setLength(mark);
            buf.append(LINKED.formatted(shown, href));
        }
    }

    private void row(boolean closing) {
        if (!closing) {
            row = Markdown.BAR;
            cells = 0;
            first = "";
            hasCell = false;
            return;
        }
        // a table whose rows are headed, a key and its value, gets an empty row of headings
        if (rows == 0 && first.equals(Name.TH) && hasCell) {
            print(Markdown.BAR + CELL_END.repeat(cells));
            rows = -1;
        }
        String separator = Markdown.BAR + "---|".repeat(cells);
        if (rows == -1) {
            print(separator);
            print(row);
            rows = 2;
        } else if (++rows == 1) {
            print(row);
            print(separator);
        } else {
            print(row);
        }
    }

    private void cell(String name, boolean closing, boolean selfClosing) {
        if (cells == 0 && first.isEmpty()) {
            first = name;
        }
        if (name.equals(Name.TD)) {
            hasCell = true;
        }
        if (selfClosing || closing) {
            String cell = selfClosing ? "" : Markdown.inACell(trimmed());
            row += cell.isEmpty() ? CELL_END : " " + cell + CELL_END;
            cells++;
            inCell = false;
        } else {
            inCell = true;
        }
        clear();
    }

    private void macro(String tag, boolean closing) {
        if (!closing) {
            macro = attribute(tag, Name.AC_NAME);
            if (!tag.endsWith(CLOSES)) {
                macros++;
            }
            switch (macro) {
                case Name.EXPAND -> {
                    flush();
                    print(Markdown.FOLD);
                    folds.push(macros);
                }
                case Name.CODE -> {
                    flush();
                    lang = "";
                    code = new StringBuilder();
                    path = "";
                }
                case Name.INFO -> {
                    flush();
                    if (!tag.endsWith(CLOSES)) {
                        panels.push(new Panel(macros, printed.size()));
                    }
                }
                case Name.WARNING -> {
                    flush();
                    inWarning = true;
                }
                case Name.STATUS, Name.JIRA, Name.CHILDREN, Name.ANCHOR -> {}
                default -> unread.add(A_MACRO.formatted(macro));
            }
            return;
        }
        int closed = macros--;
        if (!folds.isEmpty() && folds.peek() == closed) {
            folds.pop();
            flush();
            print(Markdown.FOLD_END);
            print("");
            macro = "";
            return;
        }
        if (!panels.isEmpty() && panels.peek().macro() == closed) {
            flush();
            quoted(panels.pop().from());
            macro = "";
            return;
        }
        switch (macro) {
            case Name.CODE -> {
                print(Markdown.FENCE + lang + (path.isEmpty() ? "" : " " + path));
                // the text of a file a fence names is the file's, and stays out of the page
                if (path.isEmpty()) {
                    print(code.toString().replaceFirst("\\n$", ""));
                }
                print(Markdown.FENCE);
                print("");
            }
            case Name.STATUS -> {
                buf.append("{status:")
                        .append(statusTitle)
                        .append(statusColour.isEmpty() ? "" : ":" + statusColour)
                        .append('}');
                statusTitle = "";
                statusColour = "";
            }
            case Name.WARNING -> {
                // the panel a mirrored file opens with is written by the push, never pulled
                if (buf.indexOf("AUTOMATICALLY GENERATED") >= 0) {
                    clear();
                } else {
                    flush();
                }
                inWarning = false;
            }
            case Name.CHILDREN, Name.JIRA, Name.ANCHOR -> {}
            default -> {
                return;
            }
        }
        macro = "";
    }

    private void parameter() {
        inParam = false;
        String value = param.toString();
        if (macro.equals(Name.STATUS) && paramName.equals(Name.TITLE)) {
            statusTitle = value;
        } else if (macro.equals(Name.STATUS) && paramName.equals(Name.COLOUR)) {
            statusColour = value;
        } else if (macro.equals(Name.EXPAND) && paramName.equals(Name.TITLE)) {
            print(Markdown.SUMMARY.formatted(unescaped(value)));
            print("");
        } else if (anchors && macro.equals(Name.ANCHOR) && paramName.isEmpty()) {
            buf.append(Markdown.ANCHOR.formatted(unescaped(value)));
        } else if (macro.equals(Name.JIRA) && paramName.equals(Name.KEY)) {
            buf.append(LINKED.formatted(value, Issues.LINK.formatted(host, value)));
        } else if (macro.equals(Name.JIRA) && paramName.equals(Name.JQL)) {
            flush();
            print(Storage.FENCE_OF_JIRA);
            print(value);
            print(Markdown.FENCE);
            print("");
        } else if (macro.equals(Name.CODE)
                && (paramName.equals(Name.LANGUAGE)
                        || (paramName.equals(Name.TITLE) && value.equals(Markdown.MERMAID)))) {
            lang = value;
        } else if (macro.equals(Name.CODE)
                && paramName.equals(Name.TITLE)
                && MIRRORED.matcher(value).matches()) {
            path = value;
        }
    }

    private void text(String s) {
        if (inParam) {
            param.append(s);
            return;
        }
        s = s.replaceAll("[ \\t\\n]+", " ");
        if (s.equals(" ") && buf.isEmpty()) {
            return;
        }
        buf.append(unescaped(s));
    }

    private static String unescaped(String s) {
        return s.replace("&nbsp;", " ")
                .replace(Storage.LT, "<")
                .replace(Storage.GT, ">")
                .replaceAll("&quot;|&ldquo;|&rdquo;", "\"")
                .replaceAll("&apos;|&rsquo;|&lsquo;", "'")
                .replace("&mdash;", "—")
                .replace("&ndash;", "–")
                .replace("&rarr;", "→")
                .replace("&middot;", "·")
                .transform(FromStorage::lettered)
                .replace(Storage.AMP, "&");
    }

    /// A letter or a sign Confluence writes as an entity, by its name or by its number, as the
    /// letter: `&uuml;` is `ü`. An entity that is none of Latin-1 stays as it is written.
    private static String lettered(String s) {
        return ENTITY.matcher(s)
                .replaceAll(
                        entity -> {
                            String name = entity.group(1);
                            int letter = LATIN_1.indexOf(name);
                            if (name.startsWith("#x")) {
                                letter = Integer.parseInt(name.substring(2), 16);
                            } else if (name.startsWith("#")) {
                                letter = Integer.parseInt(name.substring(1));
                            } else if (letter >= 0) {
                                letter += FIRST_OF_LATIN_1;
                            }
                            return Matcher.quoteReplacement(
                                    letter < 0 ? entity.group() : Character.toString(letter));
                        });
    }

    /// The title that names the size nearest to the width of the image, the smaller of two as near,
    /// and nothing where the image has no width that is a whole number.
    private String sized(String width) {
        if (!width.matches("[0-9]{1,6}")) {
            return "";
        }
        int wide = Integer.parseInt(width);
        return sizes.entrySet().stream()
                .min(
                        Comparator.comparingInt(
                                        (Map.Entry<String, Integer> named) ->
                                                Math.abs(named.getValue() - wide))
                                .thenComparingInt(Map.Entry::getValue))
                .map(named -> " \"" + named.getKey() + "\"")
                .orElse("");
    }

    private static String attribute(String tag, String name) {
        Matcher attribute = Pattern.compile(Pattern.quote(name) + Storage.IN_QUOTES).matcher(tag);
        return attribute.find() ? unescaped(attribute.group(1)) : "";
    }

    private String trimmed() {
        return buf.toString().replaceAll("^[ \\t\\n]+|[ \\t\\n]+$", "");
    }

    private void clear() {
        buf = new StringBuilder();
    }

    private void print(String line) {
        printed.addAll(List.of(line.split("\n", -1)));
    }

    /// The paragraph that is gathered, wrapped at the width of a line, and an empty line after it.
    /// In an info panel a line leaves room for the marks of its quote. A line is longer where the
    /// next one would break a link or an anchor, or open with what opens a block; the word the
    /// paragraph opens with is written as text.
    private void flush() {
        String paragraph = trimmed();
        if (!paragraph.isEmpty()) {
            int marks = panels.size() * Markdown.QUOTED.length();
            String line = "";
            for (String word : Markdown.wordsToBreakAt(paragraph)) {
                if (line.isEmpty()) {
                    line = Markdown.asText(word);
                } else if (marks + line.length() + 1 + word.length() > WIDTH
                        && !Markdown.opensABlock(word)) {
                    print(line);
                    line = word;
                } else {
                    line += " " + word;
                }
            }
            if (!line.isEmpty()) {
                print(line);
            }
            print("");
        }
        clear();
    }

    /// What is printed since an info panel opened, as one quote: each line behind the mark, an
    /// empty line between two of them the mark alone, and none before the first or after the last.
    private void quoted(int from) {
        List<String> held = printed.subList(from, printed.size());
        List<String> lines = new ArrayList<>(held);
        held.clear();
        boolean any = false;
        boolean gap = false;
        for (String line : lines) {
            if (line.isEmpty()) {
                gap = any;
                continue;
            }
            if (gap) {
                print(Markdown.inQuote(""));
            }
            print(Markdown.inQuote(line));
            any = true;
            gap = false;
        }
        print("");
    }

    private void item() {
        String item = trimmed();
        if (!item.isEmpty()) {
            String bullet = "- ";
            if (Name.OL.equals(kind.get(depth))) {
                count.merge(depth, 1, Integer::sum);
                bullet = count.get(depth) + ". ";
            }
            print("  ".repeat(Math.max(0, depth - 1)) + bullet + item);
        }
        clear();
    }
}
