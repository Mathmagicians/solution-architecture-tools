package dk.mathmagicians.archie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DiagramsTest {

    private static final String SOURCES = "docs/diagrams";
    private static final String DRAWINGS = "docs/generated/diagrams";
    private static final String FLOW = "graph TD;\n  hat --> glasses;\n";
    private static final String STAR = "  glasses --> star;\n";
    private static final String SVG = "<svg>drawn</svg>";

    /// the last line of a drawing of Mermaid: the SHA-256 of its source, and the two images
    private static final String MARK =
            "^<!-- \\[0\\]-\\[0\\] kept by archie diagrams: sha256:[0-9a-f]{64} \\S+ \\S+ -->$";

    private static final String PAPER = "svg:root { background: #ffffff; }\n";

    /// the mark of a drawing that took a style: the SHA-256 of the style after the images
    private static final String MARK_WITH_A_STYLE =
            "^<!-- \\[0\\]-\\[0\\] kept by archie diagrams: sha256:[0-9a-f]{64} \\S+ \\S+"
                    + " style:sha256:[0-9a-f]{64} -->$";

    @TempDir Path folder;

    private final Printed out = new Printed();
    private final Printed err = new Printed();

    /// what Docker was asked to run, and the diagrams Kroki was asked to draw
    private final List<List<String>> ran = new ArrayList<>();

    private final List<Path> drew = new ArrayList<>();
    private boolean krokiAnswers = true;
    private boolean dockerStartsKroki;

    /// what Docker prints, by the command as it is typed; a command no test named prints nothing
    private final Map<String, String> dockerPrints = new HashMap<>();

    private static final String UP = "docker ps --filter name=archie-kroki --format {{.Names}}";
    private static final String NETWORKS =
            "docker network ls --filter name=archie-kroki --format {{.Name}}";

    private final Diagrams.Kroki kroki =
            new Diagrams.Kroki() {
                @Override
                public boolean answers() {
                    return krokiAnswers;
                }

                @Override
                public Slidev.Docker.Answer drawn(String language, Path diagram) {
                    drew.add(diagram);
                    return new Slidev.Docker.Answer(200, SVG);
                }
            };

    private void run(String word) {
        Diagrams.run(
                folder,
                out.stream(),
                err.stream(),
                command -> {
                    ran.add(command);
                    krokiAnswers |= dockerStartsKroki && command.contains("run");
                    return new Slidev.Docker.Answer(
                            0, dockerPrints.getOrDefault(String.join(" ", command), ""));
                },
                port -> kroki,
                List.of(word));
    }

    private void source(String name, String text) throws IOException {
        Path source = folder.resolve(SOURCES).resolve(name);
        Files.createDirectories(source.getParent());
        Files.writeString(source, text);
    }

    private Path drawing(String name) {
        return folder.resolve(DRAWINGS).resolve(name);
    }

    @Test
    void generateDrawsASourceAsAnSvgThatCarriesTheMarkOfItsSourceOnItsLastLine()
            throws IOException {
        source("flow.mmd", FLOW);

        run("generate");

        assertEquals(DRAWINGS + "/flow.svg\n", out.portable());
        List<String> drawn = Files.readAllLines(drawing("flow.svg"));
        assertEquals(SVG, drawn.get(0));
        assertTrue(drawn.get(drawn.size() - 1).matches(MARK), drawn.toString());
    }

    @Test
    void generateThatStartsKrokiPrintsTheDrawingsOnlyAndSaysOnStderrThatKrokiAnswers()
            throws IOException {
        source("flow.mmd", FLOW);
        krokiAnswers = false;
        dockerStartsKroki = true;

        run("generate");

        assertEquals(DRAWINGS + "/flow.svg\n", out.portable());
        assertEquals("archie: Kroki answers at http://localhost:4747\n", err.portable());
    }

    @Test
    void generateWritesTheStyleOfTheRepositoryIntoADrawingAndItsMarkNamesIt() throws IOException {
        source("flow.mmd", FLOW);
        source("diagrams.css", PAPER);

        run("generate");

        List<String> drawn = Files.readAllLines(drawing("flow.svg"));
        assertEquals(
                "<svg>drawn<style><![CDATA[" + PAPER + "]]></style></svg>",
                String.join("\n", drawn.subList(0, drawn.size() - 1)));
        assertTrue(drawn.get(drawn.size() - 1).matches(MARK_WITH_A_STYLE), drawn.toString());
        // the style is no diagram
        assertEquals(1, drew.size());
    }

    @Test
    void statusNamesADrawingWhoseStyleChanged() throws IOException {
        source("flow.mmd", FLOW);
        source("diagrams.css", PAPER);
        run("generate");
        out.reset();
        source("diagrams.css", PAPER + "text { font-family: serif; }\n");

        run("status");

        assertEquals("M " + DRAWINGS + "/flow.svg\n", out.portable());
    }

    @Test
    void aSecondGenerateLeavesADrawingThatIsAsItsSourceAndAsksKrokiNothing() throws IOException {
        source("flow.mmd", FLOW);
        run("generate");
        out.reset();
        krokiAnswers = false;

        run("generate");

        assertEquals("", out.text());
        assertEquals(1, drew.size());
        // Kroki is down, and is not started for a run that draws nothing
        assertEquals(List.of(), ran);
        assertEquals(
                "archie: Every drawing is as its source. Nothing for me to draw.\n",
                err.portable());
    }

    @Test
    void generateDrawsAgainADrawingWhoseSourceChanged() throws IOException {
        source("flow.mmd", FLOW);
        run("generate");
        out.reset();
        source("flow.mmd", FLOW + STAR);

        run("generate");

        assertEquals(DRAWINGS + "/flow.svg\n", out.portable());
        assertEquals(2, drew.size());
    }

    @Test
    void statusNamesADrawingWhoseSourceChangedAndOneThatIsNotDrawnAndWritesNothing()
            throws IOException {
        source("flow.mmd", FLOW);
        run("generate");
        out.reset();
        source("flow.mmd", FLOW + STAR);
        source("gnome.puml", "@startuml\n@enduml\n");

        run("status");

        assertEquals("M " + DRAWINGS + "/flow.svg\nA " + DRAWINGS + "/gnome.svg\n", out.portable());
        assertEquals(1, drew.size());
        assertFalse(Files.exists(drawing("gnome.svg")));
    }

    @Test
    void downWhereKrokiIsNotUpStopsNothingAndSaysSo() {
        run("down");

        assertEquals(List.of(List.of(UP.split(" ")), List.of(NETWORKS.split(" "))), ran);
        assertEquals("", out.text());
        assertEquals(
                "archie: Kroki is not up. I can offer you my pencils, or should we use Kroki?"
                        + " archie diagrams up\n",
                err.portable());
    }

    @Test
    void downStopsTheContainersOfKrokiThatAreUpAndRemovesItsNetwork() {
        dockerPrints.put(UP, "archie-kroki-mermaid\narchie-kroki\n");
        dockerPrints.put(NETWORKS, "archie-kroki\n");

        run("down");

        assertEquals(
                List.of(
                        List.of(UP.split(" ")),
                        List.of("docker", "stop", "archie-kroki", "archie-kroki-mermaid"),
                        List.of(NETWORKS.split(" ")),
                        List.of("docker", "network", "rm", "archie-kroki")),
                ran);
        assertEquals("archie-kroki\narchie-kroki-mermaid\n", out.portable());
        assertEquals("", err.text());
    }

    @Test
    void statusHasNoLineForADrawingThatIsAsItsSource() throws IOException {
        source("flow.mmd", FLOW);
        run("generate");
        out.reset();

        run("status");

        assertEquals("", out.text());
    }

    @Test
    void statusNamesADrawingThatAnotherKrokiDrew() throws IOException {
        source("flow.mmd", FLOW);
        run("generate");
        out.reset();
        Files.writeString(
                folder.resolve("archie.yaml"),
                "diagrams:\n  image: yuzutech/kroki:9.9.9@sha256:" + "0".repeat(64) + "\n");

        run("status");

        assertEquals("M " + DRAWINGS + "/flow.svg\n", out.portable());
    }
}
