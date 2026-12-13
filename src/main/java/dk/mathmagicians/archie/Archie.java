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
import java.util.List;
import java.util.Properties;

/// The command line `archie`: it reads the command, prints what the command asks for, and ends with
/// [#OK], with [#REFUSED] for a command that does not do what it was asked, or with
/// [#UNKNOWN_COMMAND] for a command it does not know.
public final class Archie {

    static final String NAME = "archie";
    static final int OK = 0;
    static final int REFUSED = 1;
    static final int UNKNOWN_COMMAND = 2;

    /// The flags, as the help of each command names them.
    private static final List<String> HELP = List.of("--help", "-h");

    private static final String VERSION = "--version";
    private static final String APPROVER = "--approver";
    private static final String BASE = "--base";

    /// after it every word is a file
    private static final String FILES_FOLLOW = "--";

    /// between a flag and its value, where they are one word
    private static final String IS = "=";

    private static final String SAID = "%s: %s";
    private static final String VERSIONED = "%s %s";
    private static final String UNKNOWN_FLAG = "unknown flag: %s";
    private static final String NO_COMMAND = "'%s' is no command of %s";
    private static final String EITHER = "%s, or %s";
    private static final String NO_DOCKER =
            "Docker is not on this machine, and archie slidev plays a deck in it:"
                    + " https://docs.docker.com/get-started/get-docker/";
    private static final String NO_EDITOR = "no editor: set EDITOR, or open %s";

    /// What the tool is for, where the help holds no logo to say it.
    private static final String ABOUT =
            """

            Navigate your stakeholders graciously: the developers and their Jira tickets, the
            architecture decision records, that document your wisdom over time, documentation kept
            fresh in Confluence, and slideware for those approval meetings with IT boards, all with
            a unix style command line and a git based flow.
            """;

    private static final String START =
            """

            To start, in the repository that holds your pages:

              archie init     write archie.yaml, the settings of your site
            """;

    private static final String USAGE =
            """

            USAGE
              archie <command> <subcommand> [flags] [--] [<file>...]

            COMMANDS
              init:        Write archie.yaml, the settings of your site, into this folder
              lint:        Lint archie.yaml: a line per finding, and nothing when the settings hold
              wrapper:     Write archiew into this folder: ./archiew runs archie without an install
              ----
              adr:         Keep the architecture decision records: init, list, add, edit, review, decide
              nugget:      Dig a named part out of a file, for a page and a slide to share
              atlassian:   Mirror the pages of Confluence and the issues of Jira
              slidev:      Present, export, and publish a talk written as Markdown: up, check, down, export, build
              diagrams:    Draw the diagrams written as text, PlantUML and Mermaid, as SVG: generate, up, check, down
              ----
              up:          Start what archie runs in Docker: the deck that was changed last, and Kroki
              check:       Say what of it is up
              down:        Stop it
              ----
              help:        Help about a command
              version:     The version of the tool

            FLAGS
              -h, --help      Show help for a command
                  --version   Show the version of the tool

            EXAMPLES
              $ archie init
              $ archie adr add We mirror our pages from Markdown
              $ archie atlassian confluence render -- adr/adr001-we-mirror-our-pages-from-markdown.md
              $ archie atlassian jira render issue.md | less

            LEARN MORE
              Use `archie <command> --help` for more about a command.
              What a command gives goes to standard output, what it has to say to standard error.
              It ends with 0, with 1 when it does not do what it was asked, and with 2 for a
              command or a flag it does not know.
            """;

    private static final String IN_DOCKER =
            """
            What archie runs in Docker: a slideware deck in the browser, and Kroki, which draws the
            diagrams. One deck plays at a time, on the port of the setting slidev.port; archie
            slidev up <deck> plays another in its place.

            USAGE
              archie up | check | down

            COMMANDS
              up:      Present the deck that was changed last, and start Kroki
              check:   The deck that is up, with its address, and whether Kroki answers
              down:    Stop the deck and Kroki

            FLAGS
              -h, --help   Show help for a command

            EXAMPLES
              $ archie up
              $ archie down
            """;

    private static final String ATLASSIAN =
            """
            Mirror the pages of Confluence and the issues of Jira.

            USAGE
              archie atlassian <subcommand> [flags] [--] <file>...

            SUBCOMMANDS
              confluence render:   A page as Confluence gets it, nothing sent
              confluence status:   What a push changes, a line per page, nothing written
              confluence diff:     What a push changes in a page, as git shows a difference
              confluence pull:     Each page edited in Confluence, into its file
              confluence push:     The pages as the files; --force writes over an edit in Confluence
              jira render:         The description of an issue as Jira gets it, nothing sent
              jira status:         What a push changes, a line per issue, nothing written
              jira push:           The issues as the files
              jira diff, pull:     An issue edited in Jira, compared and into its file (not yet)
              jira show:           An issue of Jira: type, status, parent, summary, description
              jira list:           The issues of the project, or of a JQL, a line per issue
              jira types:          The issue types of the project
              jira move:           An issue of Jira to another status
              jira retype:         An issue of Jira to another issue type, and parent
              jira append:         A paragraph at the end of the description of an issue of Jira
              jira replace:        A text of the description of an issue of Jira, replaced

            FLAGS
              -h, --help   Show help for a command

            EXAMPLES
              $ archie atlassian confluence render -- adr/0001-we-mirror.md
              $ archie atlassian jira render issue.md | less
            """;

    private final PrintStream out;
    private final PrintStream err;
    private final boolean onATerminal;
    private final Path folder;
    private final Slidev.Docker docker;

    /// `onATerminal` says a person reads the output: the help opens with the logo. Piped, it holds
    /// text only. `folder` is where the tool is run, the folder of a repository.
    Archie(PrintStream out, PrintStream err, boolean onATerminal, Path folder) {
        this(out, err, onATerminal, folder, Archie::docker);
    }

    /// As above, with the Docker the commands of `slidev` call.
    Archie(
            PrintStream out,
            PrintStream err,
            boolean onATerminal,
            Path folder,
            Slidev.Docker docker) {
        this.out = out;
        this.err = err;
        this.onATerminal = onATerminal;
        this.folder = folder;
        this.docker = docker;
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
            throw new Refused(NO_DOCKER);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new Refused("interrupted");
        }
    }

    public static void main(String[] args) {
        boolean onATerminal = System.console() != null && System.console().isTerminal();
        System.exit(new Archie(System.out, System.err, onATerminal, Path.of("")).run(args));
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
        List<String> bases = new ArrayList<>();
        // the flag whose value the next word is
        List<String> valued = null;
        for (String arg : args) {
            if (valued != null) {
                valued.add(arg);
                valued = null;
            } else if (!flags || !arg.startsWith("-")) {
                words.add(arg);
            } else if (arg.equals(FILES_FOLLOW)) {
                flags = false;
            } else if (arg.equals(APPROVER)) {
                valued = approvers;
            } else if (arg.startsWith(APPROVER + IS)) {
                approvers.add(arg.substring((APPROVER + IS).length()));
            } else if (arg.equals(BASE)) {
                valued = bases;
            } else if (arg.startsWith(BASE + IS)) {
                bases.add(arg.substring((BASE + IS).length()));
            } else if (HELP.contains(arg)) {
                help = true;
            } else if (arg.equals(VERSION)) {
                version = true;
            } else {
                err.println(said(UNKNOWN_FLAG.formatted(arg)));
                err.print(USAGE);
                return UNKNOWN_COMMAND;
            }
        }
        if (!words.isEmpty() && words.get(0).equals("help")) {
            help = true;
            words.remove(0);
        }
        String command = words.isEmpty() ? "" : words.get(0);
        List<String> rest = words.subList(Math.min(1, words.size()), words.size());
        String base = bases.isEmpty() ? null : bases.get(bases.size() - 1);
        try {
            return run(command, rest, help, version, approvers, base);
        } catch (Refused refused) {
            err.println(said(refused.getMessage()));
            return REFUSED;
        }
    }

    /// What the tool has to say, under its name.
    static String said(String message) {
        return SAID.formatted(NAME, message);
    }

    private int run(
            String command,
            List<String> rest,
            boolean help,
            boolean version,
            List<String> approvers,
            String base) {
        if (version || command.equals("version")) {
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
            case "init" -> {
                if (help) {
                    out.print(Init.HELP);
                    return OK;
                }
                Console console = System.console();
                String named =
                        onATerminal && console != null ? console.readLine("%s", Init.ASK) : null;
                return Init.run(folder, out, err, named);
            }
            case "lint" -> {
                if (help) {
                    out.print(Lint.HELP);
                    return OK;
                }
                return Lint.run(folder, err);
            }
            case "wrapper" -> {
                if (help) {
                    out.print(Wrapper.HELP);
                } else {
                    Wrapper.run(folder, out);
                }
            }
            case "slidev" -> {
                if (help || rest.isEmpty()) {
                    out.print(Slidev.HELP);
                } else {
                    Slidev.run(folder, out, docker, base, rest);
                }
            }
            case "up", "check", "down" -> {
                if (help) {
                    out.print(IN_DOCKER);
                } else {
                    Slidev.run(folder, out, docker, base, List.of(command));
                    Diagrams.run(folder, out, docker, List.of(command));
                }
            }
            case "diagrams" -> {
                if (help || rest.isEmpty()) {
                    out.print(Diagrams.HELP);
                } else {
                    Diagrams.run(folder, out, docker, rest);
                }
            }
            case "adr" -> {
                if (help) {
                    out.print(Adr.HELP);
                } else {
                    Adr.run(
                            folder,
                            out,
                            LocalDate.now(),
                            Archie::edit,
                            Account.of(folder),
                            Archie::githubUser,
                            approvers,
                            rest);
                }
            }
            case "nugget" -> {
                if (help) {
                    out.print(Nugget.HELP);
                } else {
                    Nugget.run(folder, out, rest);
                }
            }
            case "atlassian" -> {
                if (help) {
                    out.print(ATLASSIAN);
                    return OK;
                }
                String[] files =
                        rest.subList(Math.min(1, rest.size()), rest.size()).toArray(String[]::new);
                switch (rest.isEmpty() ? "" : rest.get(0)) {
                    case Confluence.COMMAND -> Confluence.run(folder, out, files);
                    case Jira.COMMAND -> Jira.run(folder, out, files);
                    default -> throw Refused.usage(EITHER.formatted(Confluence.USAGE, Jira.USAGE));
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

    /// The user of GitHub: `GITHUB_ACTOR` in a pipeline, else the login `gh` is signed in with, or
    /// nothing where neither answers.
    private static String githubUser() {
        String actor = System.getenv("GITHUB_ACTOR");
        if (actor != null && !actor.isBlank()) {
            return actor.strip();
        }
        try {
            Process gh =
                    new ProcessBuilder("gh", "api", "user", "--jq", ".login")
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

    /// Opens the file in the editor of the person at the terminal, `VISUAL` or else `EDITOR`, and
    /// waits until it is closed.
    private static void edit(Path file) {
        String editor = System.getenv("VISUAL");
        if (editor == null || editor.isBlank()) {
            editor = System.getenv("EDITOR");
        }
        if (editor == null || editor.isBlank()) {
            throw new Refused(NO_EDITOR, file);
        }
        List<String> command = new ArrayList<>(List.of(editor.trim().split("\\s+")));
        command.add(file.toString());
        try {
            int code = new ProcessBuilder(command).inheritIO().start().waitFor();
            if (code != 0) {
                throw Refused.endedWith(editor, code);
            }
        } catch (IOException e) {
            throw new Refused(editor + " does not start: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new Refused(editor + " was interrupted");
        }
    }

    /// The logo, the one `make help` prints.
    static String logo() {
        try (InputStream logo = resource("logo.txt")) {
            return new String(logo.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// The version of the build, which Gradle writes into `build.properties`.
    static String version() {
        Properties build = new Properties();
        try (InputStream properties = resource("build.properties")) {
            build.load(properties);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return build.getProperty("version");
    }

    /// A file the tool brings, beside its classes.
    static InputStream resource(String name) {
        InputStream resource = Archie.class.getResourceAsStream(name);
        if (resource == null) {
            throw new IllegalStateException(name + " is not in the tool");
        }
        return resource;
    }
}
