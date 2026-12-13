package dk.mathmagicians.archie;

import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/// `archie diagrams`: a diagram written as text, PlantUML or Mermaid, drawn as an SVG by Kroki in
/// Docker. The text is the one design, kept in git; the drawing is generated from it, and
/// committed, so a page, a deck, and a PDF take the same picture.
final class Diagrams {

    static final String HELP =
            """
            Draw the diagrams you write as text. A .puml file is PlantUML, a .mmd file Mermaid;
            archie has Kroki draw each as an SVG, in Docker on this machine, and writes it under
            the folder of the drawings, to commit. The text is what you edit.

            USAGE
              archie diagrams generate | up | check | down

            COMMANDS
              generate:   Draw every diagram of the sources as an .svg; starts Kroki when it is down
              up:         Start Kroki in Docker
              check:      Say whether Kroki answers
              down:       Stop Kroki

            FLAGS
              -h, --help   Show help for a command

            EXAMPLES
              $ archie diagrams generate
              $ archie diagrams down
            """;

    private static final String USAGE = "archie diagrams generate | up | check | down";

    static final String SECTION = "diagrams";

    /// The settings, as `archie.yaml` names them.
    private static final String SOURCES = "diagrams.sources";

    private static final String DRAWINGS = "diagrams.drawings";
    private static final String PORT = "diagrams.port";
    private static final String IMAGE = "diagrams.image";
    private static final String MERMAID_IMAGE = "diagrams.mermaid-image";

    /// the language Kroki draws a file as, by the end of its name
    private static final Map<String, String> LANGUAGES =
            Map.of(
                    ".puml",
                    "plantuml",
                    ".plantuml",
                    "plantuml",
                    ".mmd",
                    "mermaid",
                    ".mermaid",
                    "mermaid");

    private static final String SVG = ".svg";

    /// Kroki and the container beside it that draws Mermaid, on a network of their own
    private static final String KROKI = "archie-kroki";

    private static final String MERMAID = KROKI + "-mermaid";
    private static final String DOCKER = "docker";

    /// the port Kroki listens on in its image
    private static final String IN_IMAGE_PORT = "8000";

    private static final String ADDRESS = "http://localhost:%s";
    private static final String HEALTH = ADDRESS + "/health";
    private static final String DRAW = ADDRESS + "/%s/svg";
    private static final int TRIES = 60;

    private static final String ANSWERS = "Kroki answers at " + ADDRESS;
    private static final String DOWN = "Kroki is down: archie diagrams up";
    private static final String NOT_UP = "Kroki does not answer at " + ADDRESS + " after a minute";
    private static final String NO_SOURCES = "%s is not there: the setting %s names the folder";
    private static final String NONE = "no diagram in %s: a .puml or a .mmd file is one";
    private static final String NOT_DRAWN = "%s is not drawn, %d: %s";
    private static final String DRAWN = "%s";

    private final Path folder;
    private final PrintStream out;
    private final Slidev.Docker docker;
    private final Settings settings;
    private final String port;
    private final HttpClient http = HttpClient.newHttpClient();

    private Diagrams(Path folder, PrintStream out, Slidev.Docker docker) {
        this.folder = folder.toAbsolutePath();
        this.out = out;
        this.docker = docker;
        this.settings = Settings.ofOrDefaults(folder);
        this.port = settings.value(PORT);
    }

    /// Runs the subcommand the words name.
    static void run(Path folder, PrintStream out, Slidev.Docker docker, List<String> words) {
        Diagrams diagrams = new Diagrams(folder, out, docker);
        switch (words.size() == 1 ? words.get(0) : "") {
            case "generate" -> diagrams.generate();
            case "up" -> diagrams.up();
            case "check" -> diagrams.check();
            case "down" -> diagrams.down();
            default -> throw Refused.usage(USAGE);
        }
    }

    /// Each diagram of the sources as an SVG under the folder of the drawings, by the path and the
    /// name of its source.
    private void generate() {
        Path sources = folder.resolve(settings.value(SOURCES));
        if (!Files.isDirectory(sources)) {
            throw new Refused(NO_SOURCES, settings.value(SOURCES), SOURCES);
        }
        Path drawings = folder.resolve(settings.value(DRAWINGS));
        List<Path> diagrams;
        try (Stream<Path> files = Files.walk(sources)) {
            diagrams =
                    files.filter(Files::isRegularFile)
                            .filter(file -> !file.startsWith(drawings))
                            .filter(file -> ours(sources.relativize(file)))
                            .filter(file -> language(file) != null)
                            .sorted()
                            .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        if (diagrams.isEmpty()) {
            throw new Refused(NONE, settings.value(SOURCES));
        }
        if (!answers()) {
            up();
        }
        for (Path diagram : diagrams) {
            String named = sources.relativize(diagram).toString();
            Path drawing = drawings.resolve(named.substring(0, named.lastIndexOf('.')) + SVG);
            try {
                HttpResponse<String> drawn =
                        http.send(
                                HttpRequest.newBuilder(
                                                URI.create(DRAW.formatted(port, language(diagram))))
                                        .header("Content-Type", "text/plain")
                                        .POST(HttpRequest.BodyPublishers.ofFile(diagram))
                                        .build(),
                                HttpResponse.BodyHandlers.ofString());
                if (drawn.statusCode() != 200) {
                    throw new Refused(NOT_DRAWN, diagram, drawn.statusCode(), drawn.body());
                }
                Files.createDirectories(drawing.getParent());
                Files.writeString(drawing, drawn.body());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new Refused(NOT_DRAWN, diagram, 0, "interrupted");
            }
            out.println(DRAWN.formatted(folder.relativize(drawing)));
        }
    }

    /// A diagram of ours is in no folder a tool brings, `node_modules`, and none a dot hides.
    private static boolean ours(Path file) {
        for (Path part : file) {
            String name = part.toString();
            if (name.equals("node_modules") || name.startsWith(".")) {
                return false;
            }
        }
        return true;
    }

    private static String language(Path file) {
        String name = file.getFileName().toString();
        int dot = name.lastIndexOf('.');
        return dot < 0 ? null : LANGUAGES.get(name.substring(dot));
    }

    /// Kroki and the container that draws Mermaid, started, and waited for until Kroki answers.
    private void up() {
        if (!answers()) {
            // a network or a container that is there already is left as it is
            docker.run(List.of(DOCKER, "network", "create", KROKI));
            docker.run(
                    List.of(
                            DOCKER,
                            "run",
                            "-d",
                            "--rm",
                            "--name",
                            MERMAID,
                            "--network",
                            KROKI,
                            settings.value(MERMAID_IMAGE)));
            docker(
                    List.of(
                            DOCKER,
                            "run",
                            "-d",
                            "--rm",
                            "--name",
                            KROKI,
                            "--network",
                            KROKI,
                            // on this machine only
                            "-p",
                            "127.0.0.1:" + port + ":" + IN_IMAGE_PORT,
                            "-e",
                            "KROKI_MERMAID_HOST=" + MERMAID,
                            settings.value(IMAGE)));
            for (int tried = 0; !answers(); tried++) {
                if (tried == TRIES) {
                    throw new Refused(NOT_UP, port);
                }
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new Refused(NOT_UP, port);
                }
            }
        }
        out.println(ANSWERS.formatted(port));
    }

    private void check() {
        if (!answers()) {
            throw new Refused(DOWN);
        }
        out.println(ANSWERS.formatted(port));
    }

    private void down() {
        docker.run(List.of(DOCKER, "stop", KROKI, MERMAID));
        docker.run(List.of(DOCKER, "network", "rm", KROKI));
    }

    private boolean answers() {
        try {
            return http.send(
                                    HttpRequest.newBuilder(URI.create(HEALTH.formatted(port)))
                                            .timeout(Duration.ofSeconds(2))
                                            .GET()
                                            .build(),
                                    HttpResponse.BodyHandlers.discarding())
                            .statusCode()
                    == 200;
        } catch (IOException e) {
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /// What Docker printed; a command that ends red is refused with what was run.
    private String docker(List<String> command) {
        Slidev.Docker.Answer answer = docker.run(command);
        if (answer.code() != 0) {
            throw Refused.endedWith(String.join(" ", command), answer.code());
        }
        return answer.printed();
    }
}
