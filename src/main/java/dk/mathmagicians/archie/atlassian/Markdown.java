package dk.mathmagicians.archie.atlassian;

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
