package dk.mathmagicians.archie;

import dk.mathmagicians.archie.atlassian.Confluence;
import dk.mathmagicians.archie.atlassian.Jira;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/// A second run changes nothing: a file that is there stays, but for the line `enabled` of a
/// section that is named.
final class Init {

    /// the command, as it is typed
    static final String COMMAND = "init";

    static final String SETTINGS = "archie.yaml";

    /// the example the help of the tool shows too
    static final String EXAMPLE = "archie init";

    static final String HELP =
            """
            Set this folder up for archie. Without a section, it writes archie.yaml, the settings
            of your site; a file that is there stays as it is. A section that needs something
            outside the tool is off until it is turned on: a site of Atlassian, Docker, claude.
            With a section, it turns that section on, and writes what the section needs. A second
            run changes nothing. At a terminal it asks how your name is spelled in an approval,
            while no place gives it.

            A section is on or off in three places. archie.yaml says it for everyone, and is
            committed. With --local, the line is your own, in .archie of this folder: for you, in
            this repository. With --global it is in ~/.archie: for you, in every repository. Your
            own line, as JIRA_ENABLED=false, wins over archie.yaml, and the one of this folder
            over the one of your home folder.

            USAGE
              archie init
              archie init <section>... [--off] [--local | --global]
              archie init --all [--off] [--local | --global]
              archie init --reset [--local | --global]

            SECTIONS
              confluence:   The pages; needs your site and an account
              jira:         The issues; needs your site and an account
              slidev:       The decks; needs Docker
              diagrams:     The drawings; needs Docker
              brief:        The briefs; needs claude. Writes the skill, the prompt of a brief
              adr:          The decision records; always on. Writes the template of the folder,
                            adr-template.md.sample, and the skill, the prompt of a summary, to
                            change as your own

            FLAGS
                  --all     Every section
                  --off     Turn the sections off, in place of on
                  --reset   Every section off, and your name for an approval out of .archie.
                            With --local or --global: your own lines out of that file, so
                            every section follows archie.yaml again
                  --local   Your own line, in .archie of this folder; archie.yaml stays
                  --global  Your own line, in ~/.archie; archie.yaml stays
              -h, --help    Show help for a command

            FILES
              archie.yaml   The settings of the repository, committed
              .archie       Your account, your tokens, and your own lines, never committed
              ~/.archie     The same, for every repository on this machine
              .archie.cache.yaml
                            What archie learned from your site and keeps, as the people a page
                            mentions; with confluence or jira on, its line goes into .gitignore

            EXAMPLES
              $ %s
              $ archie init confluence jira
              $ archie init slidev --off
              $ archie init jira --off --global
              $ archie init brief --local
              $ archie init --reset --global
              $ archie init brief && archie check
            """
                    .formatted(EXAMPLE);

    static final String NEXT =
            """
            archie: wrote archie.yaml. Next:
              1. fill in its values, each comment says where a value is found, and commit the file
              2. put your account and its API tokens in .archie, beside it, a name and a value per line
              3. keep .archie yours: chmod 600 .archie, and a line .archie in .gitignore
              4. turn on what you use: archie init <section>
            """;

    /// What a person at the terminal is asked, before the file is written.
    static final String ASK =
            "How is your name spelled in an approval, as @themathmagician is? Enter for your user"
                    + " of GitHub: ";

    private static final String USAGE =
            "archie init [<section>...] [--all] [--off] [--local | --global], or archie init"
                    + " --reset, which turns every section off; a section is one of %s, and %s is"
                    + " always on; --local or --global, one of the two, takes a section, --all, or"
                    + " --reset";
    static final String A_FRESH_ONE =
            Refused.IS_THERE + "; for a fresh one, delete it and archie init again";
    private static final String WROTE_NAME = "wrote your name for an approval into %s";
    static final String ADD_THE_LINE = Refused.IS_THERE + ": add the line %s";

    /// a line of a person's `.archie`: a name and its value
    static final String LINE = "%s=%s";

    private static final String IS_ON = "%s is on";
    private static final String IS_OFF = "%s is off";
    static final String NOT_FOUND = "%s is on, and %s is not found on the path";
    static final String NO_VALUE = "%s is on, and the setting %s has no value";
    static final String CHECK =
            "next, run archie check: it tests that external tools you have enabled work on this"
                    + " machine";
    static final String OFF_HERE =
            "%s is on in " + SETTINGS + ", and this machine turns it off: %s";
    private static final String ON_HERE =
            "%s is off in " + SETTINGS + ", and this machine turns it on: %s";
    static final String FORGOT_NAME = "forgot your name for an approval: the line %s is out of %s";
    static final String NAME_STAYS =
            "your name stays in %s: a reset forgets the one of this folder";
    private static final String IS_ON_IN = "%s is on in %s";
    static final String IS_OFF_IN = "%s is off in %s";
    private static final String FOLLOWS =
            "%s follows " + SETTINGS + " again: the line %s is out of %s";

    /// A section needs a program or a setting; the other is null.
    private record Needs(String section, Function<Settings, String> program, String setting) {}

    /// the file that names what git ignores
    static final String IGNORED = ".gitignore";

    /// the skill claude keeps the pages of Confluence by
    static final String PAGES = "archie-confluence";

    /// the skill claude keeps one home per fact by
    static final String DRY = "archie-dry";

    /// The records are no section: they need nothing outside the tool, so no line turns them off.
    private static final List<Needs> SECTIONS =
            List.of(
                    new Needs(Confluence.COMMAND, null, Confluence.HOST),
                    new Needs(Jira.COMMAND, null, Confluence.HOST),
                    new Needs(Slidev.SECTION, settings -> Archie.DOCKER, null),
                    new Needs(Diagrams.SECTION, settings -> Archie.DOCKER, null),
                    new Needs(Brief.SECTION, settings -> settings.value(Brief.PROGRAM), null));

    /// the line a section opens with, and the line of a setting that has no value
    static final String OPENS = "%s:";

    /// group 1 is the line up to its value, group 2 the value
    private static final Pattern ENABLED =
            Pattern.compile("^(\\s+" + Settings.ENABLED + ":\\s*)(\\S+)");

    static final String ENABLED_LINE = "  " + Settings.ENABLED + ": %s";

    /// a line at the margin that is no comment ends the section above it
    private static final Pattern NEXT_SECTION = Pattern.compile("^[^\\s#].*");

    /// `reset` is `all` and `off`, and the name of the person forgotten. `local` and `global` turn
    /// a section for the person alone: in `.archie` of the folder, and in the one of the home
    /// folder.
    record Asked(
            List<String> sections,
            boolean all,
            boolean off,
            boolean reset,
            boolean local,
            boolean global) {
        static final Asked NOTHING = new Asked(List.of(), false, false, false);

        /// For everyone: the line is the one of `archie.yaml`.
        Asked(List<String> sections, boolean all, boolean off, boolean reset) {
            this(sections, all, off, reset, false, false);
        }

        boolean forThePerson() {
            return local || global;
        }
    }

    private Init() {}

    /// Prints the name of the file it wrote, and what comes next as a hint.
    static int run(Path folder, PrintStream out, PrintStream err) {
        return run(folder, out, err, null);
    }

    /// As above, and with `approver`, the name the person at the terminal gave for an approval, it
    /// writes the name into the person's own `.archie` of the folder, for its owner only. A
    /// `.archie` that is there stays as it is, and the hint names the line to add.
    static int run(Path folder, PrintStream out, PrintStream err, String approver) {
        return run(folder, out, err, approver, Asked.NOTHING, Init::onThePath, null);
    }

    static boolean asks(Asked asked, Account account) {
        return asked.equals(Asked.NOTHING)
                && (account == null || account.valueOr(Adr.APPROVER, null) == null);
    }

    /// A null `account` is a machine without lines of a person. What is written goes to `out`, a
    /// file per line, and what is said to `err`.
    static int run(
            Path folder,
            PrintStream out,
            PrintStream err,
            String approver,
            Asked asked,
            Predicate<String> onThePath,
            Account account) {
        List<String> switched = switched(asked);
        if (asked.forThePerson()) {
            return forThePerson(folder, out, err, asked, switched, onThePath, account);
        }
        boolean records = !asked.off() && (asked.all() || asked.sections().contains(Adr.COMMAND));
        Path file = folder.resolve(SETTINGS);
        boolean written = false;
        try (InputStream template = Archie.resource(SETTINGS)) {
            Files.copy(template, file);
            written = true;
            err.print(NEXT);
        } catch (FileAlreadyExistsException e) {
            if (switched.isEmpty() && !records) {
                err.println(Archie.said(A_FRESH_ONE.formatted(SETTINGS)));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        for (String section : switched) {
            if (Settings.of(folder).on(section) == asked.off()) {
                write(file, turned(read(file), section, !asked.off()));
                written = true;
                err.println(Archie.said((asked.off() ? IS_OFF : IS_ON).formatted(section)));
            }
        }
        if (written) {
            out.println(SETTINGS);
        }
        Settings settings = Settings.of(folder);
        Settings here = Settings.of(folder, account);
        if (ofTheSite(settings) || ofTheSite(here)) {
            ignored(folder, Cache.FILE, out);
        }
        if (settings.on(Brief.SECTION)) {
            needed(folder, folder.resolve(Brief.SKILL), Brief.seed(), false, out, err);
            skill(folder, DRY, out, err);
        }
        if (settings.on(Brief.SECTION) && settings.on(Confluence.COMMAND)) {
            skill(folder, PAGES, out, err);
        }
        if (settings.on(Diagrams.SECTION)) {
            needed(folder, Diagrams.style(folder), Diagrams.seed(), false, out, err);
        }
        if (records) {
            for (Path sample : Adr.samples(folder)) {
                needed(folder, sample, Adr.template(), true, out, err);
            }
            needed(folder, folder.resolve(Adr.SKILL), Adr.seed(), false, out, err);
        }
        onThisMachine(here, onThePath, err);
        if (asked.reset() && account != null) {
            if (account.forget(false, Adr.APPROVER)) {
                err.println(Archie.said(FORGOT_NAME.formatted(Adr.APPROVER, Account.FILE)));
            }
            String place = account.placeOf(Adr.APPROVER);
            if (place != null) {
                err.println(Archie.said(NAME_STAYS.formatted(place)));
            }
        }
        // a colleague of a repository that has its settings still gets the file of their own
        if (approver != null
                && !approver.isBlank()
                && own(folder, LINE.formatted(Adr.APPROVER, approver.strip()), err)) {
            out.println(Account.FILE);
        }
        return Archie.OK;
    }

    /// Writes the line `<SECTION>_ENABLED` of each section into the person's own file, and with a
    /// reset takes it out, so the section follows `archie.yaml` again. The repository gets the line
    /// of the cache in `.gitignore`, and nothing else.
    private static int forThePerson(
            Path folder,
            PrintStream out,
            PrintStream err,
            Asked asked,
            List<String> switched,
            Predicate<String> onThePath,
            Account account) {
        boolean ofTheHomeFolder = asked.global();
        String place = ofTheHomeFolder ? Account.OF_THE_HOME_FOLDER : Account.FILE;
        boolean written = false;
        for (String section : switched) {
            String name = Settings.line(section);
            if (asked.reset()) {
                if (account.forget(ofTheHomeFolder, name)) {
                    written = true;
                    err.println(Archie.said(FOLLOWS.formatted(section, name, place)));
                }
            } else if (account.put(ofTheHomeFolder, name, String.valueOf(!asked.off()))) {
                written = true;
                err.println(
                        Archie.said(
                                (asked.off() ? IS_OFF_IN : IS_ON_IN).formatted(section, place)));
            }
        }
        if (written) {
            out.println(place);
        }
        Settings here = Settings.ofOrDefaults(folder, account);
        if (ofTheSite(here)) {
            ignored(folder, Cache.FILE, out);
        }
        onThisMachine(here, onThePath, err);
        return Archie.OK;
    }

    /// A section that learns from the site is on, so the cache is written beside `archie.yaml`.
    private static boolean ofTheSite(Settings settings) {
        return settings.on(Confluence.COMMAND) || settings.on(Jira.COMMAND);
    }

    /// Says each section the person turned against `archie.yaml`, and what a section that is on
    /// here still needs.
    private static void onThisMachine(Settings here, Predicate<String> onThePath, PrintStream err) {
        boolean on = false;
        for (Needs needs : SECTIONS) {
            boolean shared = here.inTheRepository(needs.section());
            if (here.on(needs.section()) != shared) {
                err.println(
                        Archie.said(
                                (shared ? OFF_HERE : ON_HERE)
                                        .formatted(needs.section(), here.person(needs.section()))));
            }
            if (!here.on(needs.section())) {
                continue;
            }
            on = true;
            if (needs.program() != null) {
                String program = needs.program().apply(here);
                if (!onThePath.test(program)) {
                    err.println(Archie.said(NOT_FOUND.formatted(needs.section(), program)));
                }
            } else if (here.valueOr(needs.setting(), null) == null) {
                err.println(Archie.said(NO_VALUE.formatted(needs.section(), needs.setting())));
            }
        }
        if (on) {
            err.println(Archie.said(CHECK));
        }
    }

    private static List<String> sections() {
        return SECTIONS.stream().map(Needs::section).toList();
    }

    /// The usage, with the sections a line turns on and off.
    static String usage() {
        return USAGE.formatted(String.join(", ", sections()), Adr.COMMAND);
    }

    private static List<String> switched(Asked asked) {
        List<String> sections = sections();
        boolean records = asked.sections().contains(Adr.COMMAND);
        boolean known =
                asked.sections().stream()
                        .allMatch(named -> sections.contains(named) || named.equals(Adr.COMMAND));
        boolean none = asked.sections().isEmpty();
        if (!known
                || (asked.all() && !none)
                || (asked.off() && !asked.all() && none)
                || (asked.off() && records)
                || (asked.local() && asked.global())
                || (asked.forThePerson() && !asked.all() && none)
                || (asked.forThePerson() && records)) {
            throw Refused.usage(usage());
        }
        return asked.all()
                ? sections
                : asked.sections().stream().filter(sections::contains).toList();
    }

    /// Edits the text and not the YAML, so every other line and every comment stays as it is.
    private static String turned(String yaml, String section, boolean on) {
        List<String> lines = new ArrayList<>(List.of(yaml.split("\n", -1)));
        Pattern named =
                Pattern.compile("^" + OPENS.formatted(Pattern.quote(section)) + "\\s*(#.*)?$");
        int at = 0;
        while (at < lines.size() && !named.matcher(lines.get(at)).find()) {
            at++;
        }
        String line = ENABLED_LINE.formatted(on);
        if (at == lines.size()) {
            String opens = OPENS.formatted(section);
            return yaml + (yaml.endsWith("\n") ? "" : "\n") + "\n" + opens + "\n" + line + "\n";
        }
        for (int i = at + 1; i < lines.size(); i++) {
            Matcher enabled = ENABLED.matcher(lines.get(i));
            if (enabled.find()) {
                lines.set(i, enabled.replaceFirst("$1" + on));
                return String.join("\n", lines);
            }
            if (NEXT_SECTION.matcher(lines.get(i)).find()) {
                break;
            }
        }
        lines.add(at + 1, line);
        return String.join("\n", lines);
    }

    /// A skill the tool brings, by its name, written where the repository has none of that name.
    private static void skill(Path folder, String name, PrintStream out, PrintStream err) {
        Path file = folder.resolve(Brief.skill(name));
        needed(folder, file, Brief.seed(Brief.packed(name)), false, out, err);
    }

    /// A file that is there is said only where it was `asked` for by name.
    private static void needed(
            Path folder, Path file, String text, boolean asked, PrintStream out, PrintStream err) {
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.writeString(file, text, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
            out.println(folder.relativize(file));
        } catch (FileAlreadyExistsException e) {
            if (asked) {
                err.println(Archie.said(Refused.IS_THERE.formatted(folder.relativize(file))));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// The file the line names is git ignored: the line is in `.gitignore` of the folder, once, and
    /// the lines that are there stay.
    private static void ignored(Path folder, String line, PrintStream out) {
        Path file = folder.resolve(IGNORED);
        String there = Files.isRegularFile(file) ? read(file) : "";
        if (there.lines().anyMatch(line::equals)) {
            return;
        }
        write(file, (there.isEmpty() || there.endsWith("\n") ? there : there + "\n") + line + "\n");
        out.println(IGNORED);
    }

    /// A name with a folder in it is looked for as a path, a bare name in the folders of PATH only.
    static boolean onThePath(String program) {
        String path = System.getenv("PATH");
        List<String> folders = new ArrayList<>(List.of(""));
        if (path != null) {
            folders.addAll(List.of(path.split(File.pathSeparator)));
        }
        for (String folder : folders) {
            // on Windows a program is a file with one of these endings
            for (String ending : List.of("", ".exe", ".cmd", ".bat")) {
                try {
                    Path file = Path.of(folder, program + ending);
                    boolean named = folder.isEmpty() && file.getNameCount() == 1;
                    if (!named && Files.isRegularFile(file) && Files.isExecutable(file)) {
                        return true;
                    }
                } catch (InvalidPathException e) {
                    // a folder of the path that is none holds no program
                }
            }
        }
        return false;
    }

    private static String read(Path file) {
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void write(Path file, String text) {
        try {
            Files.writeString(file, text, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// Says whether it wrote the file.
    private static boolean own(Path folder, String line, PrintStream err) {
        Path own = folder.resolve(Account.FILE);
        try {
            Files.writeString(
                    own, line + "\n", StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
            if (Files.getFileAttributeView(own, PosixFileAttributeView.class) != null) {
                Files.setPosixFilePermissions(own, PosixFilePermissions.fromString(Account.OWNERS));
            }
            err.println(Archie.said(WROTE_NAME.formatted(Account.FILE)));
            return true;
        } catch (FileAlreadyExistsException e) {
            err.println(Archie.said(ADD_THE_LINE.formatted(Account.FILE, line)));
            return false;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
