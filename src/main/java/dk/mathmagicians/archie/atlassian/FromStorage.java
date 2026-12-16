package dk.mathmagicians.archie.atlassian;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

    /// an image: its alt text, its path or its URL, and the title that names its size
    private static final String IMAGE = "![%s](%s%s)";

    private final Map<String, String> who;
    private final Map<String, String> where = new HashMap<>();
    private final String host;
    private final Map<String, Integer> sizes;

    private final List<String> printed = new ArrayList<>();
    private StringBuilder buf = new StringBuilder();
    private String prefix = "";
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

    /// The people by their account id, the paths the file names its images by, the host an issue is
    /// linked at, and the width of an image by the name of its size.
    private FromStorage(
            Map<String, String> who, List<String> images, String host, Map<String, Integer> sizes) {
        this.who = who;
        this.host = host;
        this.sizes = sizes;
        for (String image : images) {
            where.put(image.substring(image.lastIndexOf('/') + 1), image);
        }
    }

    /// The Markdown of the storage format, without the line that says when the page was updated.
    static String of(
            String storage,
            Map<String, String> who,
            List<String> images,
            String host,
            Map<String, Integer> sizes) {
        return of(storage, who, images, host, sizes, false);
    }

    /// The Markdown of the storage format, the line that says when the page was updated included.
    static String dated(String storage, Map<String, Integer> sizes) {
        return of(storage, Map.of(), List.of(), "", sizes, true);
    }

    private static String of(
            String storage,
            Map<String, String> who,
            List<String> images,
            String host,
            Map<String, Integer> sizes,
            boolean dated) {
        FromStorage markdown = new FromStorage(who, images, host, sizes);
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
            if (s.startsWith("<![CDATA[", open)) {
                int end = s.indexOf("]]>", open);
                String data = s.substring(open + 9, end);
                if (macro.equals("code")) {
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
            boolean closing = tag.startsWith("/");
            if (closing) {
                tag = tag.substring(1);
            }
            tag(tag, closing, tag.endsWith("/"), tag.replaceFirst("(?s)[ /\\n].*", ""));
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
            buf.append(closing ? "</sub>" : "<sub>");
        } else if (name.equals("br")) {
            buf.append(' ');
        } else if (name.equals("ri:user")) {
            String account = attribute(tag, "ri:account-id");
            buf.append(who.getOrDefault(account, "@" + account));
        } else if (name.equals("ri:page")) {
            String whole = attribute(tag, "ri:content-title");
            toPage = whole.replaceFirst("^.* \\| ", "");
            if (!toPage.contains(" ")) {
                toPage = whole;
            }
            pageMark = buf.length();
        } else if (name.equals("ac:link") && closing && !toPage.isEmpty()) {
            if (buf.length() == pageMark) {
                buf.append(toPage);
            }
            String linked = buf.substring(pageMark);
            if (!linked.contains(" ")) {
                buf.setLength(pageMark);
                buf.append("[[").append(linked).append("]]");
            }
            toPage = "";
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
        } else if (name.equals("th") || name.equals("td")) {
            cell(name, closing, selfClosing);
        } else if (name.equals("ul") || name.equals("ol")) {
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
                    print("```");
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
                if (paramName.equals("diagram-name") && !inFallback) {
                    diagram = param.toString();
                }
                paramName = "";
            }
        } else if (name.equals("ac:parameter")) {
            if (!closing) {
                open(attribute(tag, "ac:name"));
            } else {
                parameter();
            }
        }
    }

    private void open(String name) {
        inParam = true;
        param = new StringBuilder();
        paramName = name;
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
            buf.append("[%s](%s)".formatted(shown, href));
        }
    }

    private void row(boolean closing) {
        if (!closing) {
            row = "|";
            cells = 0;
            first = "";
            hasCell = false;
            return;
        }
        // a table whose rows are headed, a key and its value, gets an empty row of headings
        if (rows == 0 && first.equals("th") && hasCell) {
            print("|" + " |".repeat(cells));
            rows = -1;
        }
        String separator = "|" + "---|".repeat(cells);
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
        if (name.equals("td")) {
            hasCell = true;
        }
        if (selfClosing || closing) {
            String cell = selfClosing ? "" : trimmed().replace("|", "\\|");
            row += cell.isEmpty() ? " |" : " " + cell + " |";
            cells++;
            inCell = false;
        } else {
            inCell = true;
        }
        clear();
    }

    private void macro(String tag, boolean closing) {
        if (!closing) {
            macro = attribute(tag, "ac:name");
            if (!tag.endsWith("/")) {
                macros++;
            }
            switch (macro) {
                case "expand" -> {
                    flush();
                    print(Markdown.FOLD);
                    folds.push(macros);
                }
                case "code" -> {
                    flush();
                    lang = "";
                    code = new StringBuilder();
                    path = "";
                }
                case "info" -> {
                    flush();
                    prefix = "> ";
                }
                case "warning" -> {
                    flush();
                    inWarning = true;
                }
                default -> {}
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
        switch (macro) {
            case "code" -> {
                print("```" + lang + (path.isEmpty() ? "" : " " + path));
                // the text of a file a fence names is the file's, and stays out of the page
                if (path.isEmpty()) {
                    print(code.toString().replaceFirst("\\n$", ""));
                }
                print("```");
                print("");
            }
            case "info" -> {
                flush();
                prefix = "";
            }
            case "status" -> {
                buf.append("{status:")
                        .append(statusTitle)
                        .append(statusColour.isEmpty() ? "" : ":" + statusColour)
                        .append('}');
                statusTitle = "";
                statusColour = "";
            }
            case "warning" -> {
                // the panel a mirrored file opens with is written by the push, never pulled
                if (buf.indexOf("AUTOMATICALLY GENERATED") >= 0) {
                    clear();
                } else {
                    flush();
                }
                inWarning = false;
            }
            case "children", "jira" -> {}
            default -> {
                return;
            }
        }
        macro = "";
    }

    private void parameter() {
        inParam = false;
        String value = param.toString();
        if (macro.equals("status") && paramName.equals("title")) {
            statusTitle = value;
        } else if (macro.equals("status") && paramName.equals("colour")) {
            statusColour = value;
        } else if (macro.equals("expand") && paramName.equals("title")) {
            print(Markdown.SUMMARY.formatted(unescaped(value)));
            print("");
        } else if (macro.equals("jira") && paramName.equals("key")) {
            buf.append("[%s](%s)".formatted(value, Issues.LINK.formatted(host, value)));
        } else if (macro.equals("jira") && paramName.equals("jqlQuery")) {
            flush();
            print("```jira");
            print(value);
            print("```");
            print("");
        } else if (macro.equals("code")
                && (paramName.equals("language")
                        || (paramName.equals("title") && value.equals("mermaid")))) {
            lang = value;
        } else if (macro.equals("code")
                && paramName.equals("title")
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
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replaceAll("&quot;|&ldquo;|&rdquo;", "\"")
                .replaceAll("&apos;|&rsquo;|&lsquo;", "'")
                .replace("&mdash;", "—")
                .replace("&ndash;", "–")
                .replace("&rarr;", "→")
                .replace("&middot;", "·")
                .replace("&amp;", "&");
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
        Matcher attribute = Pattern.compile(Pattern.quote(name) + "=\"([^\"]*)\"").matcher(tag);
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
    private void flush() {
        String paragraph = trimmed();
        if (!paragraph.isEmpty()) {
            String line = "";
            for (String word : paragraph.split(" +")) {
                if (line.isEmpty()) {
                    line = word;
                } else if (prefix.length() + line.length() + 1 + word.length() > WIDTH) {
                    print(prefix + line);
                    line = word;
                } else {
                    line += " " + word;
                }
            }
            if (!line.isEmpty()) {
                print(prefix + line);
            }
            print("");
        }
        clear();
    }

    private void item() {
        String item = trimmed();
        if (!item.isEmpty()) {
            String bullet = "- ";
            if ("ol".equals(kind.get(depth))) {
                count.merge(depth, 1, Integer::sum);
                bullet = count.get(depth) + ". ";
            }
            print("  ".repeat(Math.max(0, depth - 1)) + bullet + item);
        }
        clear();
    }
}
