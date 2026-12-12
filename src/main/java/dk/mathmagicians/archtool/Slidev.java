package dk.mathmagicians.archtool;

import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/// `archie slidev`: a deck is a `.md` file of the folder the setting `slidev.decks` names, played
/// by Slidev in Docker, from the image of the Dockerfile the setting `slidev.dockerfile` names.
/// Slidev gets the deck with its nuggets in place, written under `build/slides/decks`.
final class Slidev {

    static final String HELP =
            """
            Present, export, and publish a talk written as Markdown, for those approval meetings
            with IT boards. A deck is a .md file of the folder docs/slides, or of the folder the
            setting slidev.decks of archie.yaml names.

            For slides to work you need Docker installed. Archie takes it from there: she builds the
            Dockerfile the setting slidev.dockerfile names, and plays your deck in it with Slidev.
            A line of the deck that names a nugget, <!-- nugget: <file>#<nugget> -->, is replaced
            by that nugget before Slidev sees the deck; your deck stays as it is.

            USAGE
              archie slidev <subcommand> [flags] [--] [<deck>...]

            SUBCOMMANDS
              up <deck>:          Present the deck in the browser, with live reload and presenter
                                  notes; again, after a change, to show the change
              check:              The decks that are up, a line each with its address, or that none is
              down:               Stop the decks that are up
              export [<deck>...]: A deck as a PDF and a PowerPoint with editable text; without a
                                  deck, every deck
              build [<deck>...]:  A deck as a static site, a folder of its own, to publish under a
                                  path, as GitHub Pages serves it; without a deck, every deck

            FLAGS
                  --base <path>   The path the site of build is served under, /<repository>/ on
                                  GitHub Pages. Without it, the setting slidev.base, else /
              -h, --help          Show help for a command

            EXAMPLES
              $ archie slidev up archies-journey
              $ archie slidev check
              $ archie slidev down
              $ archie slidev export
              $ archie slidev build --base /solution-architecture-tools/
            """;

    /// Docker, as the tool calls it: a command line, and what it answered.
    interface Docker {
        Answer run(List<String> command);

        /// The code a command ended with, and what it printed.
        record Answer(int code, String printed) {}
    }

    private static final String IMAGE = "archie-slidev";
    private static final String CONTAINER = IMAGE + "-";
    private static final Path GENERATED = Path.of("build", "slides", "decks");

    /// the setting of the port of the first deck; the next deck plays on the next port
    private static final String PORT = "slidev.port";

    private static final int LAST_PORT = 65535;
    private static final String NO_PORT = "%s: %s: %s is no port, a number from 1 to " + LAST_PORT;

    private static final String USAGE =
            "archie slidev up <deck> | check | down | export [<deck>...] | build"
                    + " [--base <path>] [<deck>...]";

    /// The settings, as `archie.yaml` names them.
    private static final String DECKS = "slidev.decks";

    private static final String DOCKERFILE = "slidev.dockerfile";
    private static final String SITE = "slidev.site";
    private static final String BASE = "slidev.base";
    private static final String EXPORTS = "slidev.exports";

    /// A deck is a file of Markdown.
    private static final String MD = ".md";

    private static final String PDF = ".pdf";
    private static final String POWERPOINT = ".pptx";

    /// The folders of the image: the decks, the site it builds, and what it exports.
    private static final String IN_IMAGE_DECKS = "/slides";

    private static final String IN_IMAGE_SITE = "/site";
    private static final String IN_IMAGE_EXPORTS = "/pdf";

    private static final String DOCKER = "docker";
    private static final String RUN = "run";
    private static final String ONCE = "--rm";
    private static final String MOUNT = "-v";
    private static final String MOUNTED = "%s:%s";
    private static final String FORMAT = "--format";

    private static final String ADDRESS = "http://localhost:%d";
    private static final String LISTED = "%s\t%s";
    private static final String NONE_UP = "no deck is up: archie slidev up <deck>";
    private static final String NO_DECK = "no deck %s in %s%s";
    private static final String NO_IMAGE =
            "the image of Slidev this tool publishes is not there yet: name your own Dockerfile"
                    + " with the setting %s of %s";

    private static String file(String deck) {
        return deck + MD;
    }

    /// A folder or a file of the machine, as Docker mounts it in the image.
    private static List<String> mount(Object ofTheMachine, String inImage) {
        return List.of(MOUNT, MOUNTED.formatted(ofTheMachine, inImage));
    }

    private final Path folder;
    private final PrintStream out;
    private final Docker docker;
    private final Settings settings;
    private final Path decks;

    /// the port of the first deck
    private final int first;

    private Slidev(Path folder, PrintStream out, Docker docker) {
        this.folder = folder.toAbsolutePath();
        this.out = out;
        this.docker = docker;
        this.settings = Settings.ofOrDefaults(folder);
        this.decks = this.folder.resolve(settings.value(DECKS));
        this.first = port(settings);
    }

    /// Runs the subcommand the words name. `base` is the flag `--base`, or nothing.
    static void run(Path folder, PrintStream out, Docker docker, String base, List<String> words) {
        String subcommand = words.isEmpty() ? "" : words.get(0);
        List<String> named = words.subList(Math.min(1, words.size()), words.size());
        Slidev slidev = new Slidev(folder, out, docker);
        if (subcommand.equals("up") && named.size() == 1) {
            slidev.up(named.get(0));
        } else if (subcommand.equals("check") && named.isEmpty()) {
            slidev.check();
        } else if (subcommand.equals("down") && named.isEmpty()) {
            slidev.down();
        } else if (subcommand.equals("export")) {
            slidev.export(named);
        } else if (subcommand.equals("build")) {
            slidev.build(named, base);
        } else {
            throw Refused.usage(USAGE);
        }
    }

    private void up(String deck) {
        decks(List.of(deck));
        int port = port(deck);
        List<String> mounts = prepared(deck);
        if (!up().contains(deck)) {
            List<String> command =
                    new ArrayList<>(List.of(DOCKER, RUN, "-d", ONCE, "--name", CONTAINER + deck));
            command.addAll(List.of("-p", "127.0.0.1:%1$d:%1$d".formatted(port)));
            command.addAll(mounts);
            command.addAll(List.of(IMAGE, file(deck), "--remote", "--port=" + port));
            docker(command);
        }
        out.println(listed(deck));
    }

    private void check() {
        List<String> up = up();
        if (up.isEmpty()) {
            out.println(NONE_UP);
        }
        up.forEach(deck -> out.println(listed(deck)));
    }

    private void down() {
        List<String> up = up();
        if (!up.isEmpty()) {
            List<String> command = new ArrayList<>(List.of(DOCKER, "stop"));
            up.forEach(deck -> command.add(CONTAINER + deck));
            docker(command);
        }
        up.forEach(out::println);
    }

    private void export(List<String> named) {
        Path exports = Path.of(settings.value(EXPORTS));
        for (String deck : decks(named)) {
            List<String> run = played(deck, exports, IN_IMAGE_EXPORTS, "export");
            List<String> waits = List.of("--wait", "3000", "--timeout", "120000", "--output");
            List<String> pdf = new ArrayList<>(run);
            pdf.addAll(waits);
            pdf.add(IN_IMAGE_EXPORTS + "/" + deck + PDF);
            docker(pdf);
            List<String> powerPoint = new ArrayList<>(run);
            powerPoint.addAll(List.of(FORMAT, "pptx-editable"));
            powerPoint.addAll(waits);
            powerPoint.add(IN_IMAGE_EXPORTS + "/" + deck + POWERPOINT);
            docker(powerPoint);
            out.println(exports.resolve(deck + PDF));
            out.println(exports.resolve(deck + POWERPOINT));
        }
    }

    private void build(List<String> named, String base) {
        Path site = Path.of(settings.value(SITE));
        String under = slashed(base != null ? base : settings.value(BASE));
        for (String deck : decks(named)) {
            List<String> command = played(deck, site, IN_IMAGE_SITE, "build");
            command.addAll(
                    List.of("--base", under + deck + "/", "--out", IN_IMAGE_SITE + "/" + deck));
            docker(command);
            out.println(site.resolve(deck));
        }
    }

    /// The command that plays a deck once, with a folder of the repository mounted for what Slidev
    /// writes: `docker run`, the mounts, the image, and what Slidev does with the deck.
    private List<String> played(String deck, Path written, String inImage, String does) {
        List<String> command = new ArrayList<>(List.of(DOCKER, RUN, ONCE));
        command.addAll(prepared(deck));
        command.addAll(mount(folder.resolve(written), inImage));
        command.addAll(List.of(IMAGE, does, file(deck)));
        return command;
    }

    private String listed(String deck) {
        return LISTED.formatted(deck, address(deck));
    }

    /// A path with a slash at both ends, as a site is served under it.
    private static String slashed(String base) {
        String inner = base.replaceAll("^/+|/+$", "");
        return inner.isEmpty() ? "/" : "/" + inner + "/";
    }

    /// The image is built, and the deck written with its nuggets in place: the mounts that give
    /// Slidev the folder of the decks, the packages of the image over the folder's, and the written
    /// deck in place of its source.
    private List<String> prepared(String deck) {
        image();
        Path written = folder.resolve(GENERATED).resolve(file(deck));
        try {
            Files.createDirectories(written.getParent());
            List<String> lines = Files.readAllLines(decks.resolve(file(deck)));
            Files.writeString(
                    written,
                    String.join("\n", Nugget.embedded(folder, lines)) + "\n",
                    StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        List<String> mounts = new ArrayList<>(mount(decks, IN_IMAGE_DECKS));
        mounts.addAll(List.of(MOUNT, IN_IMAGE_DECKS + "/node_modules"));
        mounts.addAll(mount(written, IN_IMAGE_DECKS + "/" + file(deck) + ":ro"));
        return mounts;
    }

    private boolean built;

    private void image() {
        if (built) {
            return;
        }
        String named = settings.valueOr(DOCKERFILE, null);
        if (named == null) {
            throw new Refused(NO_IMAGE, DOCKERFILE, Init.SETTINGS);
        }
        Path dockerfile = folder.resolve(named);
        docker(
                List.of(
                        DOCKER,
                        "build",
                        "-q",
                        "-t",
                        IMAGE,
                        "-f",
                        dockerfile.toString(),
                        dockerfile.getParent().toString()));
        built = true;
    }

    /// The decks that are up, by the containers Docker lists.
    private List<String> up() {
        String listed =
                docker(
                        List.of(
                                DOCKER,
                                "ps",
                                "--filter",
                                "name=" + CONTAINER,
                                FORMAT,
                                "{{.Names}}"));
        return listed.lines()
                .map(String::strip)
                .filter(name -> name.startsWith(CONTAINER))
                .map(name -> name.substring(CONTAINER.length()))
                .sorted()
                .toList();
    }

    private String address(String deck) {
        return ADDRESS.formatted(port(deck));
    }

    /// The port a deck plays on: the port of the setting for the first deck by name, the next one
    /// for the next.
    private int port(String deck) {
        return first + Math.max(0, all().indexOf(deck));
    }

    /// The port the setting names, or the refusal of a value that is no port.
    private static int port(Settings settings) {
        String named = settings.value(PORT);
        try {
            int port = Integer.parseInt(named);
            if (port >= 1 && port <= LAST_PORT) {
                return port;
            }
        } catch (NumberFormatException e) {
            // refused below, as a number out of range is
        }
        throw new Refused(NO_PORT, Init.SETTINGS, PORT, named);
    }

    /// The decks that are named, or every deck where none is; a name the folder has not is refused.
    private List<String> decks(List<String> named) {
        List<String> all = all();
        for (String deck : named) {
            if (!all.contains(deck)) {
                throw new Refused(NO_DECK, deck, settings.value(DECKS), Refused.itHas(all));
            }
        }
        return named.isEmpty() ? all : named;
    }

    /// Every deck of the folder, by name: a `.md` file is a deck.
    private List<String> all() {
        if (!Files.isDirectory(decks)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(decks)) {
            return files.map(file -> file.getFileName().toString())
                    .filter(name -> name.endsWith(MD))
                    .map(name -> name.substring(0, name.length() - MD.length()))
                    .sorted()
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// What Docker printed; a command that ends red is refused with what was run.
    private String docker(List<String> command) {
        Docker.Answer answer = docker.run(command);
        if (answer.code() != 0) {
            throw Refused.endedWith(String.join(" ", command), answer.code());
        }
        return answer.printed();
    }
}
