package dk.mathmagicians.archie.atlassian;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dk.mathmagicians.archie.Printed;
import dk.mathmagicians.archie.Refused;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.JsonNode;

class PlanTest {

    private static final String ROOT = "1000001";
    private static final String PAGE = "/wiki/api/v2/pages/" + ROOT;
    private static final String UPDATED = "<p>Updated: 01-12-2026</p>";
    private static final String HEADING = "<h2 local-id=\"h1\">Why</h2>";
    private static final String UP = "<p local-id=\"a1\">Up.</p>";
    private static final String HAT =
            "<p><ac:image ac:alt=\"A hat\"><ri:attachment ri:filename=\"hat.png\"/></ac:image></p>";

    @TempDir Path pages;

    private final Printed out = new Printed();
    private final Map<String, Object> answers = new HashMap<>();
    private final List<String> written = new ArrayList<>();
    private final List<String> attached = new ArrayList<>();

    /// The site of one page, the root, pushed before at version 3 with another hash, and holding
    /// the storage format; what is sent to the page, and the name of what is attached, is kept.
    private Site holding(String storage) {
        answers.put(
                PAGE,
                Map.of("spaceId", "S", "title", "The trench", "version", Map.of("number", "3")));
        answers.put(
                PAGE + "/properties?key=" + Plan.HASH,
                Map.of("results", List.of(Map.of("id", "p1", "value", "of an older file"))));
        answers.put(
                PAGE + "/properties?key=" + Plan.WRITTEN,
                Map.of("results", List.of(Map.of("id", "p2", "value", "3"))));
        answers.put(
                "/wiki/rest/api/content/" + ROOT + "/state",
                Map.of("contentState", Map.of("name", "Draft")));
        answers.put(
                PAGE + "?body-format=storage",
                Map.of("body", Map.of("storage", Map.of("value", storage))));
        return new Site() {
            @Override
            public JsonNode get(String path) {
                return JSON.valueToTree(answers.getOrDefault(path, Map.of("results", List.of())));
            }

            @Override
            public JsonNode send(String method, String path, Object body) {
                if (path.equals(PAGE)) {
                    written.add(Site.text(JSON.valueToTree(body).path("body").path("value")));
                }
                return JSON.valueToTree(Map.of());
            }

            @Override
            public JsonNode attach(
                    String path, String name, byte[] file, String type, String comment) {
                attached.add(name);
                return JSON.valueToTree(Map.of());
            }
        };
    }

    private Plan planOf(String markdown, Site site, Push push) throws IOException {
        Files.writeString(pages.resolve("trench.md"), "# The trench\n\n" + markdown);
        Storage storage = new Storage(pages, pages.resolve("people.tsv"), "", null, Map.of());
        return new Plan(site, storage, pages, ROOT, "Draft", out.stream(), push, false);
    }

    @Test
    void aPageThatSaysWhatItsFileSaysHasNoLineThoughItsHashIsOfAnOlderFile() throws IOException {
        planOf("## Why\n\nUp.\n", holding(UPDATED + HEADING + UP), null).print(null);

        assertEquals("nothing to push, the pages are as the files\n", out.portable());
    }

    @Test
    void aPushOfAPageThatSaysWhatItsFileSaysWritesNoVersionOfIt() throws IOException {
        Site site = holding(UPDATED + HEADING + UP);

        planOf("## Why\n\nUp.\n", site, new Push(site, "mirrored from pages", "")).print(null);

        assertEquals(List.of(), written);
    }

    @Test
    void aPushWritesTheLineThatChangedAndLeavesTheRestAsConfluenceHoldsIt() throws IOException {
        Site site = holding(UPDATED + HEADING + UP + "<p local-id=\"b2\">Down.</p>");

        planOf("## Why\n\nUp.\n\nSideways.\n", site, new Push(site, "mirrored from pages", ""))
                .print(null);

        assertEquals("M The trench\n", out.portable());
        assertEquals(1, written.size());
        assertTrue(written.get(0).contains(UP + "\n<p>Sideways.</p>\n"), written.get(0));
        assertFalse(written.get(0).contains("Down."), written.get(0));
    }

    /// The hat beside the page, and the page holding an attachment of its name with that comment.
    private Site holdingTheHat(String storage, String comment) throws IOException {
        Files.write(pages.resolve("hat.png"), new byte[] {1, 2, 3});
        answers.put(
                PAGE + "/attachments?limit=250",
                Map.of("results", List.of(Map.of("title", "hat.png", "comment", comment))));
        return holding(storage);
    }

    private String sumOfTheHat() {
        return String.valueOf(Checksum.of(new byte[] {1, 2, 3}));
    }

    @Test
    void anImageThePageHoldsAsItsFileIsIsNotAttachedAgainWhereALineOfThePageChanges()
            throws IOException {
        Site site = holdingTheHat(UPDATED + "<p local-id=\"a1\">Down.</p>" + HAT, sumOfTheHat());

        planOf("Up.\n\n![A hat](hat.png)\n", site, new Push(site, "mirrored from pages", ""))
                .print(null);

        assertEquals("M The trench\n", out.portable());
        assertEquals(List.of(), attached);
    }

    @Test
    void anImageWhoseFileChangedIsAttachedAndThePageThatSaysTheSameGetsNoVersion()
            throws IOException {
        Site site = holdingTheHat(UPDATED + UP + HAT, "of an older file");

        planOf("Up.\n\n![A hat](hat.png)\n", site, new Push(site, "mirrored from pages", ""))
                .print(null);

        assertEquals("M The trench\n+ The trench: hat.png\n", out.portable());
        assertEquals(List.of("hat.png"), attached);
        assertEquals(List.of(), written);
    }

    @Test
    void aDrawingThatIsNeitherOnThePageNorBesideItStopsThePlanBeforeAPageIsWritten()
            throws IOException {
        Plan plan =
                planOf("Up.\n\n```drawio The ladder-17.drawio\n```\n", holding(UPDATED + UP), null);

        Refused refused = assertThrows(Refused.class, () -> plan.print(null));

        assertTrue(
                refused.getMessage()
                        .endsWith(": the drawing The ladder-17.drawio has no file beside the page"),
                refused.getMessage());
        assertEquals(List.of(), written);
    }
}
