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

/// `arch-tool slidev`: a deck is a `.md` file of the folder the setting `slidev.decks` names,
/// played by Slidev in Docker, from the image of the Dockerfile the setting `slidev.dockerfile`
/// names. Slidev gets the deck with its nuggets in place, written under `build/slides/decks`.
final class Slidev {

    static final String HELP =
            """
            Present, export, and publish a talk written as Markdown, for those approval meetings
            with IT boards. A deck is a .md file of the folder slides, or of the folder the setting
            slidev.decks of arch-tool.yaml names.

            For slides to work you need Docker installed. Archie takes it from there: she builds the
            Dockerfile the setting slidev.dockerfile names, and plays your deck in it with Slidev.
            A line of the deck that names a nugget, <!-- nugget: <file>#<nugget> -->, is replaced
            by that nugget before Slidev sees the deck; your deck stays as it is.

            USAGE
              arch-tool slidev <subcommand> [flags] [--] [<deck>...]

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
              $ arch-tool slidev up archies-journey
              $ arch-tool slidev check
              $ arch-tool slidev down
              $ arch-tool slidev export
              $ arch-tool slidev build --base /solution-architecture-tools/
            """;

    /// Docker, as the tool calls it: a command line, and what it answered.
    interface Docker {
        Answer run(List<String> command);

        /// The code a command ended with, and what it printed.
        record Answer(int code, String printed) {}
    }

    private static final String IMAGE = "arch-tool-slidev";
    private static final String CONTAINER = IMAGE + "-";
    private static final Path GENERATED = Path.of("build", "slides", "decks");

    /// the port of the first deck; the next deck plays on the next port
    private static final int PORT = 3030;

    private final Path folder;
    private final PrintStream out;
    private final Docker docker;
    private final Settings settings;
    private final Path decks;

    private Slidev(Path folder, PrintStream out, Docker docker) {
        this.folder = folder.toAbsolutePath();
        this.out = out;
        this.docker = docker;
        this.settings = Settings.ofOrDefaults(folder);
        this.decks = this.folder.resolve(settings.value("slidev.decks"));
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
            throw new Refused(
                    "usage: arch-tool slidev up <deck> | check | down | export [<deck>...] | build"
                            + " [--base <path>] [<deck>...]");
        }
    }

    private void up(String deck) {
        decks(List.of(deck));
        int port = PORT + all().indexOf(deck);
        List<String> mounts = prepared(deck);
        if (!up().contains(deck)) {
            List<String> command =
                    new ArrayList<>(
                            List.of("docker", "run", "-d", "--rm", "--name", CONTAINER + deck));
            command.addAll(List.of("-p", "127.0.0.1:" + port + ":" + port));
            command.addAll(mounts);
            command.addAll(List.of(IMAGE, deck + ".md", "--remote", "--port=" + port));
            docker(command);
        }
        out.println(deck + "\t" + address(deck));
    }

    private void check() {
        List<String> up = up();
        if (up.isEmpty()) {
            out.println("no deck is up: arch-tool slidev up <deck>");
        }
        up.forEach(deck -> out.println(deck + "\t" + address(deck)));
    }

    private void down() {
        List<String> up = up();
        if (!up.isEmpty()) {
            List<String> command = new ArrayList<>(List.of("docker", "stop"));
            up.forEach(deck -> command.add(CONTAINER + deck));
            docker(command);
        }
        up.forEach(out::println);
    }

    private void export(List<String> named) {
        String exports = settings.value("slidev.exports");
        for (String deck : decks(named)) {
            List<String> run = new ArrayList<>(List.of("docker", "run", "--rm"));
            run.addAll(prepared(deck));
            run.addAll(List.of("-v", folder.resolve(exports) + ":/pdf", IMAGE));
            run.addAll(List.of("export", deck + ".md"));
            List<String> waits = List.of("--wait", "3000", "--timeout", "120000", "--output");
            List<String> pdf = new ArrayList<>(run);
            pdf.addAll(waits);
            pdf.add("/pdf/" + deck + ".pdf");
            docker(pdf);
            List<String> powerPoint = new ArrayList<>(run);
            powerPoint.addAll(List.of("--format", "pptx-editable"));
            powerPoint.addAll(waits);
            powerPoint.add("/pdf/" + deck + ".pptx");
            docker(powerPoint);
            out.println(Path.of(exports).resolve(deck + ".pdf"));
            out.println(Path.of(exports).resolve(deck + ".pptx"));
        }
    }

    private void build(List<String> named, String base) {
        String site = settings.value("slidev.site");
        String under = slashed(base != null ? base : settings.value("slidev.base"));
        for (String deck : decks(named)) {
            List<String> command = new ArrayList<>(List.of("docker", "run", "--rm"));
            command.addAll(prepared(deck));
            command.addAll(List.of("-v", folder.resolve(site) + ":/site", IMAGE));
            command.addAll(List.of("build", deck + ".md"));
            command.addAll(List.of("--base", under + deck + "/", "--out", "/site/" + deck));
            docker(command);
            out.println(Path.of(site).resolve(deck));
        }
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
        Path written = folder.resolve(GENERATED).resolve(deck + ".md");
        try {
            Files.createDirectories(written.getParent());
            List<String> lines = Files.readAllLines(decks.resolve(deck + ".md"));
            Files.writeString(
                    written,
                    String.join("\n", Nugget.embedded(folder, lines)) + "\n",
                    StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return List.of(
                "-v",
                decks + ":/slides",
                "-v",
                "/slides/node_modules",
                "-v",
                written + ":/slides/" + deck + ".md:ro");
    }

    private boolean built;

    private void image() {
        if (built) {
            return;
        }
        String named = settings.valueOr("slidev.dockerfile", null);
        if (named == null) {
            throw new Refused(
                    "the image of Slidev this tool publishes is not there yet: name your own"
                            + " Dockerfile with the setting slidev.dockerfile of "
                            + Init.SETTINGS);
        }
        Path dockerfile = folder.resolve(named);
        docker(
                List.of(
                        "docker",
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
                                "docker",
                                "ps",
                                "--filter",
                                "name=" + CONTAINER,
                                "--format",
                                "{{.Names}}"));
        return listed.lines()
                .map(String::strip)
                .filter(name -> name.startsWith(CONTAINER))
                .map(name -> name.substring(CONTAINER.length()))
                .sorted()
                .toList();
    }

    private String address(String deck) {
        return "http://localhost:" + (PORT + Math.max(0, all().indexOf(deck)));
    }

    /// The decks that are named, or every deck where none is; a name the folder has not is refused.
    private List<String> decks(List<String> named) {
        List<String> all = all();
        for (String deck : named) {
            if (!all.contains(deck)) {
                throw new Refused(
                        "no deck "
                                + deck
                                + " in "
                                + settings.value("slidev.decks")
                                + (all.isEmpty() ? "" : "; it has: " + String.join(", ", all)));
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
                    .filter(name -> name.endsWith(".md"))
                    .map(name -> name.substring(0, name.length() - ".md".length()))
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
            throw new Refused(String.join(" ", command) + " ended with " + answer.code());
        }
        return answer.printed();
    }
}
