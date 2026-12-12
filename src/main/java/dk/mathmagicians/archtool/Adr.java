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

/// The commands of `arch-tool adr`: an architecture decision record is a page, a `.md` file in the
/// folder of the records, `adr<number>-<the title in small letters>.md`.
final class Adr {

    static final String HELP =
            """
            Keep the architecture decision records, a file per decision, in docs/adr, or in the
            folder the setting adr.records of arch-tool.yaml names.

            USAGE
              arch-tool adr <subcommand> [flags] [--] [<title>...]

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
                                      line ADR_APPROVER=<name> of your .arch-tool, else your user
                                      of GitHub, as @<user>
              -h, --help              Show help for a command

            EXAMPLES
              $ arch-tool adr init
              $ arch-tool adr add We mirror our pages from Markdown
              $ arch-tool adr list | grep Draft
              $ arch-tool adr edit 1
              $ arch-tool adr edit 1 --approver @Archie.Diagnome --approver @Greta.Gnome
            """;

    /// The template of a folder: a sample, so that it is no page of the folder.
    static final String TEMPLATE = "adr-template.md.sample";

    /// The name, in a person's `.arch-tool`, of how their name is spelled in an approval.
    static final String APPROVER = "ADR_APPROVER";

    private static final Pattern NUMBERED = Pattern.compile("^adr(\\d+)-.*\\.md$");
    private static final Pattern FIELD = Pattern.compile("^\\| *(Status|Date) *\\| *(.*?) *\\|$");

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
                    List.of(settings.value("adr.draft")),
                    settings.value("adr.in-review"),
                    List.of());
        } else if (subcommand.equals("decide")) {
            Settings settings = Settings.ofOrDefaults(folder);
            move(
                    folder,
                    out,
                    rest,
                    List.of(settings.value("adr.draft"), settings.value("adr.in-review")),
                    settings.value("adr.decided"),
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
            throw new Refused(
                    "usage: arch-tool adr init | list | add <title>... | edit <number>"
                            + " [--approver <name>]... | review [<number>...] | decide"
                            + " [<number>...]");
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
            throw new Refused(
                    "no approver: name one with --approver, or with a line "
                            + APPROVER
                            + "=<name> in "
                            + Account.FILE);
        }
        return "@" + user;
    }

    /// Writes who approved the record into its row `Approved by`, in place of what the row says.
    private static void approve(Path record, List<String> approvers) {
        List<String> lines = lines(record);
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).matches("^\\| *Approved by *\\|.*\\|$")) {
                lines.set(i, "| Approved by | " + String.join(", ", approvers) + " |");
                write(record, lines);
                return;
            }
        }
        throw new Refused(record + " has no row | Approved by | to write the approvers into");
    }

    private static Path records(Path folder) {
        return records(folder, Settings.ofOrDefaults(folder));
    }

    private static Path records(Path folder, Settings settings) {
        return settings.path("adr.records");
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
                if (field.matches() && field.group(1).equals("Status")) {
                    if (from.contains(field.group(2))) {
                        lines.set(i, "| Status | " + to + " |");
                        write(file, lines);
                        if (!approvers.isEmpty()) {
                            approve(file, approvers);
                        }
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
            throw new Refused(template + " is there, and stays as it is");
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
                if (title.isEmpty() && line.startsWith("# ")) {
                    title = line.substring(2).replaceFirst("^ADR\\d+: ", "");
                } else if (field.matches() && field.group(1).equals("Status") && status.isEmpty()) {
                    status = field.group(2);
                } else if (field.matches() && field.group(1).equals("Date") && date.isEmpty()) {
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
        String number = String.format("%03d", last + 1);
        String name =
                title.toLowerCase(Locale.ROOT)
                        .replaceAll("[^a-z0-9]+", "-")
                        .replaceAll("^-|-$", "");
        Path file = records.resolve("adr" + number + "-" + name + ".md");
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
        Path named = settings.pathOr("adr.template", null);
        if (named != null && !Files.isRegularFile(named)) {
            throw new Refused(Init.SETTINGS + ": adr.template: " + named + " is no file");
        }
        Path own = named != null ? named : records.resolve(TEMPLATE);
        return Files.isRegularFile(own) ? String.join("\n", lines(own)) + "\n" : template();
    }

    private static Path numbered(Path records, String number) {
        if (!number.matches("\\d+")) {
            throw new Refused(number + " is no number of a record");
        }
        return files(records).stream()
                .filter(file -> number(file) == Integer.parseInt(number))
                .findFirst()
                .orElseThrow(() -> new Refused("no record has the number " + number));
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
