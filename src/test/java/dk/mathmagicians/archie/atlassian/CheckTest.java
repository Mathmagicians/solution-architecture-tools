package dk.mathmagicians.archie.atlassian;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dk.mathmagicians.archie.Printed;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

class CheckTest {

    private static final String HOST = "https://your-site.atlassian.net";

    private final Printed out = new Printed();
    private final List<String> asked = new ArrayList<>();

    /// A site that answers every read with the JSON, and takes nothing.
    private Site answering(String json) {
        return new Site() {
            @Override
            public JsonNode get(String path) {
                asked.add(path);
                return JSON.readTree(json);
            }

            @Override
            public JsonNode send(String method, String path, Object body) {
                throw new AssertionError("a check sends nothing");
            }

            @Override
            public JsonNode attach(
                    String path, String name, byte[] file, String type, String comment) {
                throw new AssertionError("a check attaches nothing");
            }
        };
    }

    @Test
    void confluenceAnswersWithThePageThePagesHangUnder() {
        Confluence.check(answering("{\"title\": \"The trench\"}"), HOST, "1000001", out.stream());

        assertEquals(List.of("/wiki/api/v2/pages/1000001"), asked);
        assertEquals(
                "Confluence answers at " + HOST + ": the pages hang under The trench\n",
                out.portable());
    }

    @Test
    void jiraAnswersWithTheIssueTypesOfTheProject() {
        Jira.check(
                answering("{\"issueTypes\": [{\"name\": \"Epic\"}, {\"name\": \"Story\"}]}"),
                HOST,
                "TRENCH",
                out.stream());

        assertEquals(List.of("/rest/api/2/project/TRENCH"), asked);
        assertEquals(
                "Jira answers at " + HOST + ": the project TRENCH has 2 issue types\n",
                out.portable());
    }
}
