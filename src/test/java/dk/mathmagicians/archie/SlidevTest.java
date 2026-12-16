package dk.mathmagicians.archie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/// `archie slidev`, with Docker faked: the deck Slidev gets, and the commands Docker is given.
class SlidevTest {

    private static final String SETTINGS = "archie.yaml";

    /// where an exported deck lands: generated, and committed with the repository
    private static final String EXPORTS = "docs/generated/slides";

    /// where the decks are when no setting names their folder: with the documentation
    private static final String DECKS = "docs/slides";

    private static final String DOCKERFILE = DECKS + "/Dockerfile";
    private static final String DOCKERFILE_OF_ITS_OWN =
            "slidev:\n  dockerfile: " + DOCKERFILE + "\n";

    /// the deck the tests play, and what Slidev gets for it: its nugget in place
    private static final String JOURNEY = DECKS + "/journey.md";

    private static final String WRITTEN = "build/slides/decks/journey.md";
    private static final String WITH_ITS_NUGGET = "# The journey\n\nWe dig upwards.\n";

    /// The commands Docker is given, with the folder of the repository as `~`.
    private static final String IMAGE_BUILT =
            "docker build -q -t archie-slidev -f ~/" + DOCKERFILE + " ~/" + DECKS;

    private static final String MOUNTS =
            " -v ~/build/slides/decks:/slides -v /slides/node_modules -v ~/"
                    + DOCKERFILE
                    + ":/slides/Dockerfile:ro";
    private static final String PLAYED_ONCE = "docker run --rm" + MOUNTS;
    private static final String UP = "journey\thttp://localhost:3333\n";

    @TempDir Path folder;

    private final Printed out = new Printed();
    private final List<String> commands = new ArrayList<>();

    /// what the person names in their environment
    private final Map<String, String> named = new HashMap<>();

    /// what `docker ps` answers: the containers that are up
    private String up = "";

    @BeforeEach
    void aRepositoryWithTwoDecksARecordAndItsOwnDockerfile() throws IOException {
        Files.writeString(folder.resolve(SETTINGS), DOCKERFILE_OF_ITS_OWN);
        Files.createDirectories(folder.resolve(DECKS));
        Files.writeString(folder.resolve(DOCKERFILE), "FROM scratch\n");
        Files.writeString(
                folder.resolve(JOURNEY),
                "# The journey\n\n<!-- nugget: record.md#the-decision -->\n");
        Files.writeString(folder.resolve(DECKS + "/guide.md"), "# The guide\n");
        Files.writeString(
                folder.resolve("record.md"),
                "<!-- nugget: the-decision -->\nWe dig upwards.\n<!-- /nugget -->\n");
    }

    private Slidev.Docker.Answer docker(List<String> command) {
        commands.add(
                String.join(" ", command)
                        .replace(folder.toAbsolutePath().toString(), "~")
                        .replace('\\', '/'));
        return new Slidev.Docker.Answer(0, command.get(1).equals("ps") ? up : "");
    }

    /// The person who plays the decks, with no file of their own: what they name is `named`.
    private Account account() {
        return new Account(folder, folder.resolve("home"), named::get);
    }

    private void run(String base, String... words) {
        Slidev.run(folder, account(), out.stream(), this::docker, base, List.of(words));
    }

    private String printed() {
        return out.portable();
    }

    @Test
    void buildWritesTheDeckWithItsNuggetsInPlaceAndLeavesTheSourceAsItIs() throws IOException {
        run("/tool/", "build", "journey");

        assertEquals(WITH_ITS_NUGGET, Files.readString(folder.resolve(WRITTEN)));
        assertTrue(Files.readString(folder.resolve(JOURNEY)).contains("nugget:"));
    }

    @Test
    void buildBuildsTheImageOfTheDockerfileThenTheDeckAsASiteUnderTheBaseAndItsName() {
        run("/tool/", "build", "journey");

        assertEquals(
                List.of(
                        IMAGE_BUILT,
                        PLAYED_ONCE
                                + " -v ~/build/site:/site archie-slidev build journey.md"
                                + " --base /tool/journey/ --out /site/journey"),
                commands);
        assertEquals("build/site/journey\n", printed());
    }

    @Test
    void theImageTakesItsBaseFromTheMirrorThePersonNamesForTheRegistryOfMicrosoft() {
        named.put("MCR", "mirror.example/microsoft/");

        run("/tool/", "build", "journey");

        assertEquals(
                "docker build -q -t archie-slidev --build-arg MCR=mirror.example/microsoft/ -f ~/"
                        + DOCKERFILE
                        + " ~/"
                        + DECKS,
                commands.get(0));
    }

    @Test
    void buildWithoutADeckBuildsEveryDeckAndWithoutABaseUnderTheRootOfAHost() {
        run(null, "build");

        assertEquals("build/site/guide\nbuild/site/journey\n", printed());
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
                        IMAGE_BUILT,
                        "docker ps --filter name=archie-slidev- --format {{.Names}}",
                        "docker run -d --rm --name archie-slidev-journey"
                                + " -p 127.0.0.1:3333:3333"
                                + MOUNTS
                                + " archie-slidev journey.md --remote --port=3333"),
                commands);
        assertEquals(UP, printed());
    }

    @Test
    void theSettingNamesTheOnePortEveryDeckPlaysOn() throws IOException {
        Files.writeString(folder.resolve(SETTINGS), DOCKERFILE_OF_ITS_OWN + "  port: 4000\n");

        run(null, "up", "journey");

        String started = commands.get(commands.size() - 1);
        assertTrue(started.contains(" -p 127.0.0.1:4000:4000 "), started);
        assertTrue(started.endsWith(" --port=4000"), started);
        assertEquals("journey\thttp://localhost:4000\n", printed());

        out.reset();
        up = "archie-slidev-guide\n";
        run(null, "check");
        assertEquals("guide\thttp://localhost:4000\n", printed());
    }

    @Test
    void upStopsTheDeckThatPlaysBeforeItStartsAnother() {
        up = "archie-slidev-guide\n";

        run(null, "up", "journey");

        int stopped = commands.indexOf("docker stop archie-slidev-guide");
        assertTrue(stopped >= 0, commands.toString());
        assertTrue(commands.get(stopped + 1).startsWith("docker run -d "), commands.toString());
    }

    @Test
    void upWithoutADeckPlaysTheDeckThatWasChangedLast() throws IOException {
        Files.setLastModifiedTime(folder.resolve(JOURNEY), FileTime.fromMillis(1_000));
        Files.setLastModifiedTime(folder.resolve(DECKS + "/guide.md"), FileTime.fromMillis(2_000));

        run(null, "up");

        assertEquals("guide\thttp://localhost:3333\n", printed());
    }

    @ParameterizedTest
    @ValueSource(strings = {"hat", "0", "65536", "-1", "3030.5"})
    void aPortThatIsNoneIsRefusedWithTheNameOfTheSetting(String port) throws IOException {
        Files.writeString(
                folder.resolve(SETTINGS), DOCKERFILE_OF_ITS_OWN + "  port: " + port + "\n");

        Refused refused = assertThrows(Refused.class, () -> run(null, "check"));

        assertEquals(
                "archie.yaml: slidev.port: " + port + " is no port, a number from 1 to 65535",
                refused.getMessage());
    }

    @Test
    void upOfADeckThatIsUpWritesItAgainAndStartsNoSecondOne() throws IOException {
        up = "archie-slidev-journey\n";
        Files.createDirectories(folder.resolve(WRITTEN).getParent());
        Files.writeString(folder.resolve(WRITTEN), "stale\n");

        run(null, "up", "journey");

        assertFalse(commands.stream().anyMatch(command -> command.startsWith("docker run")));
        assertEquals(WITH_ITS_NUGGET, Files.readString(folder.resolve(WRITTEN)));
        assertEquals(UP, printed());
    }

    @Test
    void checkPrintsALinePerDeckThatIsUpOrThatNoneIsAndIsNeverRed() {
        run(null, "check");
        assertEquals("no deck is up: archie slidev up <deck>\n", printed());

        out.reset();
        up = "archie-slidev-guide\narchie-slidev-journey\n";
        run(null, "check");
        assertEquals("guide\thttp://localhost:3333\n" + UP, printed());
    }

    @Test
    void listPrintsTheDecksByNameALineEachWithItsTitleAndAsksDockerNothing() throws IOException {
        Files.writeString(
                folder.resolve(DECKS + "/guide.md"),
                "---\ntheme: default\ntitle: \"archie, the user guide\"\n---\n\n# archie\n");

        run(null, "list");

        assertEquals("guide\tarchie, the user guide\njourney\tThe journey\n", printed());
        assertEquals(List.of(), commands);
    }

    @Test
    void listInAFolderWithoutDecksSaysSoAndIsNotRed() throws IOException {
        Files.delete(folder.resolve(JOURNEY));
        Files.delete(folder.resolve(DECKS + "/guide.md"));

        run(null, "list");

        assertEquals("no deck in " + DECKS + ": a .md file is one\n", printed());
    }

    @Test
    void upWithoutADeckInAFolderWithoutDecksSaysSoAndIsNotRed() throws IOException {
        Files.delete(folder.resolve(JOURNEY));
        Files.delete(folder.resolve(DECKS + "/guide.md"));

        run(null, "up");

        assertEquals("no deck in " + DECKS + ": a .md file is one\n", printed());
        assertEquals(List.of(), commands);
    }

    @Test
    void downStopsTheDecksThatAreUp() {
        up = "archie-slidev-journey\n";

        run(null, "down");

        assertEquals("docker stop archie-slidev-journey", commands.get(commands.size() - 1));
        assertEquals("journey\n", printed());
    }

    @Test
    void exportWritesADeckAsAPdfAndAsAPowerPointWithEditableText() {
        run(null, "export", "journey");

        String run = PLAYED_ONCE + " -v ~/" + EXPORTS + ":/pdf archie-slidev";
        assertEquals(
                List.of(
                        IMAGE_BUILT,
                        run
                                + " export journey.md --wait 3000 --timeout 120000"
                                + " --output /pdf/journey.pdf",
                        run
                                + " export journey.md --format pptx-editable --wait 3000"
                                + " --timeout 120000 --output /pdf/journey.pptx"),
                commands);
        assertEquals(EXPORTS + "/journey.pdf\n" + EXPORTS + "/journey.pptx\n", printed());
    }

    @Test
    void aDeckTheFolderHasNotIsRefusedWithTheOnesItHas() {
        Refused refused = assertThrows(Refused.class, () -> run(null, "up", "nowhere"));

        assertEquals(
                "no deck nowhere in " + DECKS + "; it has: guide, journey", refused.getMessage());
    }

    @Test
    void aCommandDockerEndsRedIsRefusedWithWhatWasRun() {
        Refused refused =
                assertThrows(
                        Refused.class,
                        () ->
                                Slidev.run(
                                        folder,
                                        account(),
                                        out.stream(),
                                        command -> new Slidev.Docker.Answer(1, ""),
                                        null,
                                        List.of("build")));

        assertTrue(refused.getMessage().startsWith("docker build "), refused.getMessage());
    }

    @Test
    void withoutADockerfileOfYourOwnTheRefusalNamesTheSetting() throws IOException {
        Files.delete(folder.resolve(SETTINGS));

        Refused refused = assertThrows(Refused.class, () -> run(null, "build"));

        assertTrue(refused.getMessage().contains("slidev.dockerfile"), refused.getMessage());
    }
}
