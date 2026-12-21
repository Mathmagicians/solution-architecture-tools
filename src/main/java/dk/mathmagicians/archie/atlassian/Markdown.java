package dk.mathmagicians.archie.atlassian;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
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

    /// The lines of a page as they are pulled, with each block of the file that says what a block
    /// of the page says as the file writes it: its line breaks, its links, and its comments. A
    /// block is what stands between two empty lines, and a fence and a fold are one each. `says` is
    /// what a pull reads of lines of the file once a push wrote them, null where it reads none.
    static List<String> withTheBlocksOf(
            List<String> file, List<String> pulled, Function<List<String>, String> says) {
        List<List<String>> ours = blocks(file);
        List<List<String>> theirs = blocks(pulled);
        List<String> written = ours.stream().map(Markdown::said).toList();
        List<String> pushed = ours.stream().map(says).toList();
        List<String> held = theirs.stream().map(Markdown::said).toList();
        boolean[][] same = new boolean[ours.size()][theirs.size()];
        int[][] common = new int[ours.size() + 1][theirs.size() + 1];
        for (int our = ours.size() - 1; our >= 0; our--) {
            for (int their = theirs.size() - 1; their >= 0; their--) {
                String page = held.get(their);
                same[our][their] = page.equals(written.get(our)) || page.equals(pushed.get(our));
                common[our][their] =
                        same[our][their]
                                ? 1 + common[our + 1][their + 1]
                                : Math.max(common[our + 1][their], common[our][their + 1]);
            }
        }
        List<String> kept = new ArrayList<>();
        boolean asTheFileEnds = false;
        int our = 0;
        int their = 0;
        while (their < theirs.size()) {
            if (our < ours.size() && same[our][their]) {
                asTheFileEnds = our == ours.size() - 1;
                their++;
                block(ours.get(our++), kept);
            } else if (our < ours.size() && common[our + 1][their] >= common[our][their + 1]) {
                our++;
            } else {
                asTheFileEnds = false;
                block(theirs.get(their++), kept);
            }
        }
        while (!asTheFileEnds && !kept.isEmpty() && blank(kept.get(kept.size() - 1))) {
            kept.remove(kept.size() - 1);
        }
        return kept;
    }

    /// A block after the ones that are kept, an empty line between them.
    private static void block(List<String> block, List<String> kept) {
        if (!kept.isEmpty() && !blank(kept.get(kept.size() - 1))) {
            kept.add("");
        }
        kept.addAll(block);
    }

    /// The blocks of the lines, each with the empty lines after it. A block that shows nothing, a
    /// comment on lines of its own, goes with the block after it, and the last one with the block
    /// before it.
    private static List<List<String>> blocks(List<String> lines) {
        List<List<String>> blocks = new ArrayList<>();
        List<String> block = new ArrayList<>();
        boolean inFence = false;
        int folds = 0;
        boolean ended = false;
        for (String line : lines) {
            if (ended && !blank(line) && !said(block).isEmpty()) {
                blocks.add(block);
                block = new ArrayList<>();
            }
            ended = false;
            block.add(line);
            if (line.startsWith(FENCE)) {
                inFence = !inFence;
            } else if (!inFence && line.equals(FOLD)) {
                folds++;
            } else if (!inFence && line.equals(FOLD_END)) {
                folds = Math.max(0, folds - 1);
            } else if (!inFence && folds == 0 && blank(line)) {
                ended = true;
            }
        }
        if (said(block).isEmpty() && !blocks.isEmpty()) {
            blocks.get(blocks.size() - 1).addAll(block);
        } else if (!block.isEmpty()) {
            blocks.add(block);
        }
        return blocks;
    }

    /// What lines show a reader, without their comments and the way they are broken.
    static String said(List<String> lines) {
        return String.join(" ", shown(lines)).replaceAll("\\s+", " ").strip();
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
