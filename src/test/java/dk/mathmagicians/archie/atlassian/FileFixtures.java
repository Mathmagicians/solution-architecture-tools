package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.SettingsFixtures;
import java.util.ArrayList;
import java.util.List;

/// The files a test writes, built from their parts in the words the code reads them by: the
/// Markdown of a page or an issue, its header, its title, a heading, a comment, a fence, a list, a
/// row, a link, an image, a status label, and the file of the people. A nugget is built by
/// `NuggetFixtures`, and what Jira gets by `WikiFixtures`.
public final class FileFixtures {

    private FileFixtures() {}

    /// The header of a file: a key and what it says, and the next key.
    public static List<String> header(String... keysAndValues) {
        List<String> lines = new ArrayList<>(List.of(Pages.HEADER));
        for (int at = 0; at < keysAndValues.length; at += 2) {
            lines.add("%s: %s".formatted(keysAndValues[at], keysAndValues[at + 1]));
        }
        lines.add(Pages.HEADER);
        return lines;
    }

    /// The name of a file of Markdown: its folders, and the file.
    static String md(String... parts) {
        return String.join("/", parts) + Pages.MD;
    }

    /// The line a file names its page or its issue with.
    public static String title(String title) {
        return Pages.TITLE + title;
    }

    public static String comment(String holds) {
        return "%s %s %s".formatted(Markdown.COMMENT_OPENS, holds, Markdown.COMMENT_CLOSES);
    }

    /// A comment over two lines.
    static List<String> comment(String first, String last) {
        return List.of(
                "%s %s".formatted(Markdown.COMMENT_OPENS, first),
                "%s %s".formatted(last, Markdown.COMMENT_CLOSES));
    }

    /// A code block: what follows the fence on its line, and the lines it holds.
    public static List<String> fence(String says, String... lines) {
        return lines(Markdown.FENCE + says, List.of(lines), Markdown.FENCE);
    }

    /// The fence of a drawing of draw.io that is on its page: it names the drawing, and holds
    /// nothing.
    static List<String> drawio(String name) {
        return List.of(FromStorage.DRAWIO + name, Markdown.FENCE);
    }

    /// A block edited in both places, as a pull leaves it: the file's lines, then the page's.
    static List<String> betweenTheMarks(String ours, String theirs) {
        return List.of(
                Markdown.OURS_MARK, ours, Markdown.BETWEEN_MARK, theirs, Markdown.THEIRS_MARK);
    }

    /// A quote: each of its lines behind the mark, which stands alone where a line is empty.
    static List<String> quote(Object... parts) {
        return lines(parts).stream()
                .map(line -> line.isEmpty() ? Markdown.QUOTE : Markdown.QUOTED + line)
                .toList();
    }

    /// A heading under the title.
    public static String heading(String text) {
        return "## " + text;
    }

    /// An item of a list.
    static String item(String text) {
        return "- " + text;
    }

    /// An item under an item, two spaces a level.
    static String nested(String text) {
        return "  " + item(text);
    }

    /// An item of a numbered list.
    static String numbered(String text) {
        return "1. " + text;
    }

    static String bold(String text) {
        return "**%s**".formatted(text);
    }

    /// Text as code, within a line.
    public static String code(String text) {
        return "`%s`".formatted(text);
    }

    static String link(String label, String address) {
        return "[%s](%s)".formatted(label, address);
    }

    /// The name of a page in double brackets: a link to it.
    static String inBrackets(String name) {
        return "[[%s]]".formatted(name);
    }

    /// A row of a table, a cell each.
    public static String row(String... cells) {
        String between = " %s ".formatted(Markdown.BAR);
        return "%s %s %s".formatted(Markdown.BAR, String.join(between, cells), Markdown.BAR);
    }

    /// The first row of a table without a header, for that many columns: its cells are empty.
    static String emptyRow(int columns) {
        return Markdown.BAR + (" " + Markdown.BAR).repeat(columns);
    }

    /// The line under the first row of a table, for that many columns.
    static String separator(int columns) {
        return Markdown.BAR + ("---" + Markdown.BAR).repeat(columns);
    }

    static String image(String alt, String path) {
        return "![%s](%s)".formatted(alt, path);
    }

    /// A status label: its word, in the colour.
    static String label(String word, String colour) {
        return "{status:%s:%s}".formatted(word, colour);
    }

    /// The parts as lines: a part is a line, or lines, or parts again.
    public static List<String> lines(Object... parts) {
        List<String> lines = new ArrayList<>();
        for (Object part : parts) {
            if (part instanceof List<?> many) {
                lines.addAll(lines(many.toArray()));
            } else {
                lines.add(part.toString());
            }
        }
        return lines;
    }

    /// The parts as the text of a file, each line closed.
    public static String file(Object... parts) {
        return String.join("\n", lines(parts)) + "\n";
    }

    /// What a command printed, a line each.
    static String printed(Object... lines) {
        return file(lines);
    }

    /// The cells of a line a command prints with a tab between them.
    static String tabbed(String... cells) {
        return String.join(Issues.BETWEEN, cells);
    }

    /// The file of the people: a name as a page writes it, `@First.Last`, and its account id, and
    /// the next name.
    static String people(String... namesAndAccounts) {
        String[] entries = namesAndAccounts.clone();
        for (int at = 0; at < entries.length; at += 2) {
            entries[at] = entries[at].substring(People.AT.length());
        }
        return SettingsFixtures.settings().section(People.SECTION, entries).text();
    }
}
