package dk.mathmagicians.archie.atlassian;

import java.util.List;

/// The description of an issue as Jira takes it, wiki markup built from its parts. `Wiki` spells a
/// mark where it writes it, so the marks are spelled here, once.
final class WikiFixtures {

    private WikiFixtures() {}

    /// The parts of a description, an empty line after each.
    static String description(Object... parts) {
        return FileFixtures.file(List.of(parts).stream().map(part -> List.of(part, "")).toList());
    }

    /// A heading of that level.
    static String h(int level, String text) {
        return "h%d. %s".formatted(level, text);
    }

    /// An item of a list, a star a level.
    static String bullet(int level, String text) {
        return "*".repeat(level) + " " + text;
    }

    /// An item of a numbered list.
    static String number(String text) {
        return "# " + text;
    }

    static String strong(String text) {
        return "*%s*".formatted(text);
    }

    /// Text as code, within a line.
    static String monospace(String text) {
        return "{{%s}}".formatted(text);
    }

    static String linked(String label, String address) {
        return "[%s|%s]".formatted(label, address);
    }

    /// The first row of a table, a cell each.
    static String headerRow(String... cells) {
        return "||" + String.join("||", cells) + "||";
    }

    /// A row of a table under its first, a cell each.
    static String cells(String... cells) {
        return "|" + String.join("|", cells) + "|";
    }

    /// A code block in its language, and the lines it holds.
    static List<String> codeBlock(String language, String... lines) {
        return FileFixtures.lines(Wiki.CODE_IN.formatted(language), List.of(lines), Wiki.CODE);
    }
}
