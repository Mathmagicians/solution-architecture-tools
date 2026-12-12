package dk.mathmagicians.archtool;

import dk.mathmagicians.archtool.atlassian.Confluence;
import dk.mathmagicians.archtool.atlassian.Jira;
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

/// The command line `arch-tool`: it reads the command, prints what the command asks for, and ends
/// with [#OK], with [#REFUSED] for a command that does not do what it was asked, or with
/// [#UNKNOWN_COMMAND] for a command it does not know.
public final class ArchTool {

    static final String NAME = "arch-tool";
    static final int OK = 0;
    static final int REFUSED = 1;
    static final int UNKNOWN_COMMAND = 2;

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

              arch-tool init     write arch-tool.yaml, the settings of your site
            """;

    private static final String USAGE =
            """

            USAGE
              arch-tool <command> <subcommand> [flags] [--] [<file>...]

            COMMANDS
              init:        Write arch-tool.yaml, the settings of your site, into this folder
              adr:         Keep the architecture decision records: init, list, add, edit, review, decide
              nugget:      Dig a named part out of a file, for a page and a slide to share
              atlassian:   Mirror the pages of Confluence and the issues of Jira
              slidev:      Present, export, and publish a talk written as Markdown: up, check, down, export, build
              help:        Help about a command
              version:     The version of the tool

            FLAGS
              -h, --help      Show help for a command
                  --version   Show the version of the tool

            EXAMPLES
              $ arch-tool init
              $ arch-tool adr add We mirror our pages from Markdown
              $ arch-tool atlassian confluence render -- adr/adr001-we-mirror-our-pages-from-markdown.md
              $ arch-tool atlassian jira render issue.md | less

            LEARN MORE
              Use `arch-tool <command> --help` for more about a command.
              What a command gives goes to standard output, what it has to say to standard error.
              It ends with 0, with 1 when it does not do what it was asked, and with 2 for a
              command or a flag it does not know.
            """;

    private static final String ATLASSIAN =
            """
            Mirror the pages of Confluence and the issues of Jira.

            USAGE
              arch-tool atlassian <subcommand> [flags] [--] <file>...

            SUBCOMMANDS
              confluence render:   A page as Confluence gets it, nothing sent
              confluence status:   The plan, a line per page, nothing written (not yet)
              confluence pull:     Each page edited in Confluence, into its file (not yet)
              confluence push:     The plan carried out (not yet)
              jira render:         The description of an issue as Jira gets it, nothing sent
              jira status:         The plan, a line per issue, nothing written (not yet)
              jira push:           The plan carried out (not yet)

            FLAGS
              -h, --help   Show help for a command

            EXAMPLES
              $ arch-tool atlassian confluence render -- adr/0001-we-mirror.md
              $ arch-tool atlassian jira render issue.md | less
            """;

    private final PrintStream out;
    private final PrintStream err;
    private final boolean onATerminal;
    private final Path folder;
    private final Slidev.Docker docker;

    /// `onATerminal` says a person reads the output: the help opens with the logo. Piped, it holds
    /// text only. `folder` is where the tool is run, the folder of a repository.
    ArchTool(PrintStream out, PrintStream err, boolean onATerminal, Path folder) {
        this(out, err, onATerminal, folder, ArchTool::docker);
    }

    /// As above, with the Docker the commands of `slidev` call.
    ArchTool(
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
            throw new Refused(
                    "Docker is not on this machine, and arch-tool slidev plays a deck in it:"
                            + " https://docs.docker.com/get-started/get-docker/");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new Refused("interrupted");
        }
    }

    public static void main(String[] args) {
        boolean onATerminal = System.console() != null && System.console().isTerminal();
        System.exit(new ArchTool(System.out, System.err, onATerminal, Path.of("")).run(args));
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
        boolean approver = false;
        String base = null;
        boolean basePath = false;
        for (String arg : args) {
            if (approver) {
                approvers.add(arg);
                approver = false;
            } else if (basePath) {
                base = arg;
                basePath = false;
            } else if (flags && arg.equals("--base")) {
                basePath = true;
            } else if (flags && arg.startsWith("--base=")) {
                base = arg.substring("--base=".length());
            } else if (flags && arg.equals("--approver")) {
                approver = true;
            } else if (flags && arg.startsWith("--approver=")) {
                approvers.add(arg.substring("--approver=".length()));
            } else if (flags && arg.equals("--")) {
                flags = false;
            } else if (flags && (arg.equals("--help") || arg.equals("-h"))) {
                help = true;
            } else if (flags && arg.equals("--version")) {
                version = true;
            } else if (flags && arg.startsWith("-")) {
                err.println(NAME + ": unknown flag: " + arg);
                err.print(USAGE);
                return UNKNOWN_COMMAND;
            } else {
                words.add(arg);
            }
        }
        if (!words.isEmpty() && words.get(0).equals("help")) {
            help = true;
            words.remove(0);
        }
        String command = words.isEmpty() ? "" : words.get(0);
        if (version || command.equals("version")) {
            out.println(NAME + " " + version());
            return OK;
        }
        switch (command) {
            case "" -> {
                if (onATerminal) {
                    out.print(logo());
                }
                out.println(NAME + " " + version());
                if (!onATerminal) {
                    out.print(ABOUT);
                }
                out.print(START);
                out.print(USAGE);
                return OK;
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
            case "slidev" -> {
                if (help || words.size() < 2) {
                    out.print(Slidev.HELP);
                    return OK;
                }
                try {
                    Slidev.run(folder, out, docker, base, words.subList(1, words.size()));
                    return OK;
                } catch (Refused refused) {
                    err.println(NAME + ": " + refused.getMessage());
                    return REFUSED;
                }
            }
            case "adr" -> {
                if (help) {
                    out.print(Adr.HELP);
                    return OK;
                }
                try {
                    Adr.run(
                            folder,
                            out,
                            LocalDate.now(),
                            ArchTool::edit,
                            Account.of(folder),
                            ArchTool::githubUser,
                            approvers,
                            words.subList(1, words.size()));
                    return OK;
                } catch (Refused refused) {
                    err.println(NAME + ": " + refused.getMessage());
                    return REFUSED;
                }
            }
            case "nugget" -> {
                if (help) {
                    out.print(Nugget.HELP);
                    return OK;
                }
                try {
                    Nugget.run(folder, out, words.subList(1, words.size()));
                    return OK;
                } catch (Refused refused) {
                    err.println(NAME + ": " + refused.getMessage());
                    return REFUSED;
                }
            }
            case "atlassian" -> {
                if (help) {
                    out.print(ATLASSIAN);
                    return OK;
                }
                try {
                    String[] rest =
                            words.subList(Math.min(2, words.size()), words.size())
                                    .toArray(String[]::new);
                    switch (words.size() < 2 ? "" : words.get(1)) {
                        case "confluence" -> Confluence.run(folder, out, rest);
                        case "jira" -> Jira.run(folder, out, rest);
                        default ->
                                throw new Refused(
                                        "usage: " + Confluence.USAGE + ", or " + Jira.USAGE);
                    }
                    return OK;
                } catch (Refused refused) {
                    err.println(NAME + ": " + refused.getMessage());
                    return REFUSED;
                }
            }
            default -> {
                err.println(NAME + ": '" + command + "' is no command of " + NAME);
                err.print(USAGE);
                return UNKNOWN_COMMAND;
            }
        }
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
            throw new Refused("no editor: set EDITOR, or open " + file);
        }
        List<String> command = new ArrayList<>(List.of(editor.trim().split("\\s+")));
        command.add(file.toString());
        try {
            int code = new ProcessBuilder(command).inheritIO().start().waitFor();
            if (code != 0) {
                throw new Refused(editor + " ended with " + code);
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
        InputStream resource = ArchTool.class.getResourceAsStream(name);
        if (resource == null) {
            throw new IllegalStateException(name + " is not in the tool");
        }
        return resource;
    }
}
