package dk.mathmagicians.archie.atlassian;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/// The Markdown a page and an issue are written in, as both renderers read it: what a link, a
/// heading, an item, and a row of a table look like.
final class Markdown {

    static final Pattern LINK = Pattern.compile("\\[[^\\]]+\\]\\([^)]+\\)");
    static final Pattern BOLD = Pattern.compile("\\*\\*[^*]+\\*\\*");
    static final Pattern HEADING = Pattern.compile("^#+ .*");
    static final Pattern ITEM = Pattern.compile("^ *(-|[0-9]+\\.) .*");

    /// the row under the head of a table, `|---|---|`, read without its outer bars
    static final Pattern SEPARATOR = Pattern.compile("^[-:| ]+$");

    static final String FENCE = "```";
    static final String BAR = "|";

    /// a fold, as a browser folds it: its first and its last line, and the line of its title
    static final String FOLD = "<details>";

    static final String FOLD_END = "</details>";
    static final String SUMMARY = "<summary>%s</summary>";
    static final Pattern SUMMARY_OF = Pattern.compile("^<summary>(.*)</summary>$");

    static final String COMMENT_OPENS = "<!--";
    static final String COMMENT_CLOSES = "-->";
    private static final char CODE = '`';
    private static final Pattern CLOSING_COMMENT = Pattern.compile("^[ \\t]*<!--[ \\t]*/");

    /// stands in for `\|`, a bar a cell holds, while a row is split at its bars
    static final String ESCAPED_BAR = "\u001c";

    private static final Pattern BLANK = Pattern.compile("^[ \\t]*$");
    private static final Pattern WEB = Pattern.compile("^https?:.*");
    private static final Pattern NOT_OF_A_LANGUAGE = Pattern.compile("[^A-Za-z0-9]");
    private static final Pattern OUTER_SPACE = Pattern.compile("^[ \\t]+|[ \\t]+$");
    private static final Pattern OPENING_BAR = Pattern.compile("^\\| ?");
    private static final Pattern CLOSING_BAR = Pattern.compile(" ?\\|[ \\t]*$");
    private static final Pattern BULLET = Pattern.compile("^- ");
    private static final Pattern NUMBER = Pattern.compile("^[0-9]+\\. ");

    private Markdown() {}

    static boolean blank(String line) {
        return BLANK.matcher(line).matches();
    }

    /// The lines a reader of the Markdown is shown: without its comments, `<!-- -->`. A line that
    /// held a comment and nothing else is left out, as if it was never written. The header, a
    /// fence, and `code` keep what they hold.
    static List<String> shown(List<String> lines) {
        return read(lines).stream().filter(Line::isShown).map(Line::shown).toList();
    }

    /// A line as it is written, as a reader is shown it, and the comments it holds. A line that
    /// held a comment and nothing else is shown as nothing, null.
    private record Line(String written, String shown, String comments) {

        boolean isShown() {
            return shown != null;
        }

        /// The comment of a line of its own closes what one before it opened, as `<!-- /nugget
        /// -->`.
        boolean closes() {
            return CLOSING_COMMENT.matcher(written).find();
        }

        boolean isShownAs(String line) {
            return isShown() && shown.stripTrailing().equals(line.stripTrailing());
        }
    }

    private static List<Line> read(List<String> lines) {
        List<Line> read = new ArrayList<>();
        int body = Pages.body(lines);
        boolean inFence = false;
        boolean inComment = false;
        for (int number = 0; number < lines.size(); number++) {
            String line = lines.get(number);
            if (number < body) {
                read.add(new Line(line, line, ""));
                continue;
            }
            if (!inComment && line.startsWith(FENCE)) {
                inFence = !inFence;
                read.add(new Line(line, line, ""));
                continue;
            }
            if (inFence) {
                read.add(new Line(line, line, ""));
                continue;
            }
            StringBuilder kept = new StringBuilder();
            StringBuilder comments = new StringBuilder();
            boolean commented = inComment;
            boolean inCode = false;
            int at = 0;
            while (at < line.length()) {
                if (inComment) {
                    int closes = line.indexOf(COMMENT_CLOSES, at);
                    inComment = closes < 0;
                    int end = inComment ? line.length() : closes + COMMENT_CLOSES.length();
                    comments.append(line, at, end);
                    at = end;
                } else if (!inCode && line.startsWith(COMMENT_OPENS, at)) {
                    inComment = true;
                    commented = true;
                    comments.append(COMMENT_OPENS);
                    at += COMMENT_OPENS.length();
                } else {
                    inCode ^= line.charAt(at) == CODE;
                    kept.append(line.charAt(at++));
                }
            }
            boolean shown = !commented || !blank(kept.toString());
            read.add(new Line(line, shown ? kept.toString() : null, comments.toString()));
        }
        return read;
    }

    /// The lines of a page as they are pulled, with the comments its file holds: a page never holds
    /// one. A line the page still has is the line of the file. A comment on a line of its own stays
    /// before the line it stood before, and one that closes after the line it stood after. Where
    /// the text between was edited, the comments stay around the new text, and a comment within a
    /// line that is gone stands on a line of its own after it.
    static List<String> withTheCommentsOf(List<String> file, List<String> pulled) {
        List<Line> ours = read(file).subList(Pages.body(file), file.size());
        int[][] common = common(ours, pulled);
        List<String> kept = new ArrayList<>();
        List<String> before = new ArrayList<>();
        List<String> after = new ArrayList<>();
        boolean edited = false;
        int our = 0;
        int their = 0;
        while (our < ours.size() || their < pulled.size()) {
            Line line = our < ours.size() ? ours.get(our) : null;
            if (line != null && !line.isShown()) {
                if (edited) {
                    after.add(line.written());
                } else if (line.closes()) {
                    kept.add(line.written());
                } else {
                    before.add(line.written());
                }
                our++;
            } else if (line != null && their < pulled.size() && line.isShownAs(pulled.get(their))) {
                move(before, kept);
                move(after, kept);
                edited = false;
                kept.add(line.written());
                our++;
                their++;
            } else if (line == null
                    || (their < pulled.size() && common[our][their + 1] > common[our + 1][their])) {
                kept.add(pulled.get(their++));
            } else {
                move(before, kept);
                if (!blank(line.comments())) {
                    after.add(line.comments().strip());
                }
                edited = true;
                our++;
            }
        }
        move(before, kept);
        move(after, kept);
        return kept;
    }

    private static void move(List<String> comments, List<String> kept) {
        kept.addAll(comments);
        comments.clear();
    }

    /// How many lines the file and the page have in common from a line of each on, in their order.
    private static int[][] common(List<Line> ours, List<String> pulled) {
        int[][] common = new int[ours.size() + 1][pulled.size() + 1];
        for (int our = ours.size() - 1; our >= 0; our--) {
            for (int their = pulled.size() - 1; their >= 0; their--) {
                Line line = ours.get(our);
                if (!line.isShown()) {
                    common[our][their] = common[our + 1][their];
                } else if (line.isShownAs(pulled.get(their))) {
                    common[our][their] = 1 + common[our + 1][their + 1];
                } else {
                    common[our][their] = Math.max(common[our + 1][their], common[our][their + 1]);
                }
            }
        }
        return common;
    }

    /// An address of the web, and no file of the repository.
    static boolean web(String path) {
        return WEB.matcher(path).matches();
    }

    /// The language a fence names, after its three backticks.
    static String language(String named) {
        return NOT_OF_A_LANGUAGE.matcher(named).replaceAll("");
    }

    /// A row of a table without its outer bars, each `\|` of a cell as [#ESCAPED_BAR].
    static String row(String written) {
        String escaped = written.replace("\\" + BAR, ESCAPED_BAR);
        return CLOSING_BAR.matcher(OPENING_BAR.matcher(escaped).replaceFirst("")).replaceFirst("");
    }

    /// A cell of a row without the space around it, each [#ESCAPED_BAR] as the bar a cell shows.
    static String cell(String written, String bar) {
        return OUTER_SPACE.matcher(written).replaceAll("").replace(ESCAPED_BAR, bar);
    }

    /// An item of a list without its bullet.
    static String bulleted(String item) {
        return BULLET.matcher(item).replaceFirst("");
    }

    /// An item of a list without its number.
    static String numbered(String item) {
        return NUMBER.matcher(item).replaceFirst("");
    }
}
