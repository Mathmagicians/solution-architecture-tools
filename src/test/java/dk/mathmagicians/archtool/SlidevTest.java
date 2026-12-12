package dk.mathmagicians.archtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/// `arch-tool slidev`, with Docker faked: the deck Slidev gets, and the commands Docker is given.
class SlidevTest {

    @TempDir Path folder;

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final List<String> commands = new ArrayList<>();

    /// what `docker ps` answers: the containers that are up
    private String up = "";

    @BeforeEach
    void aRepositoryWithTwoDecksARecordAndItsOwnDockerfile() throws IOException {
        Files.writeString(
                folder.resolve("arch-tool.yaml"), "slidev:\n  dockerfile: slides/Dockerfile\n");
        Files.createDirectories(folder.resolve("slides"));
        Files.writeString(folder.resolve("slides/Dockerfile"), "FROM scratch\n");
        Files.writeString(
                folder.resolve("slides/journey.md"),
                "# The journey\n\n<!-- nugget: record.md#the-decision -->\n");
        Files.writeString(folder.resolve("slides/guide.md"), "# The guide\n");
        Files.writeString(
                folder.resolve("record.md"),
                "<!-- nugget: the-decision -->\nWe dig upwards.\n<!-- /nugget -->\n");
    }

    private Slidev.Docker.Answer docker(List<String> command) {
        commands.add(String.join(" ", command).replace(folder.toAbsolutePath().toString(), "~"));
        return new Slidev.Docker.Answer(0, command.get(1).equals("ps") ? up : "");
    }

    private void run(String base, String... words) {
        Slidev.run(
                folder,
                new PrintStream(out, true, StandardCharsets.UTF_8),
                this::docker,
                base,
                List.of(words));
    }

    private String printed() {
        return out.toString(StandardCharsets.UTF_8);
    }

    private static final String MOUNTS =
            " -v ~/slides:/slides -v /slides/node_modules"
                    + " -v ~/build/slides/decks/journey.md:/slides/journey.md:ro";

    @Test
    void buildWritesTheDeckWithItsNuggetsInPlaceAndLeavesTheSourceAsItIs() throws IOException {
        run("/tool/", "build", "journey");

        assertEquals(
                "# The journey\n\nWe dig upwards.\n",
                Files.readString(folder.resolve("build/slides/decks/journey.md")));
        assertTrue(Files.readString(folder.resolve("slides/journey.md")).contains("nugget:"));
    }

    @Test
    void buildBuildsTheImageOfTheDockerfileThenTheDeckAsASiteUnderTheBaseAndItsName() {
        run("/tool/", "build", "journey");

        assertEquals(
                List.of(
                        "docker build -q -t arch-tool-slidev -f ~/slides/Dockerfile ~/slides",
                        "docker run --rm"
                                + MOUNTS
                                + " -v ~/build/site:/site arch-tool-slidev build journey.md"
                                + " --base /tool/journey/ --out /site/journey"),
                commands);
        assertEquals("build/site/journey\n", printed().replace('\\', '/'));
    }

    @Test
    void buildWithoutADeckBuildsEveryDeckAndWithoutABaseUnderTheRootOfAHost() {
        run(null, "build");

        assertEquals("build/site/guide\nbuild/site/journey\n", printed().replace('\\', '/'));
        assertTrue(commands.get(1).endsWith("--base /guide/ --out /site/guide"), commands.get(1));
    }

    @Test
    void aBaseIsServedWithASlashAtBothEnds() {
        run("tool", "build", "journey");

        assertTrue(commands.get(1).contains("--base /tool/journey/ "), commands.get(1));
    }

    @Test
    void upStartsTheDeckOnItsPortAndPrintsItsAddress() {
        run(null, "up", "journey");

        assertEquals(
                List.of(
                        "docker build -q -t arch-tool-slidev -f ~/slides/Dockerfile ~/slides",
                        "docker ps --filter name=arch-tool-slidev- --format {{.Names}}",
                        "docker run -d --rm --name arch-tool-slidev-journey"
                                + " -p 127.0.0.1:3031:3031"
                                + MOUNTS
                                + " arch-tool-slidev journey.md --remote --port=3031"),
                commands);
        assertEquals("journey\thttp://localhost:3031\n", printed());
    }

    @Test
    void upOfADeckThatIsUpWritesItAgainAndStartsNoSecondOne() throws IOException {
        up = "arch-tool-slidev-journey\n";
        Files.createDirectories(folder.resolve("build/slides/decks"));
        Files.writeString(folder.resolve("build/slides/decks/journey.md"), "stale\n");

        run(null, "up", "journey");

        assertFalse(commands.stream().anyMatch(command -> command.startsWith("docker run")));
        assertEquals(
                "# The journey\n\nWe dig upwards.\n",
                Files.readString(folder.resolve("build/slides/decks/journey.md")));
        assertEquals("journey\thttp://localhost:3031\n", printed());
    }

    @Test
    void checkPrintsALinePerDeckThatIsUpOrThatNoneIsAndIsNeverRed() {
        run(null, "check");
        assertEquals("no deck is up: arch-tool slidev up <deck>\n", printed());

        out.reset();
        up = "arch-tool-slidev-guide\narch-tool-slidev-journey\n";
        run(null, "check");
        assertEquals("guide\thttp://localhost:3030\njourney\thttp://localhost:3031\n", printed());
    }

    @Test
    void downStopsTheDecksThatAreUp() {
        up = "arch-tool-slidev-journey\n";

        run(null, "down");

        assertEquals("docker stop arch-tool-slidev-journey", commands.get(commands.size() - 1));
        assertEquals("journey\n", printed());
    }

    @Test
    void exportWritesADeckAsAPdfAndAsAPowerPointWithEditableText() {
        run(null, "export", "journey");

        String run = "docker run --rm" + MOUNTS + " -v ~/build/slides/export:/pdf arch-tool-slidev";
        assertEquals(
                List.of(
                        "docker build -q -t arch-tool-slidev -f ~/slides/Dockerfile ~/slides",
                        run
                                + " export journey.md --wait 3000 --timeout 120000"
                                + " --output /pdf/journey.pdf",
                        run
                                + " export journey.md --format pptx-editable --wait 3000"
                                + " --timeout 120000 --output /pdf/journey.pptx"),
                commands);
        assertEquals(
                "build/slides/export/journey.pdf\nbuild/slides/export/journey.pptx\n",
                printed().replace('\\', '/'));
    }

    @Test
    void aDeckTheFolderHasNotIsRefusedWithTheOnesItHas() {
        Refused refused = assertThrows(Refused.class, () -> run(null, "up", "nowhere"));

        assertEquals("no deck nowhere in slides; it has: guide, journey", refused.getMessage());
    }

    @Test
    void aCommandDockerEndsRedIsRefusedWithWhatWasRun() {
        Refused refused =
                assertThrows(
                        Refused.class,
                        () ->
                                Slidev.run(
                                        folder,
                                        new PrintStream(out, true, StandardCharsets.UTF_8),
                                        command -> new Slidev.Docker.Answer(1, ""),
                                        null,
                                        List.of("build")));

        assertTrue(refused.getMessage().startsWith("docker build "), refused.getMessage());
    }

    @Test
    void withoutADockerfileOfYourOwnTheRefusalNamesTheSetting() throws IOException {
        Files.delete(folder.resolve("arch-tool.yaml"));

        Refused refused = assertThrows(Refused.class, () -> run(null, "build"));

        assertTrue(refused.getMessage().contains("slidev.dockerfile"), refused.getMessage());
    }
}
