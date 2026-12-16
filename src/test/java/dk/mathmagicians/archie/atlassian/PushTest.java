package dk.mathmagicians.archie.atlassian;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dk.mathmagicians.archie.Refused;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.JsonNode;

class PushTest {

    @TempDir Path pages;

    /// A site whose page has no attachment, and that takes nothing.
    private static Site takingNothing() {
        return new Site() {
            @Override
            public JsonNode get(String path) {
                return JSON.valueToTree(Map.of("results", List.of()));
            }

            @Override
            public JsonNode send(String method, String path, Object body) {
                throw new AssertionError("the page is not written");
            }

            @Override
            public JsonNode attach(
                    String path, String name, byte[] file, String type, String comment) {
                throw new AssertionError("nothing is attached");
            }
        };
    }

    @Test
    void aDrawingWithoutAFileBesideThePageStopsThePushOfThatPage() {
        Path file = pages.resolve("trench.md");
        Push push = new Push(takingNothing(), "mirrored from pages", "the-macro-of-drawio");

        Refused refused =
                assertThrows(
                        Refused.class,
                        () ->
                                push.update(
                                        "1000001",
                                        "",
                                        "The trench",
                                        file,
                                        "@@DRAWIO@@\tThe ladder-17.drawio\n",
                                        List.of(),
                                        3));

        assertEquals(
                file + ": the drawing The ladder-17.drawio has no file beside the page",
                refused.getMessage());
    }
}
