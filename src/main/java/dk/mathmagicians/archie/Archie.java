package dk.mathmagicians.archie;

import dk.mathmagicians.archie.atlassian.Confluence;
import dk.mathmagicians.archie.atlassian.Jira;
import java.io.Console;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/// The command line `archie`: it reads the command, prints what the command asks for, and ends with
/// [#OK], with [#REFUSED] for a command that does not do what it was asked, or with
/// [#UNKNOWN_COMMAND] for a command it does not know.
public final class Archie {

    public static final String NAME = "archie";
    static final int OK = 0;
    static final int REFUSED = 1;
    static final int UNKNOWN_COMMAND = 2;

    /// The commands the tool runs itself, as they are typed. A command with a class of its own is
    /// named there.
    static final String HELP_COMMAND = "help";

    static final String VERSION_COMMAND = "version";
    static final String MAN_COMMAND = "man";
    static final String LINT = "lint";
    static final String WRAPPER = "wrapper";
    static final String NUGGET = "nugget";
    static final String UP = "up";
    static final String CHECK = "check";
    static final String DOWN = "down";

    /// The subcommands more than one command takes, as they are typed.
    public static final String LIST = "list";

    public static final String STATUS = "status";
    public static final String DIFF = "diff";

    /// The flags, as the help of each command names them.
    static final String HELP_FLAG = "--help";

    static final String HELP_SHORT = "-h";
    private static final List<String> HELP = List.of(HELP_FLAG, HELP_SHORT);
    static final String VERSION = "--version";
    private static final String APPROVER = "--approver";
    static final String FIX_APPROVER = "--fix-approver";
    static final String RECORDS = "--records";
    private static final String BASE = "--base";
    private static final String SIZE_FLAG = "--size";
    static final String SIZE_SHORT = "-s";
    private static final List<String> SIZE = List.of(SIZE_FLAG, SIZE_SHORT);
    private static final String DETAIL_FLAG = "--detail";
    private static final String DETAIL_SHORT = "-d";
    private static final List<String> DETAIL = List.of(DETAIL_FLAG, DETAIL_SHORT);
    static final String ALL = "--all";
    static final String OFF = "--off";
    static final String RESET = "--reset";
    static final String LOCAL = "--local";
    static final String GLOBAL = "--global";
    static final String AI_SUMMARY = "--ai-summary";
    static final String FORCE = "--force";

    /// The flags a command takes, beside the help and the version, which every command takes. A
    /// flag of another command is one this command does not know.
    private static final Map<String, List<String>> TAKES =
            Map.of(
                    Init.COMMAND,
                    List.of(ALL, OFF, RESET, LOCAL, GLOBAL),
                    Brief.SECTION,
                    List.of(SIZE_FLAG, SIZE_SHORT, DETAIL_FLAG, DETAIL_SHORT),
                    Slidev.SECTION,
                    List.of(BASE),
                    UP,
                    List.of(BASE),
                    CHECK,
                    List.of(BASE),
                    DOWN,
                    List.of(BASE),
                    Adr.COMMAND,
                    List.of(APPROVER, FIX_APPROVER, RECORDS, AI_SUMMARY),
                    Confluence.COMMAND,
                    List.of(FORCE, Confluence.PAGES_FLAG));

    /// a word that starts with it is a flag
    private static final String FLAG = "-";

    /// after it every word is a file
    static final String FILES_FOLLOW = "--";

    /// where the files of a line start that has no `--`
    public static final int NO_DASHES = -1;

    /// between a flag and its value, where they are one word
    static final String IS = "=";

    /// between the names a sentence lists, and before the last of them
    static final String BETWEEN = ", ";

    static final String BEFORE_THE_LAST = " and ";

    /// between the names a list holds a line each, under the sentence that opens it
    public static final String A_LINE_EACH = "\n  ";

    /// the header of HTTP that says what a body is
    public static final String CONTENT_TYPE = "Content-Type";

    private static final String SAID = "%s: %s";
    static final String VERSIONED = "%s %s";
    static final String UNKNOWN_FLAG = "unknown flag: %s";
    static final String NO_COMMAND = "'%s' is no command of %s";
    static final String DOCKER = "docker";
    public static final String GIT = "git";
    private static final String NO_DOCKER =
            "Docker is not on this machine, and archie slidev plays a deck in it:"
                    + " https://docs.docker.com/get-started/get-docker/";
    private static final String NO_GIT =
            "git is not on this machine, and archie adr reads the history of a record from it:"
                    + " https://git-scm.com/downloads";
    private static final String INTERRUPTED = Refused.INTERRUPTED;
    static final String ARE_OFF =
            "%s are off, each needs something outside the tool: "
                    + NAME
                    + " init <section> turns one on";
    static final String ARE_OFF_IN_DOCKER = "%s are off: " + NAME + " init %s turns them on";

    /// the variable a pipeline names the user of GitHub in, and what `gh` is asked for the login
    private static final String GITHUB_ACTOR = "GITHUB_ACTOR";

    private static final List<String> GH_LOGIN = List.of("gh", "api", "user", "--jq", ".login");

    /// What the tool is for, where the help holds no logo to say it.
    static final String ABOUT =
            """

            Navigate your stakeholders graciously: the developers and their Jira tickets, the
            architecture decision records, that document your wisdom over time, documentation kept
            fresh in Confluence, and slideware for those approval meetings with IT boards, all with
            a unix style command line and a git based flow.
            """;

    static final String START =
            """

            To start, in the repository that holds your pages:

              archie init             write archie.yaml, the settings of your site
              archie init <section>   turn on what you use: confluence, jira, slidev, diagrams, brief
            """;

    static final String USAGE =
            """

            USAGE
              archie <command> <subcommand> [flags] [--] [<file>...]

            COMMANDS
              init:        Set this folder up: write archie.yaml, and turn a section on or off
              lint:        Lint archie.yaml, its pages, its sources: a line per finding, or nothing
              wrapper:     Write archiew into this folder: ./archiew runs archie without an install
              ----
              adr:         Keep the architecture decision records: list, add, review, decide, update, diff
              nugget:      Dig a named part out of a file, for a page and a slide to share
              confluence:  Mirror the pages of Confluence: render, status, list, log, diff, pull, push
              jira:        Mirror the issues of Jira: render, status, push, and an issue by its key
              slidev:      Present, export, and publish a talk written as Markdown: list, up, check, down, export, build
              diagrams:    Draw the diagrams written as text, PlantUML and Mermaid, as SVG: generate, status, up, check, down
              brief:       Ask for an architecture brief of what you name
              ----
              up:          Start what archie runs in Docker: the deck that was changed last, and Kroki
              check:       Test that external tools you have enabled work on this machine
              down:        Stop what archie runs in Docker
              ----
              help:        Help about a command
              man:         The manual: how to get archie, set it up, and use it, as Markdown
              version:     The version of the tool

            FLAGS
              -h, --help      Show help for a command
                  --version   Show the version of the tool

            EXAMPLES
              $ %s
              $ %s
              $ %s
              $ %s

            LEARN MORE
              Use `archie <command> --help` for more about a command.
              What a command gives goes to standard output, what it has to say to standard error.
              It ends with 0, with 1 when it does not do what it was asked, and with 2 for a
              command or a flag it does not know.
            """
                    .formatted(Init.EXAMPLE, Adr.EXAMPLE, Confluence.EXAMPLE, Jira.EXAMPLE);

    /// The files the tool brings, beside its classes: the manual, the logo, and what the build says
    /// of itself, the version under its key.
    static final String MANUAL = "README.md";

    private static final String LOGO = "logo.txt";
    private static final String BUILD = "build.properties";
    private static final String VERSION_OF_THE_BUILD = "version";
    private static final String NOT_IN_THE_TOOL = "%s is not in the tool";

    private static final String MAN =
            """
            The manual of archie, as Markdown: how to get it, how to set it up, and a workflow per
            stakeholder with its commands. It is the README of the version that runs, so it reads
            the same without a network.

            USAGE
              archie man

            FLAGS
              -h, --help   Show help for a command

            EXAMPLES
              $ archie man | less
            """;

    private static final String IN_DOCKER =
            """
            What archie runs in Docker: a slideware deck in the browser, and Kroki, which draws the
            diagrams. One deck plays at a time, on the port of the setting slidev.port; archie
            slidev up <deck> plays another in its place. Each takes the sections that are on, as
            archie init <section> turns them on.

            USAGE
              archie up | check | down

            COMMANDS
              up:      Present the deck that was changed last, and start Kroki
              check:   The line of adr, which is always on, with the version git says. Then a line
                       per section that is on: whether the site of Confluence and of Jira answers
                       your account, the deck that is up, with its address, whether Kroki answers,
                       and the version claude says
              down:    Stop the deck and Kroki

            FLAGS
              -h, --help   Show help for a command

            EXAMPLES
              $ archie up
              $ archie down
            """;

    private final PrintStream out;
    private final PrintStream err;
    private final boolean onATerminal;
    private final Path folder;
    private final Slidev.Docker docker;
    private final Account account;

    /// `onATerminal` says a person reads the output: the help opens with the logo. Piped, it holds
    /// text only. `folder` is where the tool is run, the folder of a repository.
    Archie(PrintStream out, PrintStream err, boolean onATerminal, Path folder, Account account) {
        this(out, err, onATerminal, folder, Archie::docker, account);
    }

    /// As above, with the Docker the commands of `slidev` call.
    Archie(
            PrintStream out,
            PrintStream err,
            boolean onATerminal,
            Path folder,
            Slidev.Docker docker,
            Account account) {
        this.out = out;
        this.err = err;
        this.onATerminal = onATerminal;
        this.folder = folder;
        this.docker = docker;
        this.account = account;
    }

    /// Docker of the machine: what a command prints is kept, what it has to say goes to the
    /// terminal. Without Docker the refusal says where it comes from.
    private static Slidev.Docker.Answer docker(List<String> command) {
        try {
            Process process =
                    new ProcessBuilder(command)
                            .redirectError(ProcessBuilder.Redirect.INHERIT)
                            .start();
            String printed =
                    new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            return new Slidev.Docker.Answer(process.waitFor(), printed);
        } catch (IOException e) {
            throw switch (command.get(0)) {
                case DOCKER -> new Refused(NO_DOCKER);
                case Adr.GIT -> new Refused(NO_GIT);
                default -> Brief.notThere(command.get(0));
            };
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new Refused(INTERRUPTED);
        }
    }

    /// The program gets the terminal of the person: it reads what is typed, and prints itself.
    static int atTheTerminal(List<String> command) {
        try {
            return new ProcessBuilder(command).inheritIO().start().waitFor();
        } catch (IOException e) {
            throw Brief.notThere(command.get(0));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new Refused(INTERRUPTED);
        }
    }

    public static void main(String[] args) {
        boolean onATerminal = System.console() != null && System.console().isTerminal();
        Path folder = Path.of("");
        Archie tool = new Archie(System.out, System.err, onATerminal, folder, Account.of(folder));
        System.exit(tool.run(args));
    }

    /// Runs one command, the help when none is named, and gives the code the process ends with.
    int run(String... args) {
        // the words of the command and its files, without the flags: after `--` every word is a
        // file
        List<String> words = new ArrayList<>();
        boolean help = false;
        boolean version = false;
        boolean flags = true;
        List<String> approvers = new ArrayList<>();
        List<String> fixed = new ArrayList<>();
        List<String> records = new ArrayList<>();
        List<String> pages = new ArrayList<>();
        List<String> bases = new ArrayList<>();
        List<String> sizes = new ArrayList<>();
        List<String> details = new ArrayList<>();
        boolean reset = false;
        boolean all = false;
        boolean off = false;
        boolean local = false;
        boolean global = false;
        boolean aiSummary = false;
        boolean force = false;
        int filesFrom = NO_DASHES;
        // the flag whose value the next word is
        List<String> valued = null;
        // the flags as they were typed, each without its value
        List<String> typed = new ArrayList<>();
        for (String arg : args) {
            if (valued == null && flags && arg.startsWith(FLAG) && !arg.equals(FILES_FOLLOW)) {
                typed.add(arg.contains(IS) ? arg.substring(0, arg.indexOf(IS)) : arg);
            }
            if (valued != null) {
                valued.add(arg);
                valued = null;
            } else if (!flags || !arg.startsWith(FLAG)) {
                words.add(arg);
            } else if (arg.equals(FILES_FOLLOW)) {
                flags = false;
                // counted from the word after the command
                filesFrom = Math.max(0, words.size() - 1);
            } else if (arg.equals(AI_SUMMARY)) {
                aiSummary = true;
            } else if (arg.equals(FORCE)) {
                force = true;
            } else if (arg.equals(APPROVER)) {
                valued = approvers;
            } else if (arg.startsWith(APPROVER + IS)) {
                approvers.add(arg.substring((APPROVER + IS).length()));
            } else if (arg.equals(FIX_APPROVER)) {
                valued = fixed;
            } else if (arg.startsWith(FIX_APPROVER + IS)) {
                fixed.add(arg.substring((FIX_APPROVER + IS).length()));
            } else if (arg.equals(RECORDS)) {
                valued = records;
            } else if (arg.startsWith(RECORDS + IS)) {
                records.add(arg.substring((RECORDS + IS).length()));
            } else if (arg.equals(Confluence.PAGES_FLAG)) {
                valued = pages;
            } else if (arg.startsWith(Confluence.PAGES_FLAG + IS)) {
                pages.add(arg.substring((Confluence.PAGES_FLAG + IS).length()));
            } else if (arg.equals(BASE)) {
                valued = bases;
            } else if (arg.startsWith(BASE + IS)) {
                bases.add(arg.substring((BASE + IS).length()));
            } else if (SIZE.contains(arg)) {
                valued = sizes;
            } else if (arg.startsWith(SIZE_FLAG + IS)) {
                sizes.add(arg.substring((SIZE_FLAG + IS).length()));
            } else if (DETAIL.contains(arg)) {
                valued = details;
            } else if (arg.startsWith(DETAIL_FLAG + IS)) {
                details.add(arg.substring((DETAIL_FLAG + IS).length()));
            } else if (arg.equals(ALL)) {
                all = true;
            } else if (arg.equals(OFF)) {
                off = true;
            } else if (arg.equals(RESET)) {
                all = true;
                off = true;
                reset = true;
            } else if (arg.equals(LOCAL)) {
                local = true;
            } else if (arg.equals(GLOBAL)) {
                global = true;
            } else if (HELP.contains(arg)) {
                help = true;
            } else if (arg.equals(VERSION)) {
                version = true;
            } else {
                return unknown(arg);
            }
        }
        if (!words.isEmpty() && words.get(0).equals(HELP_COMMAND)) {
            help = true;
            words.remove(0);
        }
        String command = words.isEmpty() ? "" : words.get(0);
        List<String> taken = TAKES.getOrDefault(command, List.of());
        for (String flag : typed) {
            if (!taken.contains(flag) && !HELP.contains(flag) && !flag.equals(VERSION)) {
                return unknown(flag);
            }
        }
        List<String> rest = words.subList(Math.min(1, words.size()), words.size());
        Flags given =
                new Flags(
                        help,
                        version,
                        approvers,
                        fixed,
                        last(records),
                        last(bases),
                        last(sizes),
                        last(details),
                        all,
                        off,
                        reset,
                        local,
                        global,
                        aiSummary,
                        force,
                        last(pages),
                        filesFrom);
        try {
            return run(command, rest, given);
        } catch (Refused refused) {
            err.println(said(refused.getMessage()));
            return REFUSED;
        }
    }

    /// A flag the tool, or the command of the line, does not know: the usage, as an error.
    private int unknown(String flag) {
        err.println(said(UNKNOWN_FLAG.formatted(flag)));
        err.print(USAGE);
        return UNKNOWN_COMMAND;
    }

    /// What the tool has to say, under its name.
    static String said(String message) {
        return SAID.formatted(NAME, message);
    }

    /// A flag given twice keeps its last value; the approvers are all kept.
    private record Flags(
            boolean help,
            boolean version,
            List<String> approvers,
            List<String> fixed,
            String records,
            String base,
            String size,
            String detail,
            boolean all,
            boolean off,
            boolean reset,
            boolean local,
            boolean global,
            boolean aiSummary,
            boolean force,
            String pages,
            int filesFrom) {}

    private static String last(List<String> values) {
        return values.isEmpty() ? null : values.get(values.size() - 1);
    }

    private int run(String command, List<String> rest, Flags given) {
        boolean help = given.help();
        boolean version = given.version();
        List<String> approvers = given.approvers();
        String base = given.base();
        if (version || command.equals(VERSION_COMMAND)) {
            out.println(VERSIONED.formatted(NAME, version()));
            return OK;
        }
        switch (command) {
            case "" -> {
                if (onATerminal) {
                    out.print(logo());
                }
                out.println(VERSIONED.formatted(NAME, version()));
                if (!onATerminal) {
                    out.print(ABOUT);
                }
                out.print(START);
                out.print(USAGE);
            }
            case Init.COMMAND -> {
                if (help) {
                    out.print(Init.HELP);
                    return OK;
                }
                Init.Asked asked =
                        new Init.Asked(
                                List.copyOf(rest),
                                given.all(),
                                given.off(),
                                given.reset(),
                                given.local(),
                                given.global());
                Console console = System.console();
                boolean asks = onATerminal && console != null && Init.asks(asked, account);
                String named = asks ? console.readLine("%s", Init.ASK) : null;
                return Init.run(folder, out, err, named, asked, Init::onThePath, account);
            }
            case Brief.SECTION -> {
                if (help) {
                    out.print(Brief.HELP);
                } else {
                    Brief.run(
                            folder,
                            account,
                            Archie::atTheTerminal,
                            given.size(),
                            given.detail(),
                            rest);
                }
            }
            case MAN_COMMAND -> {
                if (help) {
                    out.print(MAN);
                    return OK;
                }
                try (InputStream manual = resource(MANUAL)) {
                    String readme = new String(manual.readAllBytes(), StandardCharsets.UTF_8);
                    out.print(String.join("\n", Nugget.asRead(readme.lines().toList())) + "\n");
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }
            case LINT -> {
                if (help) {
                    out.print(Lint.HELP);
                    return OK;
                }
                return Lint.run(folder, err);
            }
            case WRAPPER -> {
                if (help) {
                    out.print(Wrapper.HELP);
                } else {
                    Wrapper.run(folder, out);
                }
            }
            case Slidev.SECTION -> {
                if (help || rest.isEmpty()) {
                    out.print(Slidev.HELP);
                } else {
                    Settings.ofOrDefaults(folder, account).needs(Slidev.SECTION);
                    Slidev.run(folder, account, out, docker, base, rest);
                }
            }
            case UP, CHECK, DOWN -> {
                if (help) {
                    out.print(IN_DOCKER);
                    return OK;
                }
                return inDocker(command, base);
            }
            case Diagrams.SECTION -> {
                if (help || rest.isEmpty()) {
                    out.print(Diagrams.HELP);
                } else {
                    Settings.ofOrDefaults(folder, account).needs(Diagrams.SECTION);
                    Diagrams.run(folder, out, err, docker, Diagrams::overHttp, rest);
                }
            }
            case Adr.COMMAND -> {
                if (help) {
                    out.print(Adr.HELP);
                } else {
                    Adr.run(
                            folder,
                            out,
                            err,
                            LocalDate.now(),
                            account,
                            Archie::githubUser,
                            docker,
                            new Adr.Asked(
                                    rest,
                                    given.filesFrom(),
                                    approvers,
                                    given.aiSummary(),
                                    given.records(),
                                    given.fixed()));
                }
            }
            case NUGGET -> {
                if (help) {
                    out.print(Nugget.HELP);
                } else {
                    Nugget.run(folder, out, rest);
                }
            }
            case Confluence.COMMAND -> {
                if (help) {
                    out.print(Confluence.HELP);
                } else {
                    Confluence.run(
                            folder,
                            account,
                            out,
                            given.force(),
                            given.pages(),
                            given.filesFrom(),
                            rest.toArray(String[]::new));
                }
            }
            case Jira.COMMAND -> {
                if (help) {
                    out.print(Jira.HELP);
                } else {
                    Jira.run(folder, account, out, given.filesFrom(), rest.toArray(String[]::new));
                }
            }
            default -> {
                err.println(said(NO_COMMAND.formatted(command, NAME)));
                err.print(USAGE);
                return UNKNOWN_COMMAND;
            }
        }
        return OK;
    }

    /// `check` opens with the records, which are always on. Where none of the sections is on, the
    /// ones the repository has off are named, with the command that turns one on.
    private int inDocker(String command, String base) {
        Settings settings = Settings.ofOrDefaults(folder, account);
        List<String> word = List.of(command);
        boolean check = command.equals(CHECK);
        Map<String, Runnable> sections = new LinkedHashMap<>();
        if (check) {
            sections.put(Confluence.COMMAND, () -> Confluence.check(folder, account, out));
            sections.put(Jira.COMMAND, () -> Jira.check(folder, account, out));
        }
        sections.put(Slidev.SECTION, () -> Slidev.run(folder, account, out, docker, base, word));
        sections.put(
                Diagrams.SECTION,
                () -> Diagrams.run(folder, out, err, docker, Diagrams::overHttp, word));
        if (check) {
            sections.put(Brief.SECTION, () -> Brief.check(folder, docker, out));
        }
        int code = check ? answered(() -> Adr.check(docker, out)) : OK;
        List<String> off = new ArrayList<>();
        boolean none = true;
        for (Map.Entry<String, Runnable> section : sections.entrySet()) {
            String name = section.getKey();
            if (settings.on(name)) {
                none = false;
                code = Math.max(code, answered(section.getValue()));
            } else if (settings.inTheRepository(name)) {
                // off for the person only: said by its own line, with its place
                err.println(said(settings.off(name).getMessage()));
            } else {
                off.add(name);
            }
        }
        if (none && off.size() == 1) {
            err.println(said(settings.off(off.getFirst()).getMessage()));
        } else if (none && !off.isEmpty()) {
            String named =
                    String.join(BETWEEN, off.subList(0, off.size() - 1))
                            + BEFORE_THE_LAST
                            + off.getLast();
            err.println(
                    said(
                            check
                                    ? ARE_OFF.formatted(named)
                                    : ARE_OFF_IN_DOCKER.formatted(named, String.join(" ", off))));
        }
        return code;
    }

    /// A refusal is a line, and what comes after it still runs.
    private int answered(Runnable asked) {
        try {
            asked.run();
            return OK;
        } catch (Refused refused) {
            err.println(said(refused.getMessage()));
            return REFUSED;
        }
    }

    /// The user of GitHub: `GITHUB_ACTOR` in a pipeline, else the login `gh` is signed in with, or
    /// nothing where neither answers.
    private static String githubUser() {
        String actor = System.getenv(GITHUB_ACTOR);
        if (actor != null && !actor.isBlank()) {
            return actor.strip();
        }
        try {
            Process gh =
                    new ProcessBuilder(GH_LOGIN)
                            .redirectError(ProcessBuilder.Redirect.DISCARD)
                            .start();
            String login =
                    new String(gh.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
            return gh.waitFor() == 0 ? login : null;
        } catch (IOException e) {
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    /// The logo, the one `make help` prints.
    static String logo() {
        try (InputStream logo = resource(LOGO)) {
            return new String(logo.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// The version of the build, which Gradle writes into `build.properties`.
    static String version() {
        Properties build = new Properties();
        try (InputStream properties = resource(BUILD)) {
            build.load(properties);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return build.getProperty(VERSION_OF_THE_BUILD);
    }

    /// A file as git names it, and as a link of a file does: from the folder, with slashes.
    public static String path(Path folder, Path file) {
        return folder.relativize(file).toString().replace('\\', '/');
    }

    /// A file the tool brings, beside its classes.
    static InputStream resource(String name) {
        InputStream resource = Archie.class.getResourceAsStream(name);
        if (resource == null) {
            throw new IllegalStateException(NOT_IN_THE_TOOL.formatted(name));
        }
        return resource;
    }
}
