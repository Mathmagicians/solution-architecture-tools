package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.atlassian.JsonFixtures.keyed;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.named;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.object;

import dk.mathmagicians.archie.atlassian.Issues.Field;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/// An issue as Jira holds it and as it is sent, built field by field in the names Jira has for
/// them, and what Jira answers about a project: an issue type, a transition, a task of a move.
final class IssueFixtures {

    /// An issue of the team as a file holds it: the file, the summary its title says, and the text
    /// of a file that holds nothing else.
    record Issue(String file, String summary) {
        String text() {
            return FileFixtures.file(FileFixtures.title(summary));
        }
    }

    /// The issues beside the trench: one at the top, and a folder with its issue and a child.
    static final Issue WATER = new Issue(FileFixtures.md("water"), Trench.PUMP);

    static final String FOLDER = Trench.LADDER.folder();
    static final Issue LADDER = new Issue(Trench.LADDER.inItsFolder(), Trench.BUILD);
    static final Issue RUNG = new Issue(Trench.LADDER.over(Trench.RUNG), Trench.CUT);

    /// a JQL the issues are listed by, and the token Jira gives for the part of a list that follows
    static final String A_JQL = "labels = deep";

    static final String A_TOKEN = "t2";

    /// the day an issue was updated, as a line of `list` shows it, and when, as Jira answers it
    static final String UPDATED_ON = ConfluenceFixtures.WRITTEN_ON.toString();

    static final String UPDATED_AT = UPDATED_ON + "T09:30:00.000+0100";

    /// The task of a move, the status Jira answers for one that failed, and what it says of an
    /// issue the move left.
    static final String A_TASK = "q1";

    static final String FAILED = "FAILED";
    static final String NOT_MOVED = "no";

    /// A type of link of the site: its name, and the words each end of a link is shown by.
    record LinkType(String name, String inward, String outward) {

        /// The type as Jira answers it.
        Map<String, Object> asAnswered() {
            return object(Field.NAME, name, Field.INWARD, inward, Field.OUTWARD, outward);
        }
    }

    /// The types of link of the site: one whose ends are shown by words of their own, one whose
    /// ends are shown by the same words, and words the site shows no link by.
    static final LinkType BLOCKS = new LinkType("Blocks", "is blocked by", "blocks");

    private static final String RELATES_TO = "relates to";
    static final LinkType RELATES = new LinkType("Relates", RELATES_TO, RELATES_TO);
    static final String DUPLICATES = "duplicates";

    private final Map<String, Object> fields = new LinkedHashMap<>();

    private IssueFixtures() {}

    static IssueFixtures issue() {
        return new IssueFixtures();
    }

    IssueFixtures summary(String summary) {
        return with(Field.SUMMARY, summary);
    }

    /// A description, null where the issue has none.
    IssueFixtures description(String description) {
        return with(Field.DESCRIPTION, description);
    }

    IssueFixtures labels(List<String> labels) {
        return with(Field.LABELS, labels);
    }

    IssueFixtures type(String type) {
        return with(Field.TYPE, named(type));
    }

    IssueFixtures status(String status) {
        return with(Field.STATUS, named(status));
    }

    IssueFixtures priority(String priority) {
        return with(Field.PRIORITY, named(priority));
    }

    IssueFixtures parent(String key) {
        return with(Field.PARENT, keyed(key));
    }

    IssueFixtures project(String key) {
        return with(Field.PROJECT, keyed(key));
    }

    IssueFixtures updated(String at) {
        return with(Field.UPDATED, at);
    }

    /// The assignee as an issue is sent: the account.
    IssueFixtures assignedTo(String account) {
        return with(Field.ASSIGNEE, object(Field.ACCOUNT, account));
    }

    /// The assignee as Jira answers: the name it shows, and the account where one is given.
    IssueFixtures assignee(String shown, String account) {
        Map<String, Object> assignee = object(Field.DISPLAY_NAME, shown);
        if (account != null) {
            assignee.put(Field.ACCOUNT, account);
        }
        return with(Field.ASSIGNEE, assignee);
    }

    /// Jira answers that nobody is assigned.
    IssueFixtures unassigned() {
        return with(Field.ASSIGNEE, null);
    }

    /// The components as an issue is sent, and as Jira answers them: each by its name.
    IssueFixtures components(List<String> names) {
        return with(Field.COMPONENTS, names.stream().map(JsonFixtures::named).toList());
    }

    /// The links an issue has, as Jira answers them.
    IssueFixtures links(List<?> links) {
        return with(Field.LINKS, links);
    }

    private IssueFixtures with(String field, Object value) {
        fields.put(field, value);
        return this;
    }

    /// The issue as it is sent, and as one is answered: its fields.
    Map<String, Object> fields() {
        return object(Field.FIELDS, fields);
    }

    /// The issue as a list answers it: its key, and its fields.
    Map<String, Object> keyedAs(String key) {
        return object(Field.KEY, key, Field.FIELDS, fields);
    }

    /// A part of a list of issues, and the token of the part that follows, null at the end.
    static Map<String, Object> issues(String next, Object... issues) {
        Map<String, Object> page = object(Field.ISSUES, List.of(issues));
        if (next != null) {
            page.put(Field.NEXT_PAGE, next);
        }
        return page;
    }

    /// The project as Jira answers it: its issue types.
    static Map<String, Object> types(Object... types) {
        return object(Field.TYPES, List.of(types));
    }

    /// An issue type of a project: its id, its name, its level, and whether it is a sub-task.
    static Map<String, Object> issueType(String id, String name, int level, boolean subtask) {
        Map<String, Object> type = object(Field.ID, id, Field.NAME, name, Field.LEVEL, level);
        if (subtask) {
            type.put(Field.SUBTASK, true);
        }
        return type;
    }

    /// The statuses an issue can go to, each a transition with its id.
    static Map<String, Object> transitions(Object... transitions) {
        return object(Field.TRANSITIONS, List.of(transitions));
    }

    static Map<String, Object> transition(String id, String to) {
        return object(Field.ID, id, Field.TO, named(to));
    }

    /// The id the stand-in gives the transition to a status.
    static String transitionTo(String status) {
        return "to-" + status;
    }

    /// A line of `types`: the level of an issue type, its id, its name, and what it is beside that.
    static String typeLine(int level, String id, String name, String is) {
        return FileFixtures.tabbed(String.valueOf(level), id, name, is);
    }

    /// What is sent to take a transition.
    static Map<String, Object> taking(String id) {
        return object(Field.TRANSITION, object(Field.ID, id));
    }

    /// The move of an issue to a type of a project, as it is sent.
    static Map<String, Object> move(String key, String project, String typeId) {
        Map<String, Object> sources = object(Field.MOVED, List.of(key));
        Field.INFERRED.forEach(inferred -> sources.put(inferred, true));
        return object(
                Field.NOTIFY,
                true,
                Field.TARGETS,
                object(Issues.TARGET.formatted(project, typeId), sources));
    }

    /// What Jira answers a move with: the task that carries it out.
    static Map<String, Object> queuedAs(String task) {
        return object(Field.QUEUED, task);
    }

    /// A task of a move in a status, and the issues it left, none where it left none.
    static Map<String, Object> task(String status, Map<String, Object> left) {
        Map<String, Object> task = object(Field.STATUS, status);
        if (left != null) {
            task.put(Field.LEFT, left);
        }
        return task;
    }

    /// The types of link of a site, as Jira answers them.
    static Map<String, Object> linkTypes(LinkType... types) {
        return object(Field.LINK_TYPES, Stream.of(types).map(LinkType::asAnswered).toList());
    }

    /// A link as it is sent: its type by its name, and the issue at each end.
    static Map<String, Object> link(LinkType type, String inward, String outward) {
        return object(
                Field.LINK_TYPE,
                named(type.name()),
                Field.INWARD_ISSUE,
                keyed(inward),
                Field.OUTWARD_ISSUE,
                keyed(outward));
    }

    /// A link as the issue at its one end answers it: its type, and the issue at its outward end.
    static Map<String, Object> outwardTo(LinkType type, String key) {
        return object(Field.LINK_TYPE, type.asAnswered(), Field.OUTWARD_ISSUE, keyed(key));
    }

    /// The same, with the issue at its inward end.
    static Map<String, Object> inwardFrom(LinkType type, String key) {
        return object(Field.LINK_TYPE, type.asAnswered(), Field.INWARD_ISSUE, keyed(key));
    }

    /// The hash a push left on an issue, as its property answers.
    static Map<String, Object> valued(Object value) {
        return object(Field.VALUE, value);
    }

    /// A comment, as it is sent.
    static Map<String, Object> comment(String body) {
        return object(Field.BODY, body);
    }
}
