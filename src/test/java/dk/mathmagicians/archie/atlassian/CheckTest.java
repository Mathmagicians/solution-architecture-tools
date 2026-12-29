package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.Gnomes.PROJECT;
import static dk.mathmagicians.archie.atlassian.FileFixtures.printed;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.json;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.named;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.object;
import static dk.mathmagicians.archie.atlassian.Trench.EPIC;
import static dk.mathmagicians.archie.atlassian.Trench.ROOT;
import static dk.mathmagicians.archie.atlassian.Trench.SITE;
import static dk.mathmagicians.archie.atlassian.Trench.STORY;
import static dk.mathmagicians.archie.atlassian.Trench.TRENCH;
import static org.junit.jupiter.api.Assertions.assertEquals;

import dk.mathmagicians.archie.Printed;
import dk.mathmagicians.archie.atlassian.Issues.Field;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

class CheckTest {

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
        Confluence.check(
                answering(json(object(InConfluence.Field.TITLE, TRENCH.title()))),
                SITE,
                ROOT,
                out.stream());

        assertEquals(List.of(Plan.PAGE.formatted(ROOT)), asked);
        assertEquals(printed(Confluence.ANSWERS.formatted(SITE, TRENCH.title())), out.portable());
    }

    @Test
    void jiraAnswersWithTheIssueTypesOfTheProject() {
        List<Object> types = List.of(named(EPIC), named(STORY));

        Jira.check(answering(json(object(Field.TYPES, types))), SITE, PROJECT, out.stream());

        assertEquals(List.of(Issues.PROJECT.formatted(PROJECT)), asked);
        assertEquals(printed(Jira.ANSWERS.formatted(SITE, PROJECT, types.size())), out.portable());
    }
}
