package dk.mathmagicians.archie.atlassian;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import tools.jackson.databind.JsonNode;

class PullTest {

    private static final String NODE =
            "<ac:adf-node type=\"extension\"><ac:adf-attribute key=\"parameters\">"
                    + "<ac:adf-parameter key=\"guest-params\"><ac:adf-parameter"
                    + " key=\"diagram-name\">%1$s</ac:adf-parameter></ac:adf-parameter>"
                    + "</ac:adf-attribute></ac:adf-node>";
    private static final String DRAWING =
            "<ac:adf-extension>"
                    + NODE
                    + "<ac:adf-fallback>"
                    + NODE
                    + "</ac:adf-fallback>"
                    + "</ac:adf-extension>";

    @TempDir Path pages;

    /// A site whose page is the storage format, and that takes nothing.
    private static Site holding(String storage) {
        return new Site() {
            @Override
            public JsonNode get(String path) {
                return JSON.valueToTree(
                        Map.of(
                                "title",
                                "The trench",
                                "body",
                                Map.of("storage", Map.of("value", storage))));
            }

            @Override
            public JsonNode send(String method, String path, Object body) {
                throw new AssertionError("a pull sends nothing");
            }

            @Override
            public JsonNode attach(
                    String path, String name, byte[] file, String type, String comment) {
                throw new AssertionError("a pull attaches nothing");
            }
        };
    }

    static Stream<Arguments> aDrawingOfThePageAndItsFence() {
        return Stream.of(
                Arguments.of(
                        "a drawing the file has no Mermaid of is the fence of draw.io, by its name",
                        "Up.\n",
                        "The ladder-17.drawio",
                        "```drawio The ladder-17.drawio\n```\n"),
                Arguments.of(
                        "a drawing the file has the Mermaid of keeps its fence and its text",
                        "```mermaid ladder.drawio\nflowchart TB\n```\n",
                        "ladder.drawio",
                        "```mermaid ladder.drawio\nflowchart TB\n```\n"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("aDrawingOfThePageAndItsFence")
    void aDrawingIsPulledAsTheFenceThatNamesIt(
            String rule, String written, String drawing, String fence) throws IOException {
        Path file = pages.resolve("trench.md");
        Files.writeString(file, "# The trench\n\n" + written);
        Pull pull =
                new Pull(
                        holding(DRAWING.formatted(drawing)),
                        pages.resolve("people.tsv"),
                        "https://trench.example",
                        Map.of());

        assertEquals("# The trench\n\n" + fence, pull.markdown("1000001", file));
    }
}
