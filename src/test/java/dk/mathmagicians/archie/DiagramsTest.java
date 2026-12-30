package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.AdrFixtures.typed;
import static dk.mathmagicians.archie.CommandFixtures.lines;
import static dk.mathmagicians.archie.CommandFixtures.said;
import static dk.mathmagicians.archie.CommandFixtures.words;
import static dk.mathmagicians.archie.DiagramsFixtures.ANOTHER_KROKI;
import static dk.mathmagicians.archie.DiagramsFixtures.ANOTHER_SOURCE;
import static dk.mathmagicians.archie.DiagramsFixtures.A_SOURCE;
import static dk.mathmagicians.archie.DiagramsFixtures.DRAWN;
import static dk.mathmagicians.archie.DiagramsFixtures.FLOW;
import static dk.mathmagicians.archie.DiagramsFixtures.GNOME;
import static dk.mathmagicians.archie.DiagramsFixtures.KROKI;
import static dk.mathmagicians.archie.DiagramsFixtures.MARK;
import static dk.mathmagicians.archie.DiagramsFixtures.MARK_WITH_A_STYLE;
import static dk.mathmagicians.archie.DiagramsFixtures.MERMAID;
import static dk.mathmagicians.archie.DiagramsFixtures.NETWORKS;
import static dk.mathmagicians.archie.DiagramsFixtures.NETWORK_REMOVED;
import static dk.mathmagicians.archie.DiagramsFixtures.NOT_DRAWN;
import static dk.mathmagicians.archie.DiagramsFixtures.PAPER;
import static dk.mathmagicians.archie.DiagramsFixtures.PORT;
import static dk.mathmagicians.archie.DiagramsFixtures.RUN;
import static dk.mathmagicians.archie.DiagramsFixtures.SERIF;
import static dk.mathmagicians.archie.DiagramsFixtures.SOURCES;
import static dk.mathmagicians.archie.DiagramsFixtures.STAR;
import static dk.mathmagicians.archie.DiagramsFixtures.STOPPED;
import static dk.mathmagicians.archie.DiagramsFixtures.SVG;
import static dk.mathmagicians.archie.DiagramsFixtures.UP;
import static dk.mathmagicians.archie.DiagramsFixtures.changed;
import static dk.mathmagicians.archie.DiagramsFixtures.notDrawnYet;
import static dk.mathmagicians.archie.DiagramsFixtures.styled;
import static dk.mathmagicians.archie.SettingsFixtures.settings;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dk.mathmagicians.archie.atlassian.FileFixtures;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DiagramsTest {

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

    private final Diagrams.Kroki kroki =
            new Diagrams.Kroki() {
                @Override
                public boolean answers() {
                    return krokiAnswers;
                }

                @Override
                public Slidev.Docker.Answer drawn(String language, Path diagram) {
                    drew.add(diagram);
                    return new Slidev.Docker.Answer(HttpURLConnection.HTTP_OK, SVG);
                }
            };

    private void run(String word) {
        Diagrams.run(
                folder,
                out.stream(),
                err.stream(),
                command -> {
                    ran.add(command);
                    krokiAnswers |= dockerStartsKroki && command.contains(RUN);
                    return new Slidev.Docker.Answer(
                            0, dockerPrints.getOrDefault(typed(command), ""));
                },
                port -> kroki,
                List.of(word));
    }

    private void source(String name, String text) throws IOException {
        Path source = folder.resolve(SOURCES).resolve(name);
        Files.createDirectories(source.getParent());
        Files.writeString(source, text);
    }

    /// The style of the repository, where its setting names it.
    private void style(String css) throws IOException {
        Path style = Diagrams.style(folder);
        Files.createDirectories(style.getParent());
        Files.writeString(style, css);
    }

    /// The command as Docker is given it, a word each.
    private static List<String> asked(String command) {
        return List.of(words(command));
    }

    @Test
    void generateDrawsASourceAsAnSvgThatCarriesTheMarkOfItsSourceOnItsLastLine()
            throws IOException {
        source(A_SOURCE, FLOW);

        run(Diagrams.GENERATE);

        assertEquals(lines(DRAWN), out.portable());
        List<String> drawn = Files.readAllLines(folder.resolve(DRAWN));
        assertEquals(SVG, drawn.get(0));
        assertTrue(drawn.get(drawn.size() - 1).matches(MARK), drawn.toString());
    }

    @Test
    void generateThatStartsKrokiPrintsTheDrawingsOnlyAndSaysOnStderrThatKrokiAnswers()
            throws IOException {
        source(A_SOURCE, FLOW);
        krokiAnswers = false;
        dockerStartsKroki = true;

        run(Diagrams.GENERATE);

        assertEquals(lines(DRAWN), out.portable());
        assertEquals(said(Diagrams.ANSWERS.formatted(PORT)), err.portable());
    }

    @Test
    void generateWritesTheStyleOfTheRepositoryIntoADrawingAndItsMarkNamesIt() throws IOException {
        source(A_SOURCE, FLOW);
        style(PAPER);

        run(Diagrams.GENERATE);

        List<String> drawn = Files.readAllLines(folder.resolve(DRAWN));
        assertEquals(styled(PAPER), FileFixtures.text(drawn.subList(0, drawn.size() - 1)));
        assertTrue(drawn.get(drawn.size() - 1).matches(MARK_WITH_A_STYLE), drawn.toString());
        // the style is no diagram
        assertEquals(1, drew.size());
    }

    @Test
    void statusNamesADrawingWhoseStyleChanged() throws IOException {
        source(A_SOURCE, FLOW);
        style(PAPER);
        run(Diagrams.GENERATE);
        out.reset();
        style(PAPER + SERIF);

        run(Diagrams.STATUS);

        assertEquals(lines(changed(DRAWN)), out.portable());
    }

    @Test
    void aSecondGenerateLeavesADrawingThatIsAsItsSourceAndAsksKrokiNothing() throws IOException {
        source(A_SOURCE, FLOW);
        run(Diagrams.GENERATE);
        out.reset();
        krokiAnswers = false;

        run(Diagrams.GENERATE);

        assertEquals("", out.text());
        assertEquals(1, drew.size());
        // Kroki is down, and is not started for a run that draws nothing
        assertEquals(List.of(), ran);
        assertEquals(said(Diagrams.AS_THEIR_SOURCES), err.portable());
    }

    @Test
    void generateDrawsAgainADrawingWhoseSourceChanged() throws IOException {
        source(A_SOURCE, FLOW);
        run(Diagrams.GENERATE);
        out.reset();
        source(A_SOURCE, FLOW + STAR);

        run(Diagrams.GENERATE);

        assertEquals(lines(DRAWN), out.portable());
        assertEquals(2, drew.size());
    }

    @Test
    void statusNamesADrawingWhoseSourceChangedAndOneThatIsNotDrawnAndWritesNothing()
            throws IOException {
        source(A_SOURCE, FLOW);
        run(Diagrams.GENERATE);
        out.reset();
        source(A_SOURCE, FLOW + STAR);
        source(ANOTHER_SOURCE, GNOME);

        run(Diagrams.STATUS);

        assertEquals(lines(changed(DRAWN), notDrawnYet(NOT_DRAWN)), out.portable());
        assertEquals(1, drew.size());
        assertFalse(Files.exists(folder.resolve(NOT_DRAWN)));
    }

    @Test
    void downWhereKrokiIsNotUpStopsNothingAndSaysSo() {
        run(Archie.DOWN);

        assertEquals(List.of(asked(UP), asked(NETWORKS)), ran);
        assertEquals("", out.text());
        assertEquals(said(Diagrams.NOTHING_UP), err.portable());
    }

    @Test
    void downStopsTheContainersOfKrokiThatAreUpAndRemovesItsNetwork() {
        dockerPrints.put(UP, lines(MERMAID, KROKI));
        dockerPrints.put(NETWORKS, lines(KROKI));

        run(Archie.DOWN);

        assertEquals(
                List.of(asked(UP), asked(STOPPED), asked(NETWORKS), asked(NETWORK_REMOVED)), ran);
        assertEquals(lines(KROKI, MERMAID), out.portable());
        assertEquals("", err.text());
    }

    @Test
    void statusHasNoLineForADrawingThatIsAsItsSource() throws IOException {
        source(A_SOURCE, FLOW);
        run(Diagrams.GENERATE);
        out.reset();

        run(Diagrams.STATUS);

        assertEquals("", out.text());
    }

    @Test
    void statusNamesADrawingThatAnotherKrokiDrew() throws IOException {
        source(A_SOURCE, FLOW);
        run(Diagrams.GENERATE);
        out.reset();
        settings().with(Diagrams.IMAGE, ANOTHER_KROKI).in(folder);

        run(Diagrams.STATUS);

        assertEquals(lines(changed(DRAWN)), out.portable());
    }
}
