package dk.mathmagicians.archtool.atlassian;

import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/// An issue's Markdown as Jira wiki markup, the description Jira gets: headings, paragraphs,
/// tables, lists, fenced code, `code`, **bold**, and links. The header and the `# ` line, the
/// summary, are no part of it.
final class Wiki {

    private static final Pattern LINK = Pattern.compile("\\[[^\\]]+\\]\\([^)]+\\)");
    private static final Pattern BOLD = Pattern.compile("\\*\\*[^*]+\\*\\*");
    private static final Pattern HEADING = Pattern.compile("^#+ .*");
    private static final Pattern ITEM = Pattern.compile("^ *(-|[0-9]+\\.) .*");
    private static final Pattern SEPARATOR = Pattern.compile("^[-:| ]+$");
    private static final String ESCAPED_PIPE = "\u001c";

    private final StringBuilder out = new StringBuilder();
    private String paragraph = "";
    private boolean inList;
    private boolean inTable;

    private Wiki() {}

    /// The description of the issue of the file.
    static String render(Path file) {
        return new Wiki().render(Text.lines(file));
    }

    private String render(List<String> lines) {
        boolean header = false;
        boolean titled = false;
        boolean inCode = false;
        int number = 0;
        for (String line : lines) {
            number++;
            if (number == 1 && line.equals("---")) {
                header = true;
            } else if (header) {
                header = !line.equals("---");
            } else if (inCode && line.startsWith("```")) {
                print("{code}");
                print("");
                inCode = false;
            } else if (inCode) {
                print(line);
            } else if (line.startsWith("```")) {
                closeAll();
                String language = line.substring(3).replaceAll("[^A-Za-z0-9]", "");
                print(
                        language.matches("^(bash|java|xml|yaml|sql|json)$")
                                ? "{code:" + language + "}"
                                : "{code}");
                inCode = true;
            } else if (line.startsWith("# ") && !titled) {
                titled = true;
            } else if (HEADING.matcher(line).matches()) {
                closeAll();
                int level = line.indexOf(' ');
                print("h" + level + ". " + inline(line.substring(level + 1)));
                print("");
            } else if (line.startsWith("|")) {
                flushParagraph();
                if (inList) {
                    closeBlock();
                }
                row(line);
            } else if (ITEM.matcher(line).matches()) {
                flushParagraph();
                if (inTable) {
                    closeBlock();
                }
                item(line);
            } else if (line.matches("^[ \\t]*$")) {
                closeAll();
            } else {
                closeBlock();
                paragraph = paragraph.isEmpty() ? line : paragraph + " " + line;
            }
        }
        closeAll();
        return out.toString();
    }

    private void print(String line) {
        out.append(line).append('\n');
    }

    private void flushParagraph() {
        if (!paragraph.isEmpty()) {
            print(inline(paragraph));
            print("");
            paragraph = "";
        }
    }

    private void closeBlock() {
        if (inList || inTable) {
            print("");
        }
        inList = false;
        inTable = false;
    }

    private void closeAll() {
        flushParagraph();
        closeBlock();
    }

    private void row(String written) {
        String line =
                written.replace("\\|", ESCAPED_PIPE)
                        .replaceFirst("^\\| ?", "")
                        .replaceFirst(" ?\\|[ \\t]*$", "");
        if (inTable && SEPARATOR.matcher(line).matches() && line.contains("-")) {
            return;
        }
        String bar = inTable ? "|" : "||";
        inTable = true;
        StringBuilder row = new StringBuilder(bar);
        for (String written1 : line.isEmpty() ? new String[0] : line.split("\\|", -1)) {
            String cell = written1.replaceAll("^[ \\t]+|[ \\t]+$", "").replace(ESCAPED_PIPE, "\\|");
            row.append(cell.isEmpty() ? " " : inline(cell)).append(bar);
        }
        print(row.toString());
    }

    private void item(String written) {
        int indent = 0;
        while (written.charAt(indent) == ' ') {
            indent++;
        }
        String line = written.substring(indent);
        String mark;
        if (line.startsWith("-")) {
            mark = "*";
            line = line.replaceFirst("^- ", "");
        } else {
            mark = "#";
            line = line.replaceFirst("^[0-9]+\\. ", "");
        }
        print(mark.repeat(indent / 2 + 1) + " " + inline(line));
        inList = true;
    }

    /// A line of text: `code` as it stands, the rest with its links and its bold.
    private static String inline(String text) {
        String[] parts = text.split("`", -1);
        StringBuilder inline = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            inline.append(i % 2 == 0 ? span(parts[i]) : "{{" + parts[i] + "}}");
        }
        return inline.toString();
    }

    private static String span(String text) {
        StringBuilder linked = new StringBuilder();
        String rest = text;
        Matcher link = LINK.matcher(rest);
        while (link.find()) {
            String written = link.group();
            int middle = written.indexOf("](");
            linked.append(rest, 0, link.start())
                    .append('[')
                    .append(written, 1, middle)
                    .append('|')
                    .append(written, middle + 2, written.length() - 1)
                    .append(']');
            rest = rest.substring(link.end());
            link = LINK.matcher(rest);
        }
        String span = linked.append(rest).toString();
        Matcher bold = BOLD.matcher(span);
        while (bold.find()) {
            span =
                    span.substring(0, bold.start())
                            + "*"
                            + span.substring(bold.start() + 2, bold.end() - 2)
                            + "*"
                            + span.substring(bold.end());
            bold = BOLD.matcher(span);
        }
        return span;
    }
}
