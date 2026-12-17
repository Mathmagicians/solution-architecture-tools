package dk.mathmagicians.archie;

import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;

/// `archie diagrams`: a diagram written as text, PlantUML or Mermaid, drawn as an SVG by Kroki in
/// Docker. The text is the one design, kept in git; the drawing is generated from it, and
/// committed, so a page, a deck, and a PDF take the same picture.
final class Diagrams {

    static final String HELP =
            """
            I draw the diagrams you write as text. A .puml file is PlantUML, a .mmd file Mermaid.
            I have Kroki draw each as an SVG, in Docker on this machine, and write it under the
            folder of the drawings, to commit. The text is what you edit; a page, a slide, and a
            file on GitHub show the SVG.

            USAGE
              archie diagrams generate | status | up | check | down

            COMMANDS
              generate:   I draw each diagram whose source changed, or whose Kroki did, as an
                          .svg, and leave the others. I start Kroki when I need it.
              status:     What generate would draw, a line per drawing: A not drawn yet,
                          M its source or Kroki changed. I write nothing and need no Docker.
              up:         Start Kroki in Docker
              check:      Say whether Kroki answers
              down:       Stop Kroki

            A drawing carries my mark on its last line, under my glasses, [0]-[0]: the SHA-256
            of its source and the images that drew it. That is how I know a drawing is current.

            I write your style into each drawing: the CSS file the setting diagrams.style names,
            docs/diagrams/diagrams.css. archie init diagrams writes mine, paper under a drawing
            so its lines show on a dark page, for you to change. A change of it is an M.

            FLAGS
              -h, --help   Show help for a command

            EXAMPLES
              $ archie diagrams status
              $ archie diagrams generate
              $ archie diagrams down
            """;

    private static final String USAGE = "archie diagrams generate | status | up | check | down";

    static final String SECTION = "diagrams";

    /// The settings, as `archie.yaml` names them.
    private static final String SOURCES = "diagrams.sources";

    private static final String DRAWINGS = "diagrams.drawings";
    private static final String STYLE = "diagrams.style";
    private static final String PORT = "diagrams.port";
    private static final String IMAGE = "diagrams.image";
    private static final String MERMAID_IMAGE = "diagrams.mermaid-image";

    private static final String MERMAID_LANGUAGE = "mermaid";

    /// the language Kroki draws a file as, by the end of its name
    private static final Map<String, String> LANGUAGES =
            Map.of(
                    ".puml",
                    "plantuml",
                    ".plantuml",
                    "plantuml",
                    ".mmd",
                    MERMAID_LANGUAGE,
                    ".mermaid",
                    MERMAID_LANGUAGE);

    /// its subcommands of its own, as they are typed
    static final String GENERATE = "generate";

    static final String STATUS = "status";

    private static final String SVG = ".svg";

    /// the style as the jar holds it
    private static final String SEED = "diagrams.css";

    /// Kroki and the container beside it that draws Mermaid, on a network of their own
    private static final String KROKI = "archie-kroki";

    private static final String MERMAID = KROKI + "-mermaid";
    private static final String DOCKER = Archie.DOCKER;
    private static final String NETWORK = "network";
    private static final String FILTER = "--filter";
    private static final String OURS = "name=" + KROKI;
    private static final String FORMAT = "--format";

    /// the port Kroki listens on in its image
    private static final String IN_IMAGE_PORT = "8000";

    private static final String ADDRESS = "http://localhost:%s";
    private static final String HEALTH = ADDRESS + "/health";
    private static final String DRAW = ADDRESS + "/%s/svg";
    private static final int TRIES = 60;

    /// the status Kroki answers a diagram it drew, and its health, with
    private static final int DREW = 200;

    private static final String ANSWERS = "Kroki answers at " + ADDRESS;
    private static final String DOWN = "Kroki is down: archie diagrams up";
    private static final String NOT_UP = "Kroki does not answer at " + ADDRESS + " after a minute";
    private static final String NO_SOURCES = "%s is not there: the setting %s names the folder";
    private static final String NONE = "no diagram in %s: a .puml or a .mmd file is one";
    private static final String NOT_DRAWN = "%s is not drawn, %d: %s";
    private static final String DRAWN = "%s";
    private static final String NOTHING_UP =
            "Kroki is not up. I can offer you my pencils, or should we use Kroki? archie diagrams"
                    + " up";
    private static final String AS_THEIR_SOURCES =
            "Every drawing is as its source. Nothing for me to draw.";

    /// The last line of a drawing, under the glasses of the logo: the SHA-256 of its source, the
    /// images of Kroki that drew it, and, where it took a style, the SHA-256 of the style.
    private static final String MARK = "<!-- [0]-[0] kept by archie diagrams: sha256:%s %s -->";

    private static final String STYLE_MARK = "style:sha256:%s";

    /// the style in a drawing; as CDATA, a `<` or an `&` of the CSS is no markup
    private static final String STYLED = "<style><![CDATA[%s]]></style>";

    private static final String END = "</svg>";

    /// a line of status, and its letters, as `archie confluence status` has them
    private static final String LINE = "%s %s";

    private static final String NOT_DRAWN_YET = "A";
    private static final String CHANGED = "M";

    /// Kroki as a command asks it: whether it answers, and a diagram drawn.
    interface Kroki {
        boolean answers();

        /// The status Kroki answers with, 200 for a diagram it drew, and the SVG or what it says.
        Slidev.Docker.Answer drawn(String language, Path diagram);
    }

    /// Kroki over HTTP, on that port of this machine.
    static Kroki overHttp(String port) {
        return new OverHttp(port);
    }

    /// The style the tool brings, which `archie init diagrams` writes for a repository to change.
    static String seed() {
        return Brief.seed(SEED);
    }

    /// The file of the style of a repository, as its setting names it.
    static Path style(Path folder) {
        return folder.resolve(Settings.ofOrDefaults(folder).value(STYLE));
    }

    private final Path folder;
    private final PrintStream out;
    private final PrintStream err;
    private final Slidev.Docker docker;
    private final Settings settings;
    private final String port;
    private final Kroki kroki;

    /// the style of the repository, or null where its file is not there
    private final String style;

    private Diagrams(
            Path folder,
            PrintStream out,
            PrintStream err,
            Slidev.Docker docker,
            Function<String, Kroki> kroki) {
        this.folder = folder.toAbsolutePath();
        this.out = out;
        this.err = err;
        this.docker = docker;
        this.settings = Settings.ofOrDefaults(folder);
        this.port = settings.value(PORT);
        this.kroki = kroki.apply(port);
        Path file = this.folder.resolve(settings.value(STYLE));
        try {
            this.style = Files.isRegularFile(file) ? Files.readString(file) : null;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// Runs the subcommand the words name. What the command wrote is printed to `out`, and a line
    /// about a run that wrote nothing to `err`; `kroki` gives Kroki on a port.
    static void run(
            Path folder,
            PrintStream out,
            PrintStream err,
            Slidev.Docker docker,
            Function<String, Kroki> kroki,
            List<String> words) {
        Diagrams diagrams = new Diagrams(folder, out, err, docker, kroki);
        switch (words.size() == 1 ? words.get(0) : "") {
            case GENERATE -> diagrams.generate();
            case STATUS -> diagrams.status();
            case Archie.UP -> diagrams.up();
            case Archie.CHECK -> diagrams.check();
            case Archie.DOWN -> diagrams.down();
            default -> throw Refused.usage(USAGE);
        }
    }

    /// Each diagram of the sources whose drawing does not carry its mark, as an SVG under the
    /// folder of the drawings, by the path and the name of its source. Kroki is asked, and started,
    /// for a run that draws.
    private void generate() {
        List<Path> toDraw = diagrams().stream().filter(diagram -> state(diagram) != null).toList();
        if (toDraw.isEmpty()) {
            err.println(Archie.said(AS_THEIR_SOURCES));
            return;
        }
        if (!kroki.answers()) {
            start();
            // stdout holds the drawings only, a line each, for the command that reads them
            err.println(Archie.said(ANSWERS.formatted(port)));
        }
        for (Path diagram : toDraw) {
            Path drawing = drawing(diagram);
            Slidev.Docker.Answer drawn = kroki.drawn(language(diagram), diagram);
            if (drawn.code() != DREW) {
                throw new Refused(NOT_DRAWN, diagram, drawn.code(), drawn.printed());
            }
            try {
                Files.createDirectories(drawing.getParent());
                Files.writeString(
                        drawing,
                        styled(drawn.printed().stripTrailing()) + "\n" + mark(diagram) + "\n");
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            out.println(DRAWN.formatted(folder.relativize(drawing)));
        }
    }

    /// What a generate changes, a line per drawing, as a line of `git status`; nothing is written.
    private void status() {
        for (Path diagram : diagrams()) {
            String state = state(diagram);
            if (state != null) {
                out.println(LINE.formatted(state, folder.relativize(drawing(diagram))));
            }
        }
    }

    /// The diagrams of the sources, by their paths.
    private List<Path> diagrams() {
        Path sources = sources();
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
        return diagrams;
    }

    private Path sources() {
        return folder.resolve(settings.value(SOURCES));
    }

    private Path drawing(Path diagram) {
        String named = sources().relativize(diagram).toString();
        return folder.resolve(settings.value(DRAWINGS))
                .resolve(named.substring(0, named.lastIndexOf('.')) + SVG);
    }

    /// What a generate does with the diagram: draws it for the first time, draws it again, or,
    /// null, leaves the drawing that carries its mark.
    private String state(Path diagram) {
        Path drawing = drawing(diagram);
        if (!Files.isRegularFile(drawing)) {
            return NOT_DRAWN_YET;
        }
        try {
            return Files.readString(drawing).stripTrailing().endsWith("\n" + mark(diagram))
                    ? null
                    : CHANGED;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// The drawing with the style of the repository as its last element, where a rule of it wins
    /// over one of the same weight that Kroki wrote.
    private String styled(String svg) {
        int end = svg.lastIndexOf(END);
        return style == null || end < 0
                ? svg
                : svg.substring(0, end) + STYLED.formatted(style) + svg.substring(end);
    }

    /// The mark of the drawing of a diagram: what its source is, the images that draw it, and the
    /// style it takes.
    private String mark(Path diagram) {
        String images =
                language(diagram).equals(MERMAID_LANGUAGE)
                        ? settings.value(IMAGE) + " " + settings.value(MERMAID_IMAGE)
                        : settings.value(IMAGE);
        String drawnWith =
                style == null
                        ? images
                        : images
                                + " "
                                + STYLE_MARK.formatted(
                                        sha256(style.getBytes(StandardCharsets.UTF_8)));
        try {
            return MARK.formatted(sha256(Files.readAllBytes(diagram)), drawnWith);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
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

    private void up() {
        start();
        out.println(ANSWERS.formatted(port));
    }

    /// Kroki and the container that draws Mermaid, started, and waited for until Kroki answers.
    private void start() {
        if (!kroki.answers()) {
            // a network or a container that is there already is left as it is
            docker.run(List.of(DOCKER, NETWORK, "create", KROKI));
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
            for (int tried = 0; !kroki.answers(); tried++) {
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
    }

    private void check() {
        if (!kroki.answers()) {
            throw new Refused(DOWN);
        }
        out.println(ANSWERS.formatted(port));
    }

    /// Stops what of Kroki is up, and prints it; Docker is asked first, so a run with nothing up
    /// stops nothing.
    private void down() {
        List<String> up = listed(List.of(DOCKER, Slidev.PS, FILTER, OURS, FORMAT, "{{.Names}}"));
        if (!up.isEmpty()) {
            List<String> stop = new ArrayList<>(List.of(DOCKER, "stop"));
            stop.addAll(up);
            docker(stop);
        }
        // the name of the container that draws Mermaid starts as the network is named
        if (listed(List.of(DOCKER, NETWORK, "ls", FILTER, OURS, FORMAT, "{{.Name}}"))
                .contains(KROKI)) {
            docker(List.of(DOCKER, NETWORK, "rm", KROKI));
        }
        if (up.isEmpty()) {
            err.println(Archie.said(NOTHING_UP));
        }
        up.forEach(out::println);
    }

    /// The names Docker lists, sorted.
    private List<String> listed(List<String> command) {
        return docker(command)
                .lines()
                .map(String::strip)
                .filter(s -> !s.isEmpty())
                .sorted()
                .toList();
    }

    private record OverHttp(String port, HttpClient http) implements Kroki {

        OverHttp(String port) {
            this(port, HttpClient.newHttpClient());
        }

        @Override
        public boolean answers() {
            try {
                return http.send(
                                        HttpRequest.newBuilder(URI.create(HEALTH.formatted(port)))
                                                .timeout(Duration.ofSeconds(2))
                                                .GET()
                                                .build(),
                                        HttpResponse.BodyHandlers.discarding())
                                .statusCode()
                        == DREW;
            } catch (IOException e) {
                return false;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }

        @Override
        public Slidev.Docker.Answer drawn(String language, Path diagram) {
            try {
                HttpResponse<String> drawn =
                        http.send(
                                HttpRequest.newBuilder(URI.create(DRAW.formatted(port, language)))
                                        .header("Content-Type", "text/plain")
                                        .POST(HttpRequest.BodyPublishers.ofFile(diagram))
                                        .build(),
                                HttpResponse.BodyHandlers.ofString());
                return new Slidev.Docker.Answer(drawn.statusCode(), drawn.body());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return new Slidev.Docker.Answer(0, "interrupted");
            }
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
