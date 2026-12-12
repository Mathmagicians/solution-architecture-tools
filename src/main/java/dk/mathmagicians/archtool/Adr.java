package dk.mathmagicians.archtool;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/// The commands of `archie adr`: an architecture decision record is a page, a `.md` file in the
/// folder of the records, `adr<number>-<the title in small letters>.md`.
final class Adr {

    static final String HELP =
            """
            Keep the architecture decision records, a file per decision, in docs/adr, or in the
            folder the setting adr.records of archie.yaml names.

            USAGE
              archie adr <subcommand> [flags] [--] [<title>...]

            SUBCOMMANDS
              init:             Write the template into the folder, adr-template.md.sample, to change as your own
              list:             The records, a line each, tab separated: number, status, date, title
              add <title>...:   A new record from the template, with the number after the last one
              edit <number>:    Open a record in your editor, VISUAL or EDITOR; with --approver, write who
                                approved it into the record, no editor opened
              review [<number>...]:   A record that is Draft becomes In review: what the pipeline of a
                                pull request runs
              decide [<number>...]:   A record that is Draft or In review becomes Decided, approved by
                                you: what the pipeline of a merge to main runs

            Without a number, review and decide take every record. Each prints the file of a record
            it changed.

            FLAGS
                  --approver <name>   Who approved the record, once per approver. Without it, the
                                      line ADR_APPROVER=<name> of your .archie, else your user
                                      of GitHub, as @<user>
              -h, --help              Show help for a command

            EXAMPLES
              $ archie adr init
              $ archie adr add We mirror our pages from Markdown
              $ archie adr list | grep Draft
              $ archie adr edit 1
              $ archie adr edit 1 --approver @Archie.Diagnome --approver @Greta.Gnome
            """;

    /// The template of a folder: a sample, so that it is no page of the folder.
    static final String TEMPLATE = "adr-template.md.sample";

    /// The name, in a person's `.archie`, of how their name is spelled in an approval.
    static final String APPROVER = "ADR_APPROVER";

    private static final String USAGE =
            "archie adr init | list | add <title>... | edit <number> [--approver <name>]... |"
                    + " review [<number>...] | decide [<number>...]";

    /// The settings, as `archie.yaml` names them.
    private static final String RECORDS = "adr.records";

    private static final String OWN_TEMPLATE = "adr.template";
    private static final String DRAFT = "adr.draft";
    private static final String IN_REVIEW = "adr.in-review";
    private static final String DECIDED = "adr.decided";

    /// A record is `adr<number>-<the title in small letters>.md`, its number of three digits.
    private static final String NAMED = "adr%03d-%s.md";

    private static final Pattern NUMBERED = Pattern.compile("^adr(\\d+)-.*\\.md$");
    private static final String NUMBER = "%03d";

    /// The rows of the table a record opens with, a name and a value.
    private static final String STATUS = "Status";

    private static final String DATE = "Date";
    private static final String APPROVED_BY = "Approved by";
    private static final String ROW = "| %s | %s |";
    private static final String ROW_NAMED = "^\\| *(%s) *\\| *(.*?) *\\|$";
    private static final Pattern FIELD = row(STATUS + "|" + DATE);
    private static final Pattern APPROVAL = row(APPROVED_BY);

    private static final String TITLE = "# ";
    private static final Pattern TITLE_NUMBER = Pattern.compile("^ADR\\d+: ");

    private static final String NO_APPROVER =
            "no approver: name one with --approver, or with a line %s=<name> in %s";
    private static final String NO_ROW = "%s has no row | %s | to write the approvers into";
    private static final String NO_TEMPLATE = "%s: %s: %s";
    private static final String NO_NUMBER = "%s is no number of a record";
    private static final String NO_RECORD = "no record has the number %s";

    private static Pattern row(String names) {
        return Pattern.compile(ROW_NAMED.formatted(names));
    }

    private static String row(String name, String value) {
        return ROW.formatted(name, value);
    }

    private static String approvedBy(List<String> approvers) {
        return row(APPROVED_BY, String.join(", ", approvers));
    }

    private Adr() {}

    /// Runs the subcommand the words name. A record that is added is dated `today`; `editor` opens
    /// a file for the person at the terminal.
    static void run(
            Path folder,
            PrintStream out,
            LocalDate today,
            Consumer<Path> editor,
            Account account,
            Supplier<String> githubUser,
            List<String> approvers,
            List<String> words) {
        String subcommand = words.isEmpty() ? "" : words.get(0);
        List<String> rest = words.subList(Math.min(1, words.size()), words.size());
        if (subcommand.equals("review")) {
            Settings settings = Settings.ofOrDefaults(folder);
            move(
                    folder,
                    out,
                    rest,
                    List.of(settings.value(DRAFT)),
                    settings.value(IN_REVIEW),
                    List.of());
        } else if (subcommand.equals("decide")) {
            Settings settings = Settings.ofOrDefaults(folder);
            move(
                    folder,
                    out,
                    rest,
                    List.of(settings.value(DRAFT), settings.value(IN_REVIEW)),
                    settings.value(DECIDED),
                    approvers.isEmpty() ? List.of(approver(account, githubUser)) : approvers);
        } else if (subcommand.equals("init") && rest.isEmpty()) {
            out.println(init(records(folder)));
        } else if (subcommand.equals("list") && rest.isEmpty()) {
            list(records(folder), out);
        } else if (subcommand.equals("add") && !rest.isEmpty()) {
            out.println(add(folder, today, String.join(" ", rest)));
        } else if (subcommand.equals("edit") && rest.size() == 1) {
            Path record = numbered(records(folder), rest.get(0));
            if (approvers.isEmpty()) {
                editor.accept(record);
            } else {
                approve(record, approvers);
                out.println(record);
            }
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
        return "@" + user;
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
    /// says whether it added one.
    private static boolean alsoApprovedBy(Path record, List<String> approvers) {
        List<String> lines = lines(record);
        for (int i = 0; i < lines.size(); i++) {
            Matcher row = APPROVAL.matcher(lines.get(i));
            if (row.matches()) {
                List<String> named = new ArrayList<>(List.of(row.group(2).split(" *, *")));
                List<String> added =
                        approvers.stream().filter(approver -> !named.contains(approver)).toList();
                if (added.isEmpty()) {
                    return false;
                }
                named.addAll(added);
                lines.set(i, approvedBy(named));
                write(record, lines);
                return true;
            }
        }
        return false;
    }

    private static Path records(Path folder) {
        return records(folder, Settings.ofOrDefaults(folder));
    }

    private static Path records(Path folder, Settings settings) {
        return settings.path(RECORDS);
    }

    /// Moves the records from one of the statuses to another, the numbered ones or else every
    /// record, and prints the file of each record it moved. With approvers, a record it moves gets
    /// them too.
    private static void move(
            Path folder,
            PrintStream out,
            List<String> numbers,
            List<String> from,
            String to,
            List<String> approvers) {
        Path records = records(folder);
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
                        }
                        out.println(file);
                    } else if (field.group(2).equals(to)
                            && !numbers.isEmpty()
                            && alsoApprovedBy(file, approvers)) {
                        out.println(file);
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

    private static Path init(Path records) {
        Path template = records.resolve(TEMPLATE);
        try {
            Files.createDirectories(records);
            Files.writeString(
                    template,
                    template(),
                    StandardCharsets.UTF_8,
                    java.nio.file.StandardOpenOption.CREATE_NEW);
        } catch (FileAlreadyExistsException e) {
            throw new Refused(Refused.IS_THERE, template);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return template;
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
                } else if (field.matches() && field.group(1).equals(DATE) && date.isEmpty()) {
                    date = field.group(2);
                }
            }
            out.println(String.join("\t", numbered.group(1), status, date, title));
        }
    }

    private static Path add(Path folder, LocalDate today, String title) {
        Settings settings = Settings.ofOrDefaults(folder);
        Path records = records(folder, settings);
        List<Path> files = files(records);
        int last = files.isEmpty() ? 0 : number(files.get(files.size() - 1));
        String number = NUMBER.formatted(last + 1);
        String name =
                title.toLowerCase(Locale.ROOT)
                        .replaceAll("[^a-z0-9]+", "-")
                        .replaceAll("^-|-$", "");
        Path file = records.resolve(NAMED.formatted(last + 1, name));
        try {
            Files.createDirectories(records);
            Files.writeString(
                    file,
                    templateOf(settings, records)
                            .replace("<number>", number)
                            .replace("<title>", title)
                            .replace("<date>", today.toString()),
                    StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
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
        try (InputStream template = ArchTool.resource("adr-template.md")) {
            return new String(template.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
