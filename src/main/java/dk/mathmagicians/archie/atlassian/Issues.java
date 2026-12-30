package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.Refused;
import dk.mathmagicians.archie.Sha256;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import tools.jackson.databind.JsonNode;

/// The issues of a folder against the issues of a project of Jira. A `.md` file is an issue: its
/// header names the issue of Jira, its type, its labels, its priority, its assignee, its
/// components, its parent, and its links, its `# ` line is the summary, and the rest the
/// description. A folder is an issue with children, `<folder>/<folder>.md`, the parent in Jira of
/// every other file and folder in it. An issue is the same when the property the last push left on
/// it holds the hash of what the file gives now.
final class Issues {

    /// the property a push leaves on an issue: the hash of what it wrote
    private static final String HASH = "sync-hash";

    /// the keys of the header of a file
    static final String KEY = "jira-key";

    static final String TYPE = "type";
    static final String LABELS = "labels";
    static final String PRIORITY = "priority";
    static final String ASSIGNEE = "assignee";
    static final String COMPONENTS = "components";
    static final String PARENT = "parent";
    static final String SYNC = "jira-sync";

    /// a line of a header with another key, which names issues, is a link
    private static final List<String> KEYS =
            List.of(KEY, TYPE, LABELS, PRIORITY, ASSIGNEE, COMPONENTS, PARENT, SYNC);

    /// the key of an issue, and what the line of a link names: keys, a space between them
    private static final String A_KEY = "[A-Z][A-Z0-9_]*-\\d+";

    private static final Pattern ISSUES_NAMED = Pattern.compile(A_KEY + "( +" + A_KEY + ")*");

    /// between the components a header names: a name holds a space
    static final String AND = ",";

    /// the type of an issue whose file names none
    static final String TASK = "Task";

    static final String ISSUE = "/rest/api/2/issue";
    static final String OF_KEY = ISSUE + "/%s";
    static final String PROPERTY = OF_KEY + "/properties/" + HASH;
    static final String TRANSITIONS = OF_KEY + "/transitions";
    static final String COMMENTS = OF_KEY + "/comment";

    /// a link between two issues, and the types of link a site has
    static final String LINK_ISSUES = ISSUE + "Link";

    static final String LINK_TYPES = LINK_ISSUES + "Type";

    /// The names Jira has for the parts of what it is sent and of what it answers.
    interface Field {
        String FIELDS = "fields";
        String KEY = "key";
        String ID = "id";
        String NAME = "name";
        String VALUE = "value";
        String SUMMARY = "summary";
        String DESCRIPTION = "description";
        String TYPE = "issuetype";
        String STATUS = "status";
        String PARENT = "parent";
        String PROJECT = "project";
        String LABELS = "labels";
        String PRIORITY = "priority";
        String UPDATED = "updated";
        String ASSIGNEE = "assignee";
        String ACCOUNT = "accountId";
        String DISPLAY_NAME = "displayName";
        String COMPONENTS = "components";

        /// of a link of an issue: its type, the words each end is shown by, and the issue at an end
        String LINKS = "issuelinks";

        String LINK_TYPE = "type";
        String INWARD = "inward";
        String OUTWARD = "outward";
        String INWARD_ISSUE = "inwardIssue";
        String OUTWARD_ISSUE = "outwardIssue";

        /// of the types of link of a site
        String LINK_TYPES = "issueLinkTypes";

        /// of a comment
        String BODY = "body";

        /// of a list of issues, and of the part that follows it
        String ISSUES = "issues";

        String NEXT_PAGE = "nextPageToken";

        /// of the issue types of a project
        String TYPES = "issueTypes";

        String LEVEL = "hierarchyLevel";
        String SUBTASK = "subtask";

        /// of the statuses an issue can go to
        String TRANSITIONS = "transitions";

        String TRANSITION = "transition";
        String TO = "to";

        /// of a move of issues to another type, and of the task that carries it out
        String MOVED = "issueIdsOrKeys";

        List<String> INFERRED =
                List.of(
                        "inferClassificationDefaults",
                        "inferFieldDefaults",
                        "inferStatusDefaults",
                        "inferSubtaskTypeDefault");
        String NOTIFY = "sendBulkNotification";
        String TARGETS = "targetToSourcesMapping";
        String QUEUED = "taskId";
        String LEFT = "failedAccessibleIssues";
    }

    /// what a move names its target by: the project, and the id of the type
    static final String TARGET = "%s,%s";

    /// the status of a task that ended, and the ones of a task that has not
    static final String COMPLETE = "COMPLETE";

    private static final List<String> WAITING = List.of("ENQUEUED", "RUNNING");

    static final String PROJECT = "/rest/api/2/project/%s";
    static final String SEARCH =
            "/rest/api/2/search/jql?jql=%s&maxResults=100&"
                    + asked(
                            Field.SUMMARY,
                            Field.TYPE,
                            Field.STATUS,
                            Field.ASSIGNEE,
                            Field.PARENT,
                            Field.LABELS,
                            Field.PRIORITY,
                            Field.UPDATED);
    static final String NEXT = "&" + Field.NEXT_PAGE + "=%s";
    static final String MOVE = "/rest/api/3/bulk/issues/move";
    static final String QUEUE = "/rest/api/3/bulk/queue/%s";

    /// an issue with the fields a command reads: to show it, to describe it, and to retype it
    static final String SHOWN =
            OF_KEY
                    + "?"
                    + asked(
                            Field.SUMMARY,
                            Field.DESCRIPTION,
                            Field.TYPE,
                            Field.STATUS,
                            Field.PARENT,
                            Field.LABELS,
                            Field.ASSIGNEE,
                            Field.COMPONENTS,
                            Field.LINKS);

    /// an issue with the links it has
    static final String LINKED = OF_KEY + "?" + asked(Field.LINKS);

    static final String DESCRIBED = OF_KEY + "?" + asked(Field.DESCRIPTION);
    static final String TYPED = OF_KEY + "?" + asked(Field.TYPE, Field.PARENT);

    /// The fields an address asks Jira for, which answers every field without it.
    private static String asked(String... fields) {
        return Field.FIELDS + "=" + String.join(",", fields);
    }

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
    static final String TWO_PARENTS =
            "%s: its header names a parent, and its folder gives it one: %s";
    static final String NO_LINK = "%s: no link says %s; a link of the site says: %s";
    static final String NO_TRANSITION = "%s: no transition to %s; it can go to: %s";

    static final String NO_TYPE = "%s has no issue type %s";
    static final String NOT_HELD = "%s: its description does not hold: %s";
    static final String MOVE_FAILED = "%s is not moved to %s: %s";

    /// An issue of the folder: its file, and the file of its parent, none at the top.
    private record Issue(Path file, Path parent) {}

    /// A link of an issue: the name of its type, whether the other issue is at its outward end, and
    /// the key of that issue. Jira shows a link by the words of the end the other issue is at, so
    /// `blocks: TRENCH-2` has TRENCH-2 at the outward end.
    private record Link(String type, boolean outward, String other) {

        /// The link as it is sent, from the issue of the key.
        Map<String, Object> from(String key) {
            Map<String, Object> link = new LinkedHashMap<>();
            link.put(Field.LINK_TYPE, Map.of(Field.NAME, type));
            link.put(Field.INWARD_ISSUE, Map.of(Field.KEY, outward ? key : other));
            link.put(Field.OUTWARD_ISSUE, Map.of(Field.KEY, outward ? other : key));
            return link;
        }

        /// The link as the hash of its issue takes it.
        String hashed() {
            return String.join(" ", type, outward ? Field.OUTWARD : Field.INWARD, other);
        }
    }

    /// the types of link of the site, read once, by the first header that names a link
    private List<JsonNode> linkTypes;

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
            if (issue.parent() != null && !header(issue.file(), PARENT).isEmpty()) {
                throw new Refused(TWO_PARENTS, issue.file(), issue.parent());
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
        String parentKey = header(file, PARENT);
        if (issue.parent() != null) {
            parentKey = keys.getOrDefault(issue.parent(), header(issue.parent(), KEY));
            if (parentKey.isEmpty()) {
                throw new Refused(PARENT_FIRST, file, issue.parent());
            }
        }
        List<String> components =
                Stream.of(header(file, COMPONENTS).split(AND))
                        .map(String::strip)
                        .filter(name -> !name.isEmpty())
                        .toList();
        List<Link> links = links(file);
        String description = Wiki.render(file);
        String hashed =
                String.join("\n", summary, type, labels, priority, parentKey) + "\n" + description;
        // an issue without assignee keeps the hash it had
        if (!assigneeId.isEmpty()) {
            hashed += "assignee: " + assigneeId + "\n";
        }
        // and so does one whose header names no component and no link
        if (!components.isEmpty()) {
            hashed += Pages.SAYS.formatted(COMPONENTS, String.join(AND, components)) + "\n";
        }
        for (Link link : links) {
            hashed += link.hashed() + "\n";
        }
        String hash = sha256(hashed);

        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put(Field.SUMMARY, summary);
        fields.put(Field.DESCRIPTION, description);
        fields.put(Field.LABELS, Stream.of(labels.split(" ")).filter(l -> !l.isEmpty()).toList());
        if (!priority.isEmpty()) {
            fields.put(Field.PRIORITY, Map.of(Field.NAME, priority));
        }
        if (!assigneeId.isEmpty()) {
            fields.put(Field.ASSIGNEE, Map.of(Field.ACCOUNT, assigneeId));
        }
        if (!parentKey.isEmpty() && !parentKey.startsWith(Pages.NEW)) {
            fields.put(Field.PARENT, Map.of(Field.KEY, parentKey));
        }
        if (!components.isEmpty()) {
            fields.put(
                    Field.COMPONENTS,
                    components.stream().map(name -> Map.of(Field.NAME, name)).toList());
        }

        int said = 1;
        String remoteHash = "";
        boolean created = key.isEmpty();
        if (created) {
            out.println(CREATE.formatted(type, summary));
            if (push) {
                fields.put(Field.PROJECT, Map.of(Field.KEY, project));
                fields.put(Field.TYPE, Map.of(Field.NAME, type));
                key =
                        Site.text(
                                site.send(Site.POST, ISSUE, Map.of(Field.FIELDS, fields))
                                        .path(Field.KEY));
                // so the file keeps its issue when its summary, its name, or its folder changes
                Pages.name(file, KEY, key);
                out.println(CREATED.formatted(key));
            } else {
                key = Pages.NEW + summary;
            }
        } else {
            try {
                remoteHash = Site.text(site.get(PROPERTY.formatted(key)).path(Field.VALUE));
            } catch (Refused e) {
                // an issue no push wrote has no such property
                remoteHash = "";
            }
            if (remoteHash.equals(hash)) {
                said = 0;
            } else {
                out.println(UPDATE.formatted(key, summary));
                if (push) {
                    site.send(Site.PUT, OF_KEY.formatted(key), Map.of(Field.FIELDS, fields));
                }
            }
        }
        keys.put(file, key);
        if (push && !remoteHash.equals(hash)) {
            link(key, links, created);
            site.send(Site.PUT, PROPERTY.formatted(key), hash);
        }
        return said;
    }

    /// The links the header of a file names: a line whose key is none of the tool's and whose value
    /// is issues. Its key is the words the site shows a link by, in any case.
    private List<Link> links(Path file) {
        List<Link> links = new ArrayList<>();
        List<String> lines = Text.lines(file);
        for (int at = 1; at < Pages.body(lines) - 1; at++) {
            String line = lines.get(at);
            int colon = line.indexOf(':');
            if (colon < 0) {
                continue;
            }
            String words = line.substring(0, colon).strip();
            String named = line.substring(colon + 1).strip();
            if (KEYS.contains(words) || !ISSUES_NAMED.matcher(named).matches()) {
                continue;
            }
            for (String other : named.split(" +")) {
                Link link = shownBy(file, words, other);
                if (!links.contains(link)) {
                    links.add(link);
                }
            }
        }
        return links;
    }

    /// The link to the other issue that the words show: by the first type one end of which they
    /// show, the outward end before the inward, so a type both ends show alike has one direction.
    private Link shownBy(Path file, String words, String other) {
        if (linkTypes == null) {
            linkTypes = new ArrayList<>();
            site.get(LINK_TYPES).path(Field.LINK_TYPES).forEach(linkTypes::add);
        }
        List<String> shown = new ArrayList<>();
        for (JsonNode type : linkTypes) {
            String outward = Site.text(type.path(Field.OUTWARD));
            String inward = Site.text(type.path(Field.INWARD));
            if (outward.equalsIgnoreCase(words) || inward.equalsIgnoreCase(words)) {
                return new Link(
                        Site.text(type.path(Field.NAME)), outward.equalsIgnoreCase(words), other);
            }
            shown.add(outward);
            if (!inward.equals(outward)) {
                shown.add(inward);
            }
        }
        throw new Refused(NO_LINK, file, words, Refused.listed(shown));
    }

    /// Sets the links the issue has not, and removes none. An issue just created has none.
    private void link(String key, List<Link> named, boolean created) {
        if (named.isEmpty()) {
            return;
        }
        Set<Link> has =
                created
                        ? Set.of()
                        : linksOf(site.get(LINKED.formatted(key)).path(Field.FIELDS)).keySet();
        for (Link link : named) {
            if (!has.contains(link)) {
                site.send(Site.POST, LINK_ISSUES, link.from(key));
            }
        }
    }

    /// The links Jira answers an issue has, in its order, each with the words it is shown by: the
    /// words of the end the other issue is at.
    private static Map<Link, String> linksOf(JsonNode fields) {
        Map<Link, String> links = new LinkedHashMap<>();
        for (JsonNode link : fields.path(Field.LINKS)) {
            JsonNode type = link.path(Field.LINK_TYPE);
            boolean outward = link.has(Field.OUTWARD_ISSUE);
            String words = Site.text(type.path(outward ? Field.OUTWARD : Field.INWARD));
            String other =
                    Site.text(
                            link.path(outward ? Field.OUTWARD_ISSUE : Field.INWARD_ISSUE)
                                    .path(Field.KEY));
            boolean alike =
                    words.equals(Site.text(type.path(outward ? Field.INWARD : Field.OUTWARD)));
            links.put(new Link(Site.text(type.path(Field.NAME)), outward || alike, other), words);
        }
        return links;
    }

    /// An issue of Jira: its type, status, and parent, its labels, assignee, components, and links,
    /// each as a line of a header names it, its summary, and its description.
    void show(String key) {
        JsonNode fields = site.get(SHOWN.formatted(key)).path(Field.FIELDS);
        out.println(
                ISSUE_LINE.formatted(
                        key,
                        Site.text(fields.path(Field.TYPE).path(Field.NAME)),
                        Site.text(fields.path(Field.STATUS).path(Field.NAME))));
        out.println(
                PARENT_LINE.formatted(or(Site.text(fields.path(Field.PARENT).path(Field.KEY)))));
        out.println(LABELS_LINE.formatted(joined(fields.path(Field.LABELS), " ")));
        out.println(
                ASSIGNEE_LINE.formatted(
                        or(Site.text(fields.path(Field.ASSIGNEE).path(Field.DISPLAY_NAME))),
                        Site.text(fields.path(Field.ASSIGNEE).path(Field.ACCOUNT))));
        List<String> components = new ArrayList<>();
        fields.path(Field.COMPONENTS)
                .forEach(component -> components.add(Site.text(component.path(Field.NAME))));
        out.println(Pages.SAYS.formatted(COMPONENTS, String.join(AND + " ", components)));
        Map<String, List<String>> linked = new LinkedHashMap<>();
        linksOf(fields)
                .forEach(
                        (link, words) ->
                                linked.computeIfAbsent(words, shown -> new ArrayList<>())
                                        .add(link.other()));
        linked.forEach(
                (words, others) ->
                        out.println(Pages.SAYS.formatted(words, String.join(" ", others))));
        out.println();
        out.println(Pages.TITLE + Site.text(fields.path(Field.SUMMARY)));
        out.println();
        out.println(Site.text(fields.path(Field.DESCRIPTION)));
    }

    /// A JQL as an address carries it: a space is %20, where a form writes a plus.
    static String inAnAddress(String jql) {
        return URLEncoder.encode(jql, StandardCharsets.UTF_8).replace("+", "%20");
    }

    /// The issues of the project, or of the JQL, a line per issue, tab separated: key, type,
    /// status, assignee, parent, priority, updated, labels, summary.
    void list(String jql) {
        String query = inAnAddress(jql == null ? OF_THE_PROJECT.formatted(project) : jql);
        String next = "";
        do {
            JsonNode page =
                    site.get(
                            SEARCH.formatted(query) + (next.isEmpty() ? "" : NEXT.formatted(next)));
            for (JsonNode issue : page.path(Field.ISSUES)) {
                JsonNode fields = issue.path(Field.FIELDS);
                String updated = Site.text(fields.path(Field.UPDATED));
                out.println(
                        String.join(
                                BETWEEN,
                                Site.text(issue.path(Field.KEY)),
                                Site.text(fields.path(Field.TYPE).path(Field.NAME)),
                                Site.text(fields.path(Field.STATUS).path(Field.NAME)),
                                or(Site.text(fields.path(Field.ASSIGNEE).path(Field.DISPLAY_NAME))),
                                or(Site.text(fields.path(Field.PARENT).path(Field.KEY))),
                                or(Site.text(fields.path(Field.PRIORITY).path(Field.NAME))),
                                updated.length() < 10 ? updated : updated.substring(0, 10),
                                joined(fields.path(Field.LABELS), " "),
                                Site.text(fields.path(Field.SUMMARY))));
            }
            next = Site.text(page.path(Field.NEXT_PAGE));
        } while (!next.isEmpty());
    }

    /// The issue types of the project, the highest level first: level, id, name.
    void types() {
        List<JsonNode> types = new ArrayList<>();
        site.get(PROJECT.formatted(project)).path(Field.TYPES).forEach(types::add);
        types.sort(Comparator.comparingInt(type -> -type.path(Field.LEVEL).asInt()));
        for (JsonNode type : types) {
            out.println(
                    String.join(
                            BETWEEN,
                            Site.text(type.path(Field.LEVEL)),
                            Site.text(type.path(Field.ID)),
                            Site.text(type.path(Field.NAME)),
                            type.path(Field.SUBTASK).asBoolean() ? SUB_TASK : ""));
        }
    }

    /// Moves an issue of Jira to the status, by the transition that leads to it.
    void move(String key, String status) {
        JsonNode transitions = site.get(TRANSITIONS.formatted(key)).path(Field.TRANSITIONS);
        List<String> reached = new ArrayList<>();
        for (JsonNode transition : transitions) {
            String to = Site.text(transition.path(Field.TO).path(Field.NAME));
            reached.add(to);
            if (to.equalsIgnoreCase(status)) {
                site.send(
                        Site.POST,
                        TRANSITIONS.formatted(key),
                        Map.of(
                                Field.TRANSITION,
                                Map.of(Field.ID, Site.text(transition.path(Field.ID)))));
                out.println(UPDATE.formatted(key, status));
                return;
            }
        }
        throw new Refused(NO_TRANSITION, key, status, Refused.listed(reached));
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

    /// Sends the text, Jira wiki markup, as a comment of an issue, which stays as it is.
    void comment(String key, String text) {
        site.send(Site.POST, COMMENTS.formatted(key), Map.of(Field.BODY, text));
        out.println(UPDATE.formatted(key, LINK.formatted(host, key)));
    }

    /// Sends the Markdown of the file as a comment of an issue, rendered as a description is.
    void comment(String key, Path file) {
        comment(key, Wiki.render(file));
    }

    private String description(String key) {
        return Site.text(
                site.get(DESCRIBED.formatted(key)).path(Field.FIELDS).path(Field.DESCRIPTION));
    }

    private void describe(String key, String description) {
        site.send(
                Site.PUT,
                OF_KEY.formatted(key),
                Map.of(Field.FIELDS, Map.of(Field.DESCRIPTION, description)));
        out.println(CHANGED.formatted(key));
    }

    /// Gives an issue of Jira another issue type, and the parent named. It is a move, since an
    /// update of the issue type is refused between a sub-task and an issue.
    void retype(String key, String type, String parent) {
        String ofProject = key.replaceFirst("-.*", "");
        String typeId = "";
        for (JsonNode known : site.get(PROJECT.formatted(ofProject)).path(Field.TYPES)) {
            if (Site.text(known.path(Field.NAME)).equals(type)) {
                typeId = Site.text(known.path(Field.ID));
            }
        }
        if (typeId.isEmpty()) {
            throw new Refused(NO_TYPE, ofProject, type);
        }
        String typed = TYPED.formatted(key);
        if (!Site.text(site.get(typed).path(Field.FIELDS).path(Field.TYPE).path(Field.NAME))
                .equals(type)) {
            Map<String, Object> sources = new LinkedHashMap<>();
            sources.put(Field.MOVED, List.of(key));
            Field.INFERRED.forEach(inferred -> sources.put(inferred, true));
            Map<String, Object> move = new LinkedHashMap<>();
            move.put(Field.NOTIFY, true);
            move.put(Field.TARGETS, Map.of(TARGET.formatted(ofProject, typeId), sources));
            String task = Site.text(site.send(Site.POST, MOVE, move).path(Field.QUEUED));
            while (true) {
                JsonNode queued = site.get(QUEUE.formatted(task));
                String status = Site.text(queued.path(Field.STATUS));
                if (status.equals(COMPLETE)) {
                    if (!queued.path(Field.LEFT).isEmpty()) {
                        throw new Refused(MOVE_FAILED, key, type, queued);
                    }
                    break;
                }
                if (!WAITING.contains(status)) {
                    throw new Refused(MOVE_FAILED, key, type, queued);
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new Refused(MOVE_FAILED, key, type, Refused.INTERRUPTED);
                }
            }
        }
        if (parent != null) {
            site.send(
                    Site.PUT,
                    OF_KEY.formatted(key),
                    Map.of(Field.FIELDS, Map.of(Field.PARENT, Map.of(Field.KEY, parent))));
        }
        JsonNode fields = site.get(typed).path(Field.FIELDS);
        out.println(
                RETYPED.formatted(
                        key,
                        Site.text(fields.path(Field.TYPE).path(Field.NAME)),
                        or(Site.text(fields.path(Field.PARENT).path(Field.KEY)))));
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
        return Sha256.of(text.getBytes(StandardCharsets.UTF_8));
    }
}
