package dk.mathmagicians.archie.atlassian;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import tools.jackson.databind.JsonNode;

/// The JSON a site answers with and is sent, built from its keys and values.
final class JsonFixtures {

    private JsonFixtures() {}

    /// An object: a key and its value, and the next key. A value is null where a site says so.
    static Map<String, Object> object(Object... keysAndValues) {
        Map<String, Object> object = new LinkedHashMap<>();
        for (int at = 0; at < keysAndValues.length; at += 2) {
            object.put((String) keysAndValues[at], keysAndValues[at + 1]);
        }
        return object;
    }

    /// The list a site answers with, under `results`.
    static Map<String, Object> results(Object... found) {
        return object(InConfluence.Field.RESULTS, List.of(found));
    }

    /// What Jira names: a type, a status, a priority.
    static Map<String, Object> named(String name) {
        return object(Issues.Field.NAME, name);
    }

    /// What Jira knows by its key: an issue, a project.
    static Map<String, Object> keyed(String key) {
        return object(Issues.Field.KEY, key);
    }

    /// A version, as a page and a property carry it.
    static Map<String, Object> numbered(int number) {
        return object(InConfluence.Field.NUMBER, number);
    }

    /// The value as the text of the JSON a site answers with.
    static String json(Object value) {
        return Site.JSON.writeValueAsString(value);
    }

    /// The value as the JSON a site reads: a number is the number that goes out.
    static JsonNode node(Object value) {
        return Site.JSON.readTree(json(value));
    }
}
