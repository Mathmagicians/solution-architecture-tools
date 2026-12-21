package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.Refused;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import tools.jackson.databind.JsonNode;

/// A site a test stands in for. It answers with what the test gave a path, as `JsonFixtures` builds
/// it, and keeps what it was asked, sent, and given as an attachment, in the order they came. A
/// path the test gave no answer is empty, `{}`, as a list of a site with nothing in it.
final class StandInSite implements Site {

    /// what a call that sends no JSON is kept as, beside `POST` and `PUT` of the site
    static final String GET = "GET";

    static final String ATTACH = "ATTACH";

    private static final String CALL = "%s %s";
    private static final String NOT_THERE = "%s %s failed, 404: the stand-in refuses it";

    /// What the site was sent: the method, the path, and the body as the JSON that goes out.
    record Sent(String method, String path, JsonNode body) {}

    /// A file the site was given as an attachment, with its text.
    record Attached(String path, String name, String file, String type, String comment) {}

    private final Map<String, Deque<JsonNode>> answers = new HashMap<>();
    private final Set<String> refused = new HashSet<>();

    final List<String> asked = new ArrayList<>();
    final List<Sent> sent = new ArrayList<>();
    final List<Attached> attached = new ArrayList<>();

    /// every call in the order it came, as `call` writes it: a read, a send, an attachment
    final List<String> calls = new ArrayList<>();

    /// A call as a list of calls names it: the method and the path.
    static String call(String method, String path) {
        return CALL.formatted(method, path);
    }

    /// A read of the path is answered. Of several answers, each read takes the next, and the last
    /// one stays.
    StandInSite answers(String path, Object... answers) {
        return answersTo(GET, path, answers);
    }

    /// What is sent to the path with the method is answered.
    StandInSite answersTo(String method, String path, Object... given) {
        Deque<JsonNode> inTurn = new ArrayDeque<>();
        for (Object answer : given) {
            inTurn.add(JsonFixtures.node(answer));
        }
        answers.put(call(method, path), inTurn);
        return this;
    }

    /// An attachment put to the path is answered.
    StandInSite answersAnAttachment(String path, Object answer) {
        return answersTo(ATTACH, path, answer);
    }

    /// The site refuses the path, as it does one it does not hold and one the token may not ask.
    StandInSite refuses(String method, String path) {
        refused.add(call(method, path));
        return this;
    }

    /// What a test expects the site to be sent.
    static Sent sent(String method, String path, Object body) {
        return new Sent(method, path, JsonFixtures.node(body));
    }

    /// What the site was sent, a call each.
    List<String> sentTo() {
        return sent.stream().map(one -> call(one.method(), one.path())).toList();
    }

    @Override
    public JsonNode get(String path) {
        asked.add(path);
        return answer(GET, path);
    }

    @Override
    public JsonNode send(String method, String path, Object body) {
        sent.add(sent(method, path, body));
        return answer(method, path);
    }

    @Override
    public JsonNode attach(String path, String name, byte[] file, String type, String comment) {
        attached.add(
                new Attached(path, name, new String(file, StandardCharsets.UTF_8), type, comment));
        return answer(ATTACH, path);
    }

    private JsonNode answer(String method, String path) {
        String call = call(method, path);
        calls.add(call);
        if (refused.contains(call)) {
            throw new Refused(NOT_THERE, method, path);
        }
        Deque<JsonNode> given = answers.get(call);
        if (given == null) {
            return JsonFixtures.node(Map.of());
        }
        return given.size() > 1 ? given.remove() : given.peek().deepCopy();
    }
}
