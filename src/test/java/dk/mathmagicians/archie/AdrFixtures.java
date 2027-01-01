package dk.mathmagicians.archie;

import dk.mathmagicians.archie.atlassian.FileFixtures;
import dk.mathmagicians.archie.atlassian.Markdown;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;

/// The records the tests of `archie adr` play on, built from their parts in the words `Adr` reads
/// them by: the settings that name their folders, a record with its rows, a line of its changelog,
/// what git is asked, and what is asked of the command. The records are invented, and the people
/// are the ones of `Gnomes`.
final class AdrFixtures {

    static final LocalDate TODAY = LocalDate.of(2026, 12, 12);

    /// the key of the folder of an entry
    static final String FOLDER = Settings.FOLDER;

    /// the statuses of a record, in the words the tool brings
    static final String DRAFT = ofTheTool(Adr.DRAFT);

    static final String IN_REVIEW = ofTheTool(Adr.IN_REVIEW);
    static final String DECIDED = ofTheTool(Adr.DECIDED);

    /// the words the guild has for two of them
    static final String PROPOSED = "PROPOSED";

    static final String ACCEPTED = "ACCEPTED";

    /// The user of GitHub, and the name an approval has for that user.
    static final String GITHUB_USER = "archie";

    static final String THE_USER = Adr.USER.formatted(GITHUB_USER);

    /// The folder of the records, and the one of the guild's: the burrow's set is the first.
    static final String RECORDS = "pages/adr";

    static final String RECORDS_OF_THE_GUILD = Gnomes.GUILD + "/adr";

    /// The records by their titles and their files: a file is named by the number of its record, as
    /// it is typed, and its title in small letters.
    static final String FIRST = "1";

    static final String SECOND = "2";

    /// the number of a record no folder has
    static final String NO_RECORD = "999";

    /// What git answers when it is asked for its version, and for a difference: of a record, and of
    /// a record of the guild.
    static final String A_VERSION_OF_GIT = "git version 2.47.1";

    static final String A_DIFFERENCE = lines("between the two");
    static final String A_DIFFERENCE_OF_THE_GUILD = lines("of the guild");

    /// the words a repository names for two statuses, in place of the tool's
    static final String UNDER_REVIEW = "Under review";

    static final String NOT_YET_ASKED = "Proposed";

    /// A subcommand that is none, a set no repository names, and the day a record was decided.
    static final String NO_SUBCOMMAND = "edit";

    static final String NO_SET = "gnomes";
    static final String A_DAY = "2026-12-01";

    /// a template that is the repository's own: its file, and what it holds
    static final String MINE = "mine.md";

    static final String ITS_TEMPLATE = "mine %s";

    /// the template of a folder: the line of its title, with a place for a number, a title, a day
    static final String OF_THE_FOLDER = FileFixtures.title("%s %s, %s");

    static final Decision HAT = aDecision(1, "The hat is pointed", "the-hat-is-pointed");
    static final Decision BEARD = aDecision(2, "The beard is white", "the-beard-is-white");
    static final Decision PAGES =
            aDecision(1, "Archie mirrors her pages", "archie-mirrors-her-pages");
    static final Decision SHORT = aDecision(1, "Short", "short");

    /// a record a folder holds already, with a number above the others
    static final Decision OLDER = aDecision(12, "An older one", "an-older-one");

    /// The history git has of a record: the commit of its decision under a newer one, two commits a
    /// test names, what changed since, and the code of a command no test named.
    static final String DECISION = "cb45b6a";

    static final String NEWER = "9d0e1f2";
    static final String A_COMMIT = "aaa1111";
    static final String ANOTHER_COMMIT = "bbb2222";
    static final String WHAT_CHANGED = lines("-three stages", "+four stages");
    static final int RED = 1;

    /// what the author says changed, and what claude says
    static final String SUMMARY = "four stages, where it passed three";

    static final String SUMMARY_OF_CLAUDE = "a release candidate passes four stages";

    /// the heading of the template of the tool that follows the table, and the changelog
    static final String IMPACT = FileFixtures.heading("Impact");

    /// how the template of the tool, `adr-template.md`, titles a record
    private static final String TITLED = FileFixtures.title("ADR%s: %s");

    /// the two lines a table of Markdown opens with, which the tool does not read
    private static final List<String> TABLE = List.of("| | |", "|---|---|");

    private AdrFixtures() {}

    /// The key of a setting under its section: `records` for `adr.records`.
    static String key(String setting) {
        return setting.substring(setting.lastIndexOf(Settings.OF) + Settings.OF.length());
    }

    /// What the tool brings for a setting.
    static String ofTheTool(String setting) {
        return SettingsFixtures.OF_THE_TOOL.value(setting);
    }

    /// What is said of a setting without a value: the names it is found under, the section first.
    static String noValue(String... names) {
        return Settings.NO_VALUE.formatted(Init.SETTINGS, String.join(Settings.OF, names));
    }

    /// The settings with one folder of the records, and what else the section says: a key and what
    /// it says, and the next key.
    static SettingsFixtures oneFolder(String... keysAndValues) {
        List<String> said = new ArrayList<>(List.of(key(Adr.RECORDS), RECORDS));
        said.addAll(List.of(keysAndValues));
        return SettingsFixtures.settings().section(Adr.COMMAND, said.toArray(String[]::new));
    }

    /// The settings with sets of the records, in that order: a name, and its folder or the entries
    /// it says, null where it says nothing.
    static String sets(Object... namesAndWhatTheySay) {
        Map<String, Object> records = entries(key(Adr.RECORDS), entries(namesAndWhatTheySay));
        DumperOptions block = new DumperOptions();
        block.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        return new Yaml(block).dump(entries(Adr.COMMAND, records));
    }

    /// The two sets, each a name and a folder.
    static String twoSets() {
        return sets(Gnomes.BURROW, RECORDS, Gnomes.GUILD, RECORDS_OF_THE_GUILD);
    }

    /// The entries of a setting, in that order: a key and what it says, and the next key.
    static Map<String, Object> entries(Object... keysAndValues) {
        Map<String, Object> entries = new LinkedHashMap<>();
        for (int at = 0; at < keysAndValues.length; at += 2) {
            entries.put(keysAndValues[at].toString(), keysAndValues[at + 1]);
        }
        return entries;
    }

    /// A line of a person's `.archie`: a name and its value.
    static String line(String name, Object value) {
        return Init.LINE.formatted(name, value);
    }

    /// The lines as a text, each line closed: a file, and what a command printed.
    static String lines(Object... lines) {
        return FileFixtures.file(lines);
    }

    /// The words of a command as a terminal gives them: a part of several words is several.
    static String[] words(String... parts) {
        return String.join(" ", parts).split(" ");
    }

    /// A summary as a sentence, with the full stop the changelog leaves out.
    static String sentence(String summary) {
        return summary + ".";
    }

    /// A record of the team: the number `add` gives it, its title, the title in small letters its
    /// file is named by, and that file.
    record Decision(int number, String title, String name) {
        String file() {
            return named(number, name);
        }
    }

    static Decision aDecision(int number, String title, String inSmallLetters) {
        return new Decision(number, title, inSmallLetters);
    }

    /// The file of a record: its number, and its title in small letters.
    static String named(int number, String inSmallLetters) {
        return Adr.NAMED.formatted(number, inSmallLetters);
    }

    /// The line a record is titled with.
    static String titled(int number, String title) {
        return TITLED.formatted(Adr.NUMBER.formatted(number), title);
    }

    /// The title as the template of the tool holds it, for `add` to fill in.
    static String titleOfTheTemplate() {
        return TITLED.formatted(Adr.THE_NUMBER, Adr.THE_TITLE);
    }

    /// A row of the table a record opens with: its name, and what it says.
    static String row(String name, String says) {
        return Adr.ROW.formatted(name, says);
    }

    /// A row whose first cell is empty, as the template of the tool heads its qualities.
    static String headed(String... cells) {
        return String.join(" ", Markdown.BAR, FileFixtures.row(cells));
    }

    /// A row of the qualities nobody scored: its name, and that many cells, empty.
    static String unscored(String name, int cells) {
        return String.join(" ", Markdown.BAR, name, FileFixtures.emptyRow(cells));
    }

    /// A record as its file holds it: its title, and the rows of the table it opens with.
    static String aRecord(String title, String... rows) {
        List<String> lines = new ArrayList<>(List.of(title));
        if (rows.length > 0) {
            lines.add("");
            lines.addAll(TABLE);
            lines.addAll(List.of(rows));
        }
        return FileFixtures.file(lines);
    }

    /// The row of that name as the tool signs it today: the day, and who writes.
    static String signed(String name, String author) {
        return row(name, Adr.STAMP.formatted(TODAY, author));
    }

    /// The status of a record and who approved it, as its two rows say them.
    static List<String> stamped(String status, String... approvers) {
        return List.of(status, String.join(Adr.AND, approvers));
    }

    /// What the rows of those names say in a record, in the order of its file.
    static List<String> said(List<String> lines, String... names) {
        Pattern named = Adr.rows(names);
        return lines.stream()
                .map(named::matcher)
                .filter(Matcher::matches)
                .map(row -> row.group(row.groupCount()))
                .toList();
    }

    /// A line `list` prints: the number of a record, its status, its day, and its title.
    static String listed(int number, String status, Object day, String title) {
        return String.join(
                Adr.BETWEEN, Adr.NUMBER.formatted(number), status, day.toString(), title);
    }

    /// The changelog as a record holds it under its table: its lines, and the label of the tool.
    static String logged(String... entries) {
        List<String> lines = new ArrayList<>(List.of(Adr.CHANGELOG, ""));
        lines.addAll(List.of(entries));
        lines.addAll(List.of("", Adr.LABEL, ""));
        return FileFixtures.file(lines);
    }

    /// The line of a decision of today, and who approved.
    static String decided(String... approvers) {
        return Adr.DECIDED_BY.formatted(TODAY, String.join(Adr.AND, approvers));
    }

    /// The line of an approver the author wrote in place of the one before.
    static String fixed(String author, String named, String before) {
        return Adr.FIXED.formatted(Adr.STAMP.formatted(TODAY, author), named, before);
    }

    /// The line of an update without a summary, since the commit, of the record of that number.
    static String updated(String author, String commit, int number) {
        return Adr.UPDATED_SINCE.formatted(TODAY, author, commit, "", commit, number);
    }

    /// The line of an update with its summary.
    static String updated(String author, String commit, String summary, int number) {
        String summarized = Adr.AND + summary;
        return Adr.UPDATED_SINCE.formatted(TODAY, author, commit, summarized, commit, number);
    }

    /// A path as git and the settings name it: its folders, and the file.
    static String path(String... parts) {
        return String.join("/", parts);
    }

    /// A command as it is typed, by which a test names what the machine answers.
    static String typed(List<String> command) {
        return String.join(" ", command);
    }

    /// What git is asked, as it is typed.
    static String git(String... words) {
        List<String> command = new ArrayList<>(List.of(Adr.GIT));
        command.addAll(List.of(words));
        return typed(command);
    }

    /// What git is asked for the commits in which the row of the status changed.
    static String history(String status, String path) {
        return git(
                Adr.LOG, Adr.SHORT, Adr.CHANGED + row(Adr.STATUS, status), Adr.PATH_FOLLOWS, path);
    }

    /// What git is asked for a file as a commit holds it.
    static String held(String commit, String path) {
        return git(Adr.SHOW, Adr.HELD.formatted(commit, path));
    }

    /// What git is asked for the difference of a file since a commit, or between two.
    static String difference(String path, String... commits) {
        List<String> words = new ArrayList<>(List.of(Adr.DIFF));
        words.addAll(List.of(commits));
        words.addAll(List.of(Adr.PATH_FOLLOWS, path));
        return git(words.toArray(String[]::new));
    }

    /// The refusal of a command that is no form of `archie adr`.
    static String usage() {
        return Refused.usage(Adr.USAGE).getMessage();
    }

    /// What is asked of `archie adr`, by its words alone.
    static Asking asking(String... words) {
        return new Asking(List.of(words));
    }

    /// What is asked of `archie adr`, built from its words: a test names what differs from the
    /// words alone.
    static final class Asking {
        private final List<String> words;
        private int filesFrom = Adr.Asked.NO_DASHES;
        private List<String> approvers = List.of();
        private boolean aiSummary;
        private String records;
        private List<String> fixed = List.of();

        private Asking(List<String> words) {
            this.words = new ArrayList<>(words);
        }

        /// The names of `--approver`.
        Asking approvedBy(String... approvers) {
            this.approvers = List.of(approvers);
            return this;
        }

        /// The names of `--fix-approver`.
        Asking fixedTo(String... names) {
            this.fixed = List.of(names);
            return this;
        }

        /// The set of `--records`.
        Asking on(String records) {
            this.records = records;
            return this;
        }

        Asking withAiSummary() {
            this.aiSummary = true;
            return this;
        }

        /// The words after `--`.
        Asking afterTheDashes(String... words) {
            this.filesFrom = this.words.size();
            this.words.addAll(List.of(words));
            return this;
        }

        Adr.Asked asked() {
            return new Adr.Asked(
                    List.copyOf(words), filesFrom, approvers, aiSummary, records, fixed);
        }
    }
}
