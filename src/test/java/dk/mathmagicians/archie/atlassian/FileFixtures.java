package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.SettingsFixtures;
import java.util.ArrayList;
import java.util.List;

/// The files a test writes, built from their parts in the words the code reads them by: the
/// Markdown of a page or an issue, its header, its title, a heading, a comment, a fence, a list, a
/// row, a link, an image, a status label, and the file of the people. A nugget is built by
/// `NuggetFixtures`, and what Jira gets by `WikiFixtures`.
public final class FileFixtures {

    /// what ends a line of a file
    public static final String LINE_BREAK = "\n";

    private FileFixtures() {}

    private static final String HERE = "dk.mathmagicians.archie.atlassian.FileFixtures#";

    /// the marks a test walks, as its `@MethodSource` names them
    static final String THE_MARKS = HERE + "theMarks";

    static final String THE_MARKS_A_COLLEAGUE_TYPES = HERE + "theMarksAColleagueTypes";

    /// The marks that open a block where they open a line, typed here: an item, a numbered item, a
    /// heading, a quote, and a row.
    static List<String> theMarks() {
        return List.of("-", "2.", "#", ">", "|");
    }

    /// The marks, and a mark behind the backslash a colleague typed before it.
    static List<String> theMarksAColleagueTypes() {
        List<String> typed = new ArrayList<>(theMarks());
        typed.addAll(List.of("\\-", "2\\."));
        return typed;
    }

    /// The header of a file: a key and what it says, and the next key.
    public static List<String> header(String... keysAndValues) {
        List<String> lines = new ArrayList<>(List.of(Pages.HEADER));
        for (int at = 0; at < keysAndValues.length; at += 2) {
            lines.add(Pages.SAYS.formatted(keysAndValues[at], keysAndValues[at + 1]));
        }
        lines.add(Pages.HEADER);
        return lines;
    }

    /// The name of a file in its tree: its folders, and the file.
    static String path(String... parts) {
        return String.join("/", parts);
    }

    /// The name of a file of Markdown: its folders, and the file.
    public static String md(String... parts) {
        return path(parts) + Pages.MD;
    }

    /// A line of a difference as git shows one: a line that goes, and a line that comes.
    static String goes(String line) {
        return "-" + line;
    }

    static String comes(String line) {
        return "+" + line;
    }

    /// The lines of a difference that go and that come, without the two that name its sides.
    static List<String> changed(String difference) {
        return difference
                .lines()
                .filter(line -> line.startsWith(goes("")) || line.startsWith(comes("")))
                .filter(line -> !line.startsWith(goes(goes(""))))
                .filter(line -> !line.startsWith(comes(comes(""))))
                .toList();
    }

    /// The line a file names its page or its issue with.
    public static String title(String title) {
        return Pages.TITLE + title;
    }

    public static String comment(String holds) {
        return String.join(" ", Markdown.COMMENT_OPENS, holds, Markdown.COMMENT_CLOSES);
    }

    /// A comment over two lines.
    static List<String> comment(String first, String last) {
        return List.of(
                String.join(" ", Markdown.COMMENT_OPENS, first),
                String.join(" ", last, Markdown.COMMENT_CLOSES));
    }

    /// A code block: what follows the fence on its line, and the lines it holds.
    public static List<String> fence(String says, String... lines) {
        return lines(Markdown.FENCE + says, List.of(lines), Markdown.FENCE);
    }

    /// What stands on one line, of a file and of a page: the parts of a line, and the lines of a
    /// paragraph as a page joins them.
    static String onOneLine(String... parts) {
        return String.join(" ", parts);
    }

    /// The fence that names a file beside its page: the language, the file, and nothing in it.
    static List<String> naming(String language, String file) {
        return fence(onOneLine(language, file));
    }

    /// The fence of a drawing drawn from Mermaid: it names the drawing, and holds the Mermaid.
    static List<String> mermaid(String drawing, List<String> lines) {
        return lines(Pull.OF_MERMAID + drawing, lines, Markdown.FENCE);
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
        return Markdown.HEADING_MARK + text;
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

    public static String bold(String text) {
        return "**%s**".formatted(text);
    }

    /// Text as code, within a line.
    public static String code(String text) {
        return "`%s`".formatted(text);
    }

    public static String link(String label, String address) {
        return FromStorage.LINKED.formatted(label, address);
    }

    /// An anchor, the place of a page a link leads to, by its name.
    static String anchor(String name) {
        return Markdown.ANCHOR.formatted(name);
    }

    /// Where a link to an anchor leads: the file of its page, none for the page that links, and the
    /// name of the anchor.
    public static String anchorOf(String file, String name) {
        return file + Markdown.AT_ANCHOR + name;
    }

    /// The name of a page in double brackets: a link to it.
    static String inBrackets(String name) {
        return Markdown.IN_BRACKETS.formatted(name);
    }

    /// A row of a table, a cell each.
    public static String row(String... cells) {
        String between = " " + Markdown.BAR + " ";
        return String.join(" ", Markdown.BAR, String.join(between, cells), Markdown.BAR);
    }

    /// The first row of a table without a header, for that many columns: its cells are empty.
    public static String emptyRow(int columns) {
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

    /// The parts as a text, a line each, without the line break that closes a file.
    public static String text(Object... parts) {
        return String.join(LINE_BREAK, lines(parts));
    }

    /// The parts as the text of a file, each line closed.
    public static String file(Object... parts) {
        return text(parts) + LINE_BREAK;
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
