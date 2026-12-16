package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.Refused;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import tools.jackson.databind.JsonNode;

/// The issues of a folder against the issues of a project of Jira. A `.md` file is an issue: its
/// header names the issue of Jira, its type, its labels, its priority, and its assignee, its `# `
/// line is the summary, and the rest the description. A folder is an issue with children,
/// `<folder>/<folder>.md`, the parent in Jira of every other file and folder in it. An issue is the
/// same when the property the last push left on it holds the hash of what the file gives now.
final class Issues {

    /// the property a push leaves on an issue: the hash of what it wrote
    private static final String HASH = "sync-hash";

    /// the keys of the header of a file
    static final String KEY = "jira-key";

    static final String TYPE = "type";
    static final String LABELS = "labels";
    static final String PRIORITY = "priority";
    static final String ASSIGNEE = "assignee";
    static final String SYNC = "jira-sync";

    /// the type of an issue whose file names none
    static final String TASK = "Task";

    static final String ISSUE = "/rest/api/2/issue";
    static final String OF_KEY = ISSUE + "/%s";
    static final String PROPERTY = OF_KEY + "/properties/" + HASH;
    static final String TRANSITIONS = OF_KEY + "/transitions";
    static final String COMMENTS = OF_KEY + "/comment";
    static final String PROJECT = "/rest/api/2/project/%s";
    static final String SEARCH =
            "/rest/api/2/search/jql?jql=%s&maxResults=100&fields=summary,issuetype,status,"
                    + "assignee,parent,labels,priority,updated";
    static final String NEXT = "&nextPageToken=%s";
    static final String MOVE = "/rest/api/3/bulk/issues/move";
    static final String QUEUE = "/rest/api/3/bulk/queue/%s";

    /// an issue with the fields a command reads: to show it, to describe it, and to retype it
    static final String SHOWN =
            OF_KEY + "?fields=summary,description,issuetype,status,parent,labels,assignee";

    static final String DESCRIBED = OF_KEY + "?fields=description";
    static final String TYPED = OF_KEY + "?fields=issuetype,parent";

    /// the issues `list` asks for, where no JQL is given
    static final String OF_THE_PROJECT = "project = %s ORDER BY key";

    static final String CREATE = "A %s: %s";
    static final String CREATED = "  %s";
    static final String UPDATE = "M %s %s";
    static final String CHANGED = "M %s";

    /// where a browser shows an issue: the host, and its key
    static final String LINK = "%s/browse/%s";

    /// what `show` prints of an issue, a line each, and `retype` in one
    static final String ISSUE_LINE = "%s  %s  %s";

    static final String PARENT_LINE = "parent: %s";
    static final String LABELS_LINE = "labels: %s";
    static final String ASSIGNEE_LINE = "assignee: %s  %s";
    static final String RETYPED = "%s  %s  " + PARENT_LINE;

    /// in place of what an issue has none of, between the fields of a line of `list` and `types`,
    /// and what `types` says of a type under an issue
    static final String NONE = "-";

    static final String BETWEEN = "\t";
    static final String SUB_TASK = "sub-task";
    static final String NOTHING = "nothing to push, the issues are as the files";
    static final String NO_ISSUE = "%s has no issue: %s is missing";
    static final String NO_SUMMARY =
            "no summary, a first line after the header starting with '# ': %s";
    static final String NO_ISSUE_OF = "%s is no issue of %s";
    static final String NO_ASSIGNEE = "%s: assignee %s is not in %s";
    static final String HANGS_ON_NO_ISSUE = "%s: jira-sync: children needs jira-key";
    static final String PARENT_FIRST = "%s: its parent is not in Jira, push it first: %s";
    static final String NO_TRANSITION = "%s: no transition to %s; it can go to: %s";
    static final String NO_TYPE = "%s has no issue type %s";
    static final String NOT_HELD = "%s: its description does not hold: %s";
    static final String MOVE_FAILED = "%s is not moved to %s: %s";

    /// An issue of the folder: its file, and the file of its parent, none at the top.
    private record Issue(Path file, Path parent) {}

    private final Site site;
    private final Path folder;
    private final String project;
    private final Path people;
    private final String host;
    private final PrintStream out;

    /// The host is where an issue is linked.
    Issues(Site site, Path folder, String project, Path people, String host, PrintStream out) {
        this.site = site;
        this.folder = folder;
        this.project = project;
        this.people = people;
        this.host = host;
        this.out = out;
    }

    /// Prints what a push changes, a line per issue, of every issue or of the one file; pushing,
    /// each line is carried out as it is printed.
    void plan(Path only, boolean push) {
        List<Issue> issues = new ArrayList<>();
        for (Path file : Pages.files(folder)) {
            if (Pages.isPage(file)) {
                issues.add(new Issue(file, null));
            }
        }
        for (Path sub : Pages.files(folder)) {
            if (Files.isDirectory(sub)) {
                walk(sub, null, issues);
            }
        }
        for (Issue issue : issues) {
            if (Pages.title(issue.file()).isEmpty()) {
                throw new Refused(NO_SUMMARY, issue.file());
            }
        }
        if (only != null) {
            issues =
                    List.of(
                            issues.stream()
                                    .filter(issue -> same(issue.file(), only))
                                    .findFirst()
                                    .orElseThrow(() -> new Refused(NO_ISSUE_OF, only, folder)));
        }
        Map<Path, String> keys = new HashMap<>();
        int said = 0;
        for (Issue issue : issues) {
            said += plan(issue, keys, push);
        }
        if (said == 0) {
            out.println(NOTHING);
        }
    }

    /// The lines the issue has in the plan, one or none.
    private int plan(Issue issue, Map<Path, String> keys, boolean push) {
        Path file = issue.file();
        String summary = Pages.title(file);
        String type = header(file, TYPE).isEmpty() ? TASK : header(file, TYPE);
        String labels = header(file, LABELS);
        String priority = header(file, PRIORITY);
        String key = header(file, KEY);
        String assignee = header(file, ASSIGNEE);
        String assigneeId = "";
        if (!assignee.isEmpty()) {
            assigneeId = accountOf(assignee);
            if (assigneeId.isEmpty()) {
                throw new Refused(NO_ASSIGNEE, file, assignee, people);
            }
        }
        if (Pages.CHILDREN.equals(header(file, SYNC))) {
            if (key.isEmpty()) {
                throw new Refused(HANGS_ON_NO_ISSUE, file);
            }
            keys.put(file, key);
            return 0;
        }
        String parentKey = "";
        if (issue.parent() != null) {
            parentKey = keys.getOrDefault(issue.parent(), header(issue.parent(), KEY));
            if (parentKey.isEmpty()) {
                throw new Refused(PARENT_FIRST, file, issue.parent());
            }
        }
        String description = Wiki.render(file);
        String hashed =
                String.join("\n", summary, type, labels, priority, parentKey) + "\n" + description;
        // an issue without assignee keeps the hash it had
        if (!assigneeId.isEmpty()) {
            hashed += "assignee: " + assigneeId + "\n";
        }
        String hash = sha256(hashed);

        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("summary", summary);
        fields.put("description", description);
        fields.put("labels", Stream.of(labels.split(" ")).filter(l -> !l.isEmpty()).toList());
        if (!priority.isEmpty()) {
            fields.put("priority", Map.of("name", priority));
        }
        if (!assigneeId.isEmpty()) {
            fields.put("assignee", Map.of("accountId", assigneeId));
        }
        if (!parentKey.isEmpty() && !parentKey.startsWith(Pages.NEW)) {
            fields.put("parent", Map.of("key", parentKey));
        }

        int said = 1;
        String remoteHash = "";
        if (key.isEmpty()) {
            out.println(CREATE.formatted(type, summary));
            if (push) {
                fields.put("project", Map.of("key", project));
                fields.put("issuetype", Map.of("name", type));
                key = Site.text(site.send(Site.POST, ISSUE, Map.of("fields", fields)).path("key"));
                // so the file keeps its issue when its summary, its name, or its folder changes
                Pages.name(file, KEY, key);
                out.println(CREATED.formatted(key));
            } else {
                key = Pages.NEW + summary;
            }
        } else {
            try {
                remoteHash = Site.text(site.get(PROPERTY.formatted(key)).path("value"));
            } catch (Refused e) {
                // an issue no push wrote has no such property
                remoteHash = "";
            }
            if (remoteHash.equals(hash)) {
                said = 0;
            } else {
                out.println(UPDATE.formatted(key, summary));
                if (push) {
                    site.send(Site.PUT, OF_KEY.formatted(key), Map.of("fields", fields));
                }
            }
        }
        keys.put(file, key);
        if (push && !remoteHash.equals(hash)) {
            site.send(Site.PUT, PROPERTY.formatted(key), hash);
        }
        return said;
    }

    /// An issue of Jira: its type, status, parent, labels, assignee, summary, and description.
    void show(String key) {
        JsonNode fields = site.get(SHOWN.formatted(key)).path("fields");
        out.println(
                ISSUE_LINE.formatted(
                        key,
                        Site.text(fields.path("issuetype").path("name")),
                        Site.text(fields.path("status").path("name"))));
        out.println(PARENT_LINE.formatted(or(Site.text(fields.path("parent").path("key")))));
        out.println(LABELS_LINE.formatted(joined(fields.path("labels"), " ")));
        out.println(
                ASSIGNEE_LINE.formatted(
                        or(Site.text(fields.path("assignee").path("displayName"))),
                        Site.text(fields.path("assignee").path("accountId"))));
        out.println();
        out.println(Pages.TITLE + Site.text(fields.path("summary")));
        out.println();
        out.println(Site.text(fields.path("description")));
    }

    /// The issues of the project, or of the JQL, a line per issue, tab separated: key, type,
    /// status, assignee, parent, priority, updated, labels, summary.
    void list(String jql) {
        String query =
                URLEncoder.encode(
                                jql == null ? OF_THE_PROJECT.formatted(project) : jql,
                                StandardCharsets.UTF_8)
                        .replace("+", "%20");
        String next = "";
        do {
            JsonNode page =
                    site.get(
                            SEARCH.formatted(query) + (next.isEmpty() ? "" : NEXT.formatted(next)));
            for (JsonNode issue : page.path("issues")) {
                JsonNode fields = issue.path("fields");
                String updated = Site.text(fields.path("updated"));
                out.println(
                        String.join(
                                BETWEEN,
                                Site.text(issue.path("key")),
                                Site.text(fields.path("issuetype").path("name")),
                                Site.text(fields.path("status").path("name")),
                                or(Site.text(fields.path("assignee").path("displayName"))),
                                or(Site.text(fields.path("parent").path("key"))),
                                or(Site.text(fields.path("priority").path("name"))),
                                updated.length() < 10 ? updated : updated.substring(0, 10),
                                joined(fields.path("labels"), " "),
                                Site.text(fields.path("summary"))));
            }
            next = Site.text(page.path("nextPageToken"));
        } while (!next.isEmpty());
    }

    /// The issue types of the project, the highest level first: level, id, name.
    void types() {
        List<JsonNode> types = new ArrayList<>();
        site.get(PROJECT.formatted(project)).path("issueTypes").forEach(types::add);
        types.sort(Comparator.comparingInt(type -> -type.path("hierarchyLevel").asInt()));
        for (JsonNode type : types) {
            out.println(
                    String.join(
                            BETWEEN,
                            Site.text(type.path("hierarchyLevel")),
                            Site.text(type.path("id")),
                            Site.text(type.path("name")),
                            type.path("subtask").asBoolean() ? SUB_TASK : ""));
        }
    }

    /// Moves an issue of Jira to the status, by the transition that leads to it.
    void move(String key, String status) {
        JsonNode transitions = site.get(TRANSITIONS.formatted(key)).path("transitions");
        List<String> reached = new ArrayList<>();
        for (JsonNode transition : transitions) {
            String to = Site.text(transition.path("to").path("name"));
            reached.add(to);
            if (to.equalsIgnoreCase(status)) {
                site.send(
                        Site.POST,
                        TRANSITIONS.formatted(key),
                        Map.of("transition", Map.of("id", Site.text(transition.path("id")))));
                out.println(UPDATE.formatted(key, status));
                return;
            }
        }
        throw new Refused(NO_TRANSITION, key, status, String.join(", ", reached));
    }

    /// Adds the text, Jira wiki markup, as a paragraph at the end of the description of an issue.
    void append(String key, String text) {
        String description = description(key).replaceFirst("\\s+$", "");
        describe(key, description.isEmpty() ? text : description + "\n\n" + text);
    }

    /// Puts the new text where the text stands in the description of an issue, every place.
    void replace(String key, String text, String newText) {
        String description = description(key);
        if (!description.contains(text)) {
            throw new Refused(NOT_HELD, key, text);
        }
        describe(key, description.replace(text, newText));
    }

    /// Sends a comment of an issue, which stays as it is: the Markdown of a file of the folder, or
    /// else the text, Jira wiki markup. A name of a file is told by its ending, so one that is
    /// mistyped is refused and never sent.
    void comment(String key, Path from, String said) {
        String body = said.endsWith(Pages.MD) ? Wiki.render(from.resolve(said)) : said;
        site.send(Site.POST, COMMENTS.formatted(key), Map.of("body", body));
        out.println(UPDATE.formatted(key, LINK.formatted(host, key)));
    }

    private String description(String key) {
        return Site.text(site.get(DESCRIBED.formatted(key)).path("fields").path("description"));
    }

    private void describe(String key, String description) {
        site.send(
                Site.PUT,
                OF_KEY.formatted(key),
                Map.of("fields", Map.of("description", description)));
        out.println(CHANGED.formatted(key));
    }

    /// Gives an issue of Jira another issue type, and the parent named. It is a move, since an
    /// update of the issue type is refused between a sub-task and an issue.
    void retype(String key, String type, String parent) {
        String ofProject = key.replaceFirst("-.*", "");
        String typeId = "";
        for (JsonNode known : site.get(PROJECT.formatted(ofProject)).path("issueTypes")) {
            if (Site.text(known.path("name")).equals(type)) {
                typeId = Site.text(known.path("id"));
            }
        }
        if (typeId.isEmpty()) {
            throw new Refused(NO_TYPE, ofProject, type);
        }
        String typed = TYPED.formatted(key);
        if (!Site.text(site.get(typed).path("fields").path("issuetype").path("name"))
                .equals(type)) {
            Map<String, Object> sources = new LinkedHashMap<>();
            sources.put("issueIdsOrKeys", List.of(key));
            sources.put("inferClassificationDefaults", true);
            sources.put("inferFieldDefaults", true);
            sources.put("inferStatusDefaults", true);
            sources.put("inferSubtaskTypeDefault", true);
            Map<String, Object> move = new LinkedHashMap<>();
            move.put("sendBulkNotification", true);
            move.put("targetToSourcesMapping", Map.of(ofProject + "," + typeId, sources));
            String task = Site.text(site.send(Site.POST, MOVE, move).path("taskId"));
            while (true) {
                JsonNode queued = site.get(QUEUE.formatted(task));
                String status = Site.text(queued.path("status"));
                if (status.equals("COMPLETE")) {
                    if (!queued.path("failedAccessibleIssues").isEmpty()) {
                        throw new Refused(MOVE_FAILED, key, type, queued);
                    }
                    break;
                }
                if (!status.equals("ENQUEUED") && !status.equals("RUNNING")) {
                    throw new Refused(MOVE_FAILED, key, type, queued);
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new Refused(MOVE_FAILED, key, type, "interrupted");
                }
            }
        }
        if (parent != null) {
            site.send(
                    Site.PUT,
                    OF_KEY.formatted(key),
                    Map.of("fields", Map.of("parent", Map.of("key", parent))));
        }
        JsonNode fields = site.get(typed).path("fields");
        out.println(
                RETYPED.formatted(
                        key,
                        Site.text(fields.path("issuetype").path("name")),
                        or(Site.text(fields.path("parent").path("key")))));
    }

    private static String or(String value) {
        return value.isEmpty() ? NONE : value;
    }

    private static String joined(JsonNode values, String with) {
        List<String> texts = new ArrayList<>();
        values.forEach(value -> texts.add(Site.text(value)));
        return String.join(with, texts);
    }

    private static void walk(Path folder, Path parent, List<Issue> issues) {
        Path issue = Pages.pageOf(folder);
        if (!Files.isRegularFile(issue)) {
            throw new Refused(NO_ISSUE, folder, issue.getFileName());
        }
        issues.add(new Issue(issue, parent));
        List<Path> files = Pages.files(folder);
        for (Path file : files) {
            if (Pages.isPage(file) && !file.equals(issue)) {
                issues.add(new Issue(file, issue));
            }
        }
        for (Path sub : files) {
            if (Files.isDirectory(sub)) {
                walk(sub, issue, issues);
            }
        }
    }

    private static boolean same(Path a, Path b) {
        try {
            return Files.exists(b) && Files.isSameFile(a, b);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// The value the header of a file gives a key, the rest of its line; empty where it gives none.
    private static String header(Path file, String key) {
        List<String> lines = Text.lines(file);
        for (int at = 1; at < Pages.body(lines) - 1; at++) {
            String line = lines.get(at).strip();
            if (line.startsWith(key + ":")) {
                return line.substring(key.length() + 1).strip();
            }
        }
        return "";
    }

    /// The account id the file of the people gives a name, `@First.Last`.
    private String accountOf(String name) {
        return People.of(people).getOrDefault(name, "");
    }

    private static String sha256(String text) {
        try {
            return HexFormat.of()
                    .formatHex(
                            MessageDigest.getInstance("SHA-256")
                                    .digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
