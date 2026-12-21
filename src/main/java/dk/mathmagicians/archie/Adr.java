package dk.mathmagicians.archie;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/// The commands of `archie adr`: an architecture decision record is a page, a `.md` file in the
/// folder of the records, `adr<number>-<the title in small letters>.md`.
final class Adr {

    /// the example the help of the tool shows too
    static final String EXAMPLE = "archie adr add We mirror our pages from Markdown";

    static final String HELP =
            """
            I keep your architecture decision records (ADRs): one Markdown file per decision, in
            docs/adr. I number them, track their status, and keep their changelog. The deciding
            is yours.

            A record says its status in the file itself, and a command moves it on:

              Draft  ->  In review  ->  Decided  ->  In review  ->  Decided
              add        review         decide       update         decide

            USAGE
              archie adr list                                   show all records
              archie adr add <title>...                         create a record
              archie adr review [<number>...]                   Draft -> In review
              archie adr decide [<number>...]                   -> Decided, approved by you
              archie adr decide <number>... --fix-approver <name>
                                                                the right name, in place
              archie adr update <number> [<summary>...]         a decided record changed
              archie adr diff [<commit> [<commit>]] [--] [<number>...]
                                                                show what changed

            COMMANDS
              list     I print one line per record: number, status, date, title, tab separated.

              add      I write a new record from the template, as a Draft. You give the title, I
                       pick the next free number and sign it with your name:
                         archie adr add API blueprint   ->   docs/adr/adr003-api-blueprint.md

              review   I move a Draft to In review. Run it and commit before you open a pull
                       request: the pipeline fails on a record that is still Draft.

              decide   I move a record to Decided, write your name into "Approved by", and add
                       a line to the changelog. In a pull request the pipeline calls me for
                       this, when someone approves. On a record that is decided already:
                         --approver @you       I add your name beside the ones there
                         --fix-approver @you   I write your name in place of the ones there,
                                               and the changelog says who stood there

              update   Run it after you changed a decided record in your editor. I move it back
                       to In review, set "Approved by" to Pending, and add a line to the
                       changelog: the day, your name, your summary, and the command that shows
                       the change. The next approval decides it again.

              diff     I show what changed in a record since it was last decided. It reads as
                       git diff does: commits first, records after --.
                         archie adr diff 2                        since its last decision
                         archie adr diff cb45b6a -- 2             since that commit
                         archie adr diff cb45b6a 9d0e1f2 -- 2     between two commits

              Without a number, review, decide, and diff take every record. review, decide,
              and update print the files I changed, a line each, so a script can read them.
              A record you name that is there already gets a word from me, and stays as it is.

            FLAGS
                  --ai-summary        With update: I ask claude to write the summary from the
                                      diff. It needs the briefs on: archie init brief
                  --approver <name>   The name I write into "Approved by"; repeat it for more
                                      than one. Without it I take ADR_APPROVER of your .archie,
                                      else your GitHub user, as @<user>
                  --fix-approver <name>
                                      With decide and a number: the name I write in place of
                                      the ones a decided record has; repeat it for more than one
                  --records <name>    With any command: the set of records I work on, by its
                                      name under adr.records. Without it I take the first
              -h, --help              Show this help

            FILES
              docs/adr/                         The records. adr.records in archie.yaml names
                                                another folder, or several sets, a name and a
                                                folder each, with numbers of their own:
                                                  records:
                                                    burrow: docs/adr
                                                    guild: docs/guild/adr
                                                A set with words of its own for its statuses
                                                names its folder and the words:
                                                    guild:
                                                      folder: docs/guild/adr
                                                      decided: Accepted
              docs/adr/adr-template.md.sample   Your template, one per set, in its folder.
                                                archie init adr writes it where it is missing;
                                                adr.template names one file for every set.
              .claude/skills/archie-adr-summary/SKILL.md
                                                Your prompt for --ai-summary. archie init adr
                                                writes it; adr.ai-prompt names another file.

            The table at the top of a record and its changelog are mine to keep, and carry my
            glasses: [0]-[0]. The rest of the record is yours.

            EXAMPLES
              $ %s
              $ archie adr list | grep Draft
              $ archie adr review 1
              $ archie adr decide 1 --approver @Archie.Diagnome --approver @Greta.Gnome
              $ archie adr decide 1 --fix-approver @Greta.Gnome
              $ archie adr diff 1 | less
              $ archie adr update 1 a release candidate passes four stages, where it passed three
              $ archie adr update 1 --ai-summary
              $ archie adr list --records guild

            Lost? Start with archie adr list: it only reads.
            """
                    .formatted(EXAMPLE);

    /// The template of a folder: a sample, so that it is no page of the folder.
    static final String TEMPLATE = "adr-template.md.sample";

    /// The name, in a person's `.archie`, of how their name is spelled in an approval.
    static final String APPROVER = "ADR_APPROVER";

    /// the command, as it is typed, and what `archie init` takes for the template of the records
    static final String COMMAND = "adr";

    /// The subcommands, as they are typed; `diff` is the word git has for it too.
    static final String LIST = "list";

    static final String ADD = "add";
    static final String REVIEW = "review";
    static final String DECIDE = "decide";
    static final String UPDATE = "update";
    static final String DIFF = "diff";

    private static final String NAME = "archie-adr-summary";
    static final String SKILL = Brief.skill(NAME);
    private static final String SEED = Brief.packed(NAME);

    static String seed() {
        return Brief.seed(SEED);
    }

    static final String USAGE =
            "archie adr list | add <title>... | update <number> [<summary>... | --ai-summary] |"
                    + " diff [<commit> [<commit>]] [--] [<number>...] | review [<number>...] |"
                    + " decide [<number>...] | decide <number>... --fix-approver <name>...";

    /// The settings, as `archie.yaml` names them.
    static final String RECORDS = "adr.records";

    static final String OWN_TEMPLATE = "adr.template";
    static final String DRAFT = "adr.draft";
    static final String IN_REVIEW = "adr.in-review";
    static final String DECIDED = "adr.decided";

    /// the number of a record, of three digits
    static final String NUMBER = "%03d";

    /// A record is `adr<number>-<the title in small letters>.md`.
    static final String NAMED = "adr" + NUMBER + "-%s.md";

    private static final Pattern NUMBERED = Pattern.compile("^adr(\\d+)-.*\\.md$");

    /// between two names, and between the day and who writes
    static final String AND = ", ";

    /// The rows of the table a record opens with, a name and a value.
    static final String STATUS = "Status";

    /// a record written before `Created` has its day in this row
    static final String DATE = "Date";

    static final String CREATED = "Created";
    static final String UPDATED = "Updated";
    static final String APPROVED_BY = "Approved by";
    static final String PENDING = "Pending";

    /// a line of a table opens with it
    static final String BAR = "|";

    static final String ROW = "| %s | %s |";
    private static final String ROW_NAMED = "^\\| *(%s) *\\| *(.*?) *\\|$";

    /// between the names of a pattern that takes a row of any of them
    private static final String OR = "|";

    private static final Pattern FIELD = rows(STATUS, CREATED, DATE);

    /// the day and who writes, as a row and a line of the changelog say it
    static final String STAMP = "%s" + AND + "%s";

    /// a heading under the title, as the changelog has one
    static final String HEADING = "## ";

    static final String CHANGELOG = HEADING + "Changelog";
    private static final String ENTRY = "- ";
    static final String DECIDED_BY = ENTRY + STAMP + ": decided";
    static final String FIXED = ENTRY + "%s: approved by %s, in place of %s";
    static final String UPDATED_SINCE =
            ENTRY + STAMP + ": updated since %s%s. archie adr diff %s -- %d";

    /// the glasses of the logo: what the tool keeps in a record says so
    static final String LABEL = "<sub>`[0]-[0]` kept by `archie adr`</sub>";

    /// What git is asked, as it is typed: the commits that changed a line of a file, by their short
    /// names, the file as a commit holds it, and, after `--`, the path.
    static final String GIT = "git";

    static final String LOG = "log";
    static final String SHORT = "--format=%h";
    static final String CHANGED = "-S";
    static final String SHOW = "show";
    static final String HELD = "%s:./%s";
    static final String PATH_FOLLOWS = "--";

    static final String ON = COMMAND + ": on, " + GIT + " answers: %s";
    private static final String AI_PROMPT = "adr.ai-prompt";
    static final String NO_DECISION = "git holds no commit in which the record %s says %s";
    static final String AS_DECIDED =
            "Record %1$s is as it was decided at %2$s, every comma in place. Change its file, then"
                    + " call me: archie adr update %1$s";

    /// What a record that is named, and is where the command would bring it, gets said: its number,
    /// and who approved it.
    static final String IN_REVIEW_ALREADY =
            "Record %1$s is in review already. I will look for work elsewhere.";

    static final String DECIDED_ALREADY =
            "Record %1$s is decided already, approved by %2$s. I will go and dig for lost bits and"
                    + " bytes under the terminal.";
    static final String NOT_DECIDED_YET =
            "Record %1$s says %2$s, so no approval stands in it for me to fix. The first name goes"
                    + " in with: archie adr decide %1$s";
    private static final Pattern APPROVAL = rows(APPROVED_BY);

    static final String TITLE = "# ";
    private static final Pattern TITLE_NUMBER = Pattern.compile("^ADR\\d+: ");

    /// What a template names for `add` to fill in.
    static final String THE_NUMBER = "<number>";

    static final String THE_TITLE = "<title>";
    static final String THE_DATE = "<date>";
    static final String THE_AUTHOR = "<author>";

    /// a user of GitHub, as an approval spells one
    static final String USER = "@%s";

    /// between the cells of a line `list` prints
    static final String BETWEEN = "\t";

    static final String NO_APPROVER =
            "I need a name to stamp. Whisper it: --approver @you, or %s=@you in %s";
    private static final String NO_ROW = "%s has no row | %s | to write the approvers into";
    static final String NO_TEMPLATE = "%s: %s: %s";
    private static final String NO_NUMBER = "%s is no number of a record";
    static final String NO_RECORD =
            "I looked under every hat and found no record %s. The ones I keep: archie adr list";
    static final String NO_RECORDS_NAMED =
            "I looked on every shelf and found no records named %s. The ones I keep: %s";
    static final String NOT_NAMED =
            "My records stand on one shelf, %s, and it has no name. Name the folders under %s in"
                    + " %s, or leave --records out";

    /// The pattern of a row of one of the names: group 1 is the name, group 2 what the row says.
    static Pattern rows(String... names) {
        String any = Stream.of(names).map(Pattern::quote).collect(Collectors.joining(OR));
        return Pattern.compile(ROW_NAMED.formatted(any));
    }

    private static String row(String name, String value) {
        return ROW.formatted(name, value);
    }

    private static String approvedBy(List<String> approvers) {
        return row(APPROVED_BY, String.join(AND, approvers));
    }

    private Adr() {}

    /// What was asked of `archie adr`: its words, the subcommand first, and `filesFrom`, the place
    /// in them of the first word after `--`, or [#NO_DASHES] where no `--` was given. `records` is
    /// the name of the set the command works on, null for the first one the settings name. `fixed`
    /// are the names of `--fix-approver`, which go in place of the ones a record has.
    record Asked(
            List<String> words,
            int filesFrom,
            List<String> approvers,
            boolean aiSummary,
            String records,
            List<String> fixed) {
        static final int NO_DASHES = -1;

        Asked(List<String> words, int filesFrom, List<String> approvers, boolean aiSummary) {
            this(words, filesFrom, approvers, aiSummary, null, List.of());
        }

        Asked(List<String> words, List<String> approvers) {
            this(words, NO_DASHES, approvers, false);
        }
    }

    /// Runs the subcommand the words name. A record that is added is dated `today`; `machine` runs
    /// git, and the program that writes a summary. What the command changed is printed to `out`,
    /// and a line about a record it left to `err`.
    static void run(
            Path folder,
            PrintStream out,
            PrintStream err,
            LocalDate today,
            Account account,
            Supplier<String> githubUser,
            Slidev.Docker machine,
            Asked asked) {
        List<String> words = asked.words();
        List<String> approvers = asked.approvers();
        String subcommand = words.isEmpty() ? "" : words.get(0);
        List<String> rest = words.subList(Math.min(1, words.size()), words.size());
        String named = asked.records();
        if (subcommand.equals(REVIEW)) {
            Records set = set(folder, named);
            move(
                    set.folder(),
                    out,
                    err,
                    today,
                    rest,
                    List.of(set.draft()),
                    set.inReview(),
                    IN_REVIEW_ALREADY,
                    List.of());
        } else if (subcommand.equals(DECIDE) && !asked.fixed().isEmpty()) {
            if (rest.isEmpty() || !approvers.isEmpty()) {
                throw Refused.usage(USAGE);
            }
            Records set = set(folder, named);
            String stamp = stamp(today, author(account, githubUser));
            for (String number : rest) {
                Path record = numbered(set.folder(), number);
                fix(record, set.decided(), stamp, asked.fixed(), out, err);
            }
        } else if (subcommand.equals(DECIDE)) {
            Records set = set(folder, named);
            move(
                    set.folder(),
                    out,
                    err,
                    today,
                    rest,
                    List.of(set.draft(), set.inReview()),
                    set.decided(),
                    DECIDED_ALREADY,
                    approvers.isEmpty() ? List.of(approver(account, githubUser)) : approvers);
        } else if (subcommand.equals(LIST) && rest.isEmpty()) {
            list(set(folder, named).folder(), out);
        } else if (subcommand.equals(ADD) && !rest.isEmpty()) {
            String author = author(account, githubUser);
            out.println(add(folder, named, today, author, String.join(" ", rest)));
        } else if (subcommand.equals(UPDATE)
                && !rest.isEmpty()
                && (rest.size() == 1 || !asked.aiSummary())) {
            Records set = set(folder, named);
            Path record = numbered(set.folder(), rest.get(0));
            String summary = String.join(" ", rest.subList(1, rest.size()));
            update(
                    folder,
                    today,
                    account,
                    githubUser,
                    machine,
                    set,
                    record,
                    summary,
                    asked.aiSummary());
            out.println(record);
        } else if (subcommand.equals(DIFF)) {
            int numbersFrom = Math.max(1, asked.filesFrom());
            List<String> commits = words.subList(1, numbersFrom);
            if (commits.size() > 2) {
                throw Refused.usage(USAGE);
            }
            List<String> numbers = words.subList(numbersFrom, words.size());
            diff(folder, set(folder, named), out, machine, commits, numbers);
        } else {
            throw Refused.usage(USAGE);
        }
    }

    /// Who approves, as the approval spells it: the person's own [#APPROVER], else the user of
    /// GitHub.
    private static String approver(Account account, Supplier<String> githubUser) {
        String named = account.valueOr(APPROVER, null);
        if (named != null) {
            return named;
        }
        String user = githubUser.get();
        if (user == null || user.isBlank()) {
            throw new Refused(NO_APPROVER, APPROVER, Account.FILE);
        }
        return USER.formatted(user);
    }

    /// The records have no line that turns them off; git is what holds their history.
    static void check(Slidev.Docker machine, PrintStream out) {
        out.println(ON.formatted(git(machine, Archie.VERSION).lines().findFirst().orElse("")));
    }

    /// The name of the one who writes, or null where no place gives one.
    private static String author(Account account, Supplier<String> githubUser) {
        try {
            return approver(account, githubUser);
        } catch (Refused noName) {
            return null;
        }
    }

    /// A record that is decided goes back to review, and its changelog says since which commit; a
    /// record on its way to a first decision gets the row `Updated`.
    private static void update(
            Path folder,
            LocalDate today,
            Account account,
            Supplier<String> githubUser,
            Slidev.Docker machine,
            Records set,
            Path record,
            String words,
            boolean aiSummary) {
        String author = approver(account, githubUser);
        String stamp = stamp(today, author);
        if (!set.decided().equals(valueOf(lines(record), STATUS))) {
            write(record, with(lines(record), UPDATED, stamp, CREATED, DATE, STATUS));
            return;
        }
        int number = number(record);
        String commit = decidedAt(folder, machine, record, set.decided());
        if (commit == null) {
            throw new Refused(NO_DECISION, number, set.decided());
        }
        String diff = git(machine, DIFF, commit, PATH_FOLLOWS, path(folder, record));
        if (diff.isBlank()) {
            throw new Refused(AS_DECIDED, number, commit);
        }
        String summary =
                aiSummary
                        ? Brief.answer(folder, account, machine, AI_PROMPT, SKILL, SEED, diff)
                        : words;
        summary = summary.strip().replaceAll("\\.$", "");
        List<String> lines = lines(record);
        lines = with(lines, STATUS, set.inReview());
        lines = with(lines, APPROVED_BY, PENDING);
        lines = with(lines, UPDATED, stamp, CREATED, DATE, STATUS);
        String entry =
                UPDATED_SINCE.formatted(
                        today,
                        author,
                        commit,
                        summary.isEmpty() ? "" : AND + summary,
                        commit,
                        number);
        write(record, logged(lines, entry));
    }

    /// As `git diff <commit> -- <path>` reads, with the number of a record where the path stands.
    /// Without a commit, a record is compared with its last decision; without a number, every
    /// record that has one.
    private static void diff(
            Path folder,
            Records set,
            PrintStream out,
            Slidev.Docker machine,
            List<String> commits,
            List<String> numbers) {
        String decided = set.decided();
        Path records = set.folder();
        List<Path> files =
                numbers.isEmpty()
                        ? files(records)
                        : numbers.stream().map(number -> numbered(records, number)).toList();
        for (Path record : files) {
            List<String> against = commits;
            if (against.isEmpty()) {
                String commit = decidedAt(folder, machine, record, decided);
                if (commit == null && numbers.isEmpty()) {
                    continue;
                }
                if (commit == null) {
                    throw new Refused(NO_DECISION, number(record), decided);
                }
                against = List.of(commit);
            }
            List<String> asked = new ArrayList<>(List.of(DIFF));
            asked.addAll(against);
            asked.addAll(List.of(PATH_FOLLOWS, path(folder, record)));
            out.print(git(machine, asked.toArray(String[]::new)));
        }
    }

    /// The newest commit of git's history in which the record says it is decided, or null. `-S`
    /// also answers a commit that takes the status away, so each answer is read.
    private static String decidedAt(
            Path folder, Slidev.Docker machine, Path record, String decided) {
        String status = row(STATUS, decided);
        String path = path(folder, record);
        String commits = git(machine, LOG, SHORT, CHANGED + status, PATH_FOLLOWS, path);
        for (String commit : commits.lines().map(String::strip).toList()) {
            String held = HELD.formatted(commit, path);
            Slidev.Docker.Answer then = machine.run(List.of(GIT, SHOW, held));
            if (then.code() == 0 && then.printed().lines().anyMatch(status::equals)) {
                return commit;
            }
        }
        return null;
    }

    private static String git(Slidev.Docker machine, String... words) {
        List<String> command = new ArrayList<>(List.of(GIT));
        command.addAll(List.of(words));
        Slidev.Docker.Answer answer = machine.run(command);
        if (answer.code() != 0) {
            throw Refused.endedWith(String.join(" ", command), answer.code());
        }
        return answer.printed();
    }

    /// The record as git names it: from the folder the tool runs in, with slashes.
    private static String path(Path folder, Path record) {
        return folder.relativize(record).toString().replace('\\', '/');
    }

    private static String valueOf(List<String> lines, String name) {
        Pattern named = rows(name);
        return lines.stream()
                .map(named::matcher)
                .filter(Matcher::matches)
                .map(row -> row.group(2))
                .findFirst()
                .orElse(null);
    }

    /// The lines with the row of that name saying the value. A row that is not there yet is set
    /// under the first of the rows named `after` that is.
    private static List<String> with(
            List<String> lines, String name, String value, String... after) {
        Pattern named = rows(name);
        for (int i = 0; i < lines.size(); i++) {
            if (named.matcher(lines.get(i)).matches()) {
                lines.set(i, row(name, value));
                return lines;
            }
        }
        for (String above : after) {
            Pattern row = rows(above);
            for (int i = 0; i < lines.size(); i++) {
                if (row.matcher(lines.get(i)).matches()) {
                    lines.add(i + 1, row(name, value));
                    return lines;
                }
            }
        }
        return lines;
    }

    /// The lines with the entry as the last of the changelog. A record without a changelog gets one
    /// under the table it opens with, labelled as kept by the tool.
    private static List<String> logged(List<String> lines, String entry) {
        int heading = lines.indexOf(CHANGELOG);
        if (heading < 0) {
            int table = 0;
            while (table < lines.size() && !lines.get(table).startsWith(BAR)) {
                table++;
            }
            while (table < lines.size() && lines.get(table).startsWith(BAR)) {
                table++;
            }
            lines.addAll(table, List.of("", CHANGELOG, "", entry, "", LABEL));
            return lines;
        }
        int last = heading;
        for (int i = heading + 1; i < lines.size() && !lines.get(i).startsWith(HEADING); i++) {
            if (lines.get(i).startsWith(ENTRY)) {
                last = i;
            }
        }
        if (last == heading) {
            lines.addAll(heading + 1, List.of("", entry));
        } else {
            lines.add(last + 1, entry);
        }
        return lines;
    }

    private static void log(Path record, String entry) {
        write(record, logged(lines(record), entry));
    }

    /// The day and who writes, as a line of the changelog opens; the day alone where no place gives
    /// the name.
    private static String stamp(LocalDate today, String author) {
        return author == null ? today.toString() : STAMP.formatted(today, author);
    }

    /// Writes the approvers in place of the ones a decided record names, and its changelog says who
    /// stood there. A record that names them already stays as it is, with a line on `err`.
    private static void fix(
            Path record,
            String decided,
            String stamp,
            List<String> approvers,
            PrintStream out,
            PrintStream err) {
        List<String> lines = lines(record);
        String status = valueOf(lines, STATUS);
        if (!decided.equals(status)) {
            throw new Refused(NOT_DECIDED_YET, number(record), status);
        }
        String before = valueOf(lines, APPROVED_BY);
        String named = String.join(AND, approvers);
        if (named.equals(before)) {
            err.println(Archie.said(DECIDED_ALREADY.formatted(number(record), before)));
            return;
        }
        approve(record, approvers);
        log(record, FIXED.formatted(stamp, named, before));
        out.println(record);
    }

    /// Writes who approved the record into its row `Approved by`, in place of what the row says.
    private static void approve(Path record, List<String> approvers) {
        List<String> lines = lines(record);
        for (int i = 0; i < lines.size(); i++) {
            if (APPROVAL.matcher(lines.get(i)).matches()) {
                lines.set(i, approvedBy(approvers));
                write(record, lines);
                return;
            }
        }
        throw new Refused(NO_ROW, record, APPROVED_BY);
    }

    /// Adds the approvers the row `Approved by` does not name yet, after the ones it names, and
    /// answers the ones it added.
    private static List<String> alsoApprovedBy(Path record, List<String> approvers) {
        List<String> lines = lines(record);
        for (int i = 0; i < lines.size(); i++) {
            Matcher row = APPROVAL.matcher(lines.get(i));
            if (row.matches()) {
                List<String> named = new ArrayList<>(List.of(row.group(2).split(" *, *")));
                List<String> added =
                        approvers.stream().filter(approver -> !named.contains(approver)).toList();
                if (!added.isEmpty()) {
                    named.addAll(added);
                    lines.set(i, approvedBy(named));
                    write(record, lines);
                }
                return added;
            }
        }
        return List.of();
    }

    /// A set of records: its folder, and the words its records say their status in.
    private record Records(Path folder, String draft, String inReview, String decided) {}

    private static Records set(Path folder, String named) {
        return set(Settings.ofOrDefaults(folder), named);
    }

    /// The set of records a command works on: the one the settings hold under that name, or the
    /// first where no name is given. One folder, as `adr.records: docs/adr` names it, has no name.
    private static Records set(Settings settings, String named) {
        Map<String, Path> sets = settings.named(RECORDS);
        if (sets.isEmpty() && named == null) {
            return new Records(
                    settings.path(RECORDS),
                    settings.value(DRAFT),
                    settings.value(IN_REVIEW),
                    settings.value(DECIDED));
        }
        if (sets.isEmpty()) {
            throw new Refused(NOT_NAMED, settings.value(RECORDS), RECORDS, Init.SETTINGS);
        }
        String name = named == null ? sets.keySet().iterator().next() : named;
        if (!sets.containsKey(name)) {
            throw new Refused(NO_RECORDS_NAMED, named, String.join(AND, sets.keySet()));
        }
        return new Records(
                sets.get(name),
                word(settings, name, DRAFT),
                word(settings, name, IN_REVIEW),
                word(settings, name, DECIDED));
    }

    /// The word of a status: the one the entry of the set says, else the repository's.
    private static String word(Settings settings, String set, String status) {
        return settings.valueOr(Settings.own(RECORDS, set, status), settings.value(status));
    }

    /// Moves the records from one of the statuses to another, the numbered ones or else every
    /// record, and prints the file of each record it moved. With approvers, a record it moves gets
    /// them too, and its changelog the line of the decision. A numbered record that is there
    /// already, with nothing to add, gets the line `already` on `err`.
    private static void move(
            Path records,
            PrintStream out,
            PrintStream err,
            LocalDate today,
            List<String> numbers,
            List<String> from,
            String to,
            String already,
            List<String> approvers) {
        List<Path> files =
                numbers.isEmpty()
                        ? files(records)
                        : numbers.stream().map(number -> numbered(records, number)).toList();
        for (Path file : files) {
            List<String> lines = lines(file);
            for (int i = 0; i < lines.size(); i++) {
                Matcher field = FIELD.matcher(lines.get(i));
                if (field.matches() && field.group(1).equals(STATUS)) {
                    if (from.contains(field.group(2))) {
                        lines.set(i, row(STATUS, to));
                        write(file, lines);
                        if (!approvers.isEmpty()) {
                            approve(file, approvers);
                            log(file, DECIDED_BY.formatted(today, String.join(AND, approvers)));
                        }
                        out.println(file);
                    } else if (field.group(2).equals(to) && !numbers.isEmpty()) {
                        List<String> added = alsoApprovedBy(file, approvers);
                        if (!added.isEmpty()) {
                            log(file, DECIDED_BY.formatted(today, String.join(AND, added)));
                            out.println(file);
                        } else {
                            String approved = valueOf(lines, APPROVED_BY);
                            err.println(Archie.said(already.formatted(number(file), approved)));
                        }
                    }
                    break;
                }
            }
        }
    }

    private static void write(Path file, List<String> lines) {
        try {
            Files.writeString(file, String.join("\n", lines) + "\n", StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// The template of each folder of the records, which `archie init adr` writes.
    static List<Path> samples(Path folder) {
        Settings settings = Settings.ofOrDefaults(folder);
        Map<String, Path> sets = settings.named(RECORDS);
        List<Path> folders =
                sets.isEmpty() ? List.of(settings.path(RECORDS)) : List.copyOf(sets.values());
        return folders.stream().map(records -> records.resolve(TEMPLATE)).toList();
    }

    private static void list(Path records, PrintStream out) {
        for (Path file : files(records)) {
            Matcher numbered = NUMBERED.matcher(file.getFileName().toString());
            numbered.matches();
            String title = "";
            String status = "";
            String date = "";
            for (String line : lines(file)) {
                Matcher field = FIELD.matcher(line);
                if (title.isEmpty() && line.startsWith(TITLE)) {
                    title = TITLE_NUMBER.matcher(line.substring(TITLE.length())).replaceFirst("");
                } else if (field.matches() && field.group(1).equals(STATUS) && status.isEmpty()) {
                    status = field.group(2);
                } else if (field.matches() && !field.group(1).equals(STATUS) && date.isEmpty()) {
                    // the day stands before the author
                    date = field.group(2).split(",")[0].strip();
                }
            }
            out.println(String.join(BETWEEN, numbered.group(1), status, date, title));
        }
    }

    /// A null `author` leaves the day alone in the row `Created`.
    private static Path add(
            Path folder, String named, LocalDate today, String author, String title) {
        Settings settings = Settings.ofOrDefaults(folder);
        Records set = set(settings, named);
        Path records = set.folder();
        List<Path> files = files(records);
        int last = files.isEmpty() ? 0 : number(files.get(files.size() - 1));
        String number = NUMBER.formatted(last + 1);
        String name =
                title.toLowerCase(Locale.ROOT)
                        .replaceAll("[^a-z0-9]+", "-")
                        .replaceAll("^-|-$", "");
        Path file = records.resolve(NAMED.formatted(last + 1, name));
        String filled =
                templateOf(settings, records)
                        .replace(THE_NUMBER, number)
                        .replace(THE_TITLE, title)
                        .replace(THE_DATE, today.toString())
                        .replace(
                                author == null ? AND + THE_AUTHOR : THE_AUTHOR,
                                author == null ? "" : author);
        try {
            Files.createDirectories(records);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        // a template says the tool's word for a draft, and review moves the word of the set
        write(file, with(new ArrayList<>(Arrays.asList(filled.split("\\R"))), STATUS, set.draft()));
        return file;
    }

    /// The template a record is written from: the one the setting `adr.template` names, else the
    /// one of the folder, else the tool's.
    private static String templateOf(Settings settings, Path records) {
        Path named = settings.pathOr(OWN_TEMPLATE, null);
        if (named != null && !Files.isRegularFile(named)) {
            throw new Refused(
                    NO_TEMPLATE, Init.SETTINGS, OWN_TEMPLATE, Refused.noFile(named).getMessage());
        }
        Path own = named != null ? named : records.resolve(TEMPLATE);
        return Files.isRegularFile(own) ? String.join("\n", lines(own)) + "\n" : template();
    }

    private static Path numbered(Path records, String number) {
        if (!number.matches("\\d+")) {
            throw new Refused(NO_NUMBER, number);
        }
        return files(records).stream()
                .filter(file -> number(file) == Integer.parseInt(number))
                .findFirst()
                .orElseThrow(() -> new Refused(NO_RECORD, number));
    }

    /// The records of the folder, by their numbers.
    private static List<Path> files(Path records) {
        if (!Files.isDirectory(records)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(records)) {
            return files.filter(file -> NUMBERED.matcher(file.getFileName().toString()).matches())
                    .sorted(Comparator.comparingInt(Adr::number))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static int number(Path file) {
        Matcher numbered = NUMBERED.matcher(file.getFileName().toString());
        numbered.matches();
        return Integer.parseInt(numbered.group(1));
    }

    private static List<String> lines(Path file) {
        try {
            return new ArrayList<>(
                    Arrays.asList(Files.readString(file, StandardCharsets.UTF_8).split("\\R")));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// The template the tool brings.
    static String template() {
        try (InputStream template = Archie.resource("adr-template.md")) {
            return new String(template.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
