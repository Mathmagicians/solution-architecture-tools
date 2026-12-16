package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.atlassian.FileFixtures.file;
import static dk.mathmagicians.archie.atlassian.FileFixtures.header;
import static dk.mathmagicians.archie.atlassian.FileFixtures.printed;
import static dk.mathmagicians.archie.atlassian.FileFixtures.tabbed;
import static dk.mathmagicians.archie.atlassian.FileFixtures.title;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.keyed;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.named;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.node;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.object;
import static dk.mathmagicians.archie.atlassian.StandInSite.GET;
import static dk.mathmagicians.archie.atlassian.StandInSite.POST;
import static dk.mathmagicians.archie.atlassian.StandInSite.PUT;
import static dk.mathmagicians.archie.atlassian.StandInSite.call;
import static dk.mathmagicians.archie.atlassian.StandInSite.sent;
import static dk.mathmagicians.archie.atlassian.Trench.GRETA;
import static dk.mathmagicians.archie.atlassian.Trench.GRETAS_ACCOUNT;
import static dk.mathmagicians.archie.atlassian.Trench.PROJECT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dk.mathmagicians.archie.Printed;
import dk.mathmagicians.archie.Refused;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class IssuesTest {

    @TempDir Path folder;

    private final Printed out = new Printed();
    private final StandInSite jira = new StandInSite();
    private Path issues;
    private Path people;

    @BeforeEach
    void theIssuesOfTheTrench() throws IOException {
        issues = Files.createDirectory(folder.resolve("issues"));
        people = Files.writeString(folder.resolve(People.FILE), Trench.people());
        jira.answersTo(POST, Issues.ISSUE, keyed(key(1)), keyed(key(2)));
        Map<String, Object> subTask = type("13", "Sub-task", -1);
        subTask.put("subtask", true);
        jira.answers(
                Issues.PROJECT.formatted(PROJECT),
                object(
                        "issueTypes",
                        List.of(
                                type("11", Issues.TASK, 0),
                                type("10", "Story", 0),
                                type("12", "Epic", 1),
                                subTask)));
    }

    private Issues tool() {
        return new Issues(jira, issues, PROJECT, people, Trench.SITE, out.stream());
    }

    private Path issue(String name, String content) throws IOException {
        Path file = issues.resolve(name);
        Files.createDirectories(file.getParent());
        return Files.writeString(file, content);
    }

    /// The key of an issue of the project.
    private static String key(int number) {
        return PROJECT + "-" + number;
    }

    private static String of(String key) {
        return Issues.OF_KEY.formatted(key);
    }

    private static String search(String jql) {
        return Issues.SEARCH.formatted(
                URLEncoder.encode(jql, StandardCharsets.UTF_8).replace("+", "%20"));
    }

    private static Map<String, Object> fields(Object... keysAndValues) {
        return object("fields", object(keysAndValues));
    }

    private static Map<String, Object> type(String id, String name, int level) {
        return object("id", id, "name", name, "hierarchyLevel", level);
    }

    private static Map<String, Object> transition(String id, String to) {
        return object("id", id, "to", named(to));
    }

    /// The lines of the file of an issue: its summary, and its description.
    private static List<String> anIssue(String summary, String description) {
        return List.of(title(summary), "", description);
    }

    private static List<String> theTrench() {
        return anIssue("Dig the trench", "Five meters deep.");
    }

    private static String created(String type, String summary) {
        return Issues.CREATE.formatted(type, summary);
    }

    private static String updated(String key, String summary) {
        return Issues.UPDATE.formatted(key, summary);
    }

    /// names the lambda of a case, which a list of arguments cannot
    private static Function<Path, String> refusal(Function<Path, String> ofTheIssues) {
        return ofTheIssues;
    }

    /// The issues as a push leaves them: each file names its issue, and Jira answers with the hash
    /// of what was written. What the push printed and sent is forgotten.
    private void pushed() {
        tool().plan(null, true);
        List<String> hashes =
                List.of(Issues.PROPERTY.formatted(key(1)), Issues.PROPERTY.formatted(key(2)));
        for (StandInSite.Sent sent : jira.sent) {
            if (hashes.contains(sent.path())) {
                jira.answers(sent.path(), object("value", sent.body()));
            }
        }
        jira.sent.clear();
        jira.asked.clear();
        out.reset();
    }

    static Stream<Arguments> aFileWithoutAKeyAndWhatAPushCreates() {
        List<String> said =
                List.of(
                        Issues.TYPE, "Story",
                        Issues.LABELS, "trench deep",
                        Issues.PRIORITY, "High",
                        Issues.ASSIGNEE, GRETA);
        String[] named =
                Stream.concat(Stream.of(Issues.KEY, key(1)), said.stream()).toArray(String[]::new);
        return Stream.of(
                Arguments.of(
                        "a file is a Task of the project, and gets a header that names its issue",
                        file(theTrench()),
                        created(Issues.TASK, "Dig the trench"),
                        fields(
                                "summary", "Dig the trench",
                                "description", "Five meters deep.\n\n",
                                "labels", List.of(),
                                "project", keyed(PROJECT),
                                "issuetype", named(Issues.TASK)),
                        file(header(Issues.KEY, key(1)), theTrench())),
                Arguments.of(
                        "the header names the type, the labels, the priority, and the assignee",
                        file(header(said.toArray(String[]::new)), theTrench()),
                        created("Story", "Dig the trench"),
                        fields(
                                "summary", "Dig the trench",
                                "description", "Five meters deep.\n\n",
                                "labels", List.of("trench", "deep"),
                                "priority", named("High"),
                                "assignee", object("accountId", GRETAS_ACCOUNT),
                                "project", keyed(PROJECT),
                                "issuetype", named("Story")),
                        file(header(named), theTrench())));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("aFileWithoutAKeyAndWhatAPushCreates")
    void theStatusOfAFileWithoutAKeyIsALineAndNothingIsSent(String rule, String file, String line)
            throws IOException {
        Path trench = issue("trench.md", file);

        tool().plan(null, false);

        assertEquals(printed(line), out.text());
        assertEquals(List.of(), jira.sent);
        assertEquals(file, Files.readString(trench));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("aFileWithoutAKeyAndWhatAPushCreates")
    void aPushCreatesTheIssueOfAFileWithoutAKeyAndNamesItInTheFile(
            String rule, String file, String line, Map<String, Object> created, String named)
            throws IOException {
        Path trench = issue("trench.md", file);

        tool().plan(null, true);

        assertEquals(printed(line, Issues.CREATED.formatted(key(1))), out.text());
        assertEquals(sent(POST, Issues.ISSUE, created), jira.sent.get(0));
        assertEquals(
                List.of(call(POST, Issues.ISSUE), call(PUT, Issues.PROPERTY.formatted(key(1)))),
                jira.sentTo());
        assertEquals(named, Files.readString(trench));
    }

    @Test
    void theIssueOfAFolderIsCreatedFirstAndIsTheParentOfTheIssuesInIt() throws IOException {
        issue("ladder/rung.md", file(title("Cut a rung")));
        issue("ladder/ladder.md", file(title("Build the ladder")));

        tool().plan(null, true);

        assertEquals(
                printed(
                        created(Issues.TASK, "Build the ladder"),
                        Issues.CREATED.formatted(key(1)),
                        created(Issues.TASK, "Cut a rung"),
                        Issues.CREATED.formatted(key(2))),
                out.text());
        assertEquals(node(keyed(key(1))), jira.sent.get(2).body().path("fields").path("parent"));
    }

    @Test
    void anIssueThatIsAnothersStaysAsItIsAndItsChildrenHangOnIt() throws IOException {
        issue(
                "guild/guild.md",
                file(
                        header(Issues.KEY, key(9), Issues.SYNC, Pages.CHILDREN),
                        title("The epic of the guild")));
        issue("guild/rule.md", file(title("Write the rule")));

        tool().plan(null, true);

        assertEquals(
                printed(created(Issues.TASK, "Write the rule"), Issues.CREATED.formatted(key(1))),
                out.text());
        assertEquals(
                List.of(call(POST, Issues.ISSUE), call(PUT, Issues.PROPERTY.formatted(key(1)))),
                jira.sentTo());
        assertEquals(node(keyed(key(9))), jira.sent.get(0).body().path("fields").path("parent"));
    }

    static Stream<Arguments> whatChangedInAFileSinceItsPush() {
        String changed = updated(key(1), "Dig the trench");
        return Stream.of(
                Arguments.of(
                        "nothing: an issue as its file has no line",
                        List.of(),
                        theTrench(),
                        Issues.NOTHING),
                Arguments.of(
                        "its description",
                        List.of(),
                        anIssue("Dig the trench", "Six meters deep."),
                        changed),
                Arguments.of(
                        "a line of its header",
                        List.of(Issues.LABELS, "deep"),
                        theTrench(),
                        changed),
                Arguments.of("its assignee", List.of(Issues.ASSIGNEE, GRETA), theTrench(), changed),
                Arguments.of(
                        "its summary",
                        List.of(),
                        anIssue("Dig the moat", "Five meters deep."),
                        updated(key(1), "Dig the moat")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("whatChangedInAFileSinceItsPush")
    void theStatusNamesAnIssueWhoseFileChangedSinceItsPush(
            String rule, List<String> said, List<String> issue, String line) throws IOException {
        Path trench = issue("trench.md", file(theTrench()));
        pushed();
        String[] named =
                Stream.concat(Stream.of(Issues.KEY, key(1)), said.stream()).toArray(String[]::new);
        Files.writeString(trench, file(header(named), issue));

        tool().plan(null, false);

        assertEquals(printed(line), out.text());
        assertEquals(List.of(), jira.sent);
    }

    @Test
    void aPushWritesAnIssueWhoseFileChangedAndLeavesTheOneThatIsTheSame() throws IOException {
        Path trench = issue("trench.md", file(theTrench()));
        issue("water.md", file(title("Pump the water")));
        pushed();
        Files.writeString(
                trench,
                file(header(Issues.KEY, key(1)), anIssue("Dig the trench", "Six meters deep.")));

        tool().plan(null, true);

        assertEquals(printed(updated(key(1), "Dig the trench")), out.text());
        assertEquals(
                sent(
                        PUT,
                        of(key(1)),
                        fields(
                                "summary", "Dig the trench",
                                "description", "Six meters deep.\n\n",
                                "labels", List.of())),
                jira.sent.get(0));
        assertEquals(
                List.of(call(PUT, of(key(1))), call(PUT, Issues.PROPERTY.formatted(key(1)))),
                jira.sentTo());
    }

    @Test
    void anIssueNoPushWroteIsUpdated() throws IOException {
        issue("trench.md", file(header(Issues.KEY, key(1)), theTrench()));
        jira.refuses(GET, Issues.PROPERTY.formatted(key(1)));

        tool().plan(null, false);

        assertEquals(printed(updated(key(1), "Dig the trench")), out.text());
    }

    @Test
    void theStatusOfOneFileIsTheLineOfThatIssue() throws IOException {
        issue("trench.md", file(theTrench()));
        Path water = issue("water.md", file(title("Pump the water")));

        tool().plan(water, false);

        assertEquals(printed(created(Issues.TASK, "Pump the water")), out.text());
    }

    static Stream<Arguments> aFolderThatIsRefused() {
        String rung = file(title("Cut a rung"));
        return Stream.of(
                Arguments.of(
                        "a file without a summary",
                        Map.of("trench.md", file("Five meters deep.")),
                        null,
                        refusal(
                                issues ->
                                        Issues.NO_SUMMARY.formatted(issues.resolve("trench.md")))),
                Arguments.of(
                        "a folder without the file of its issue",
                        Map.of("ladder/rung.md", rung),
                        null,
                        refusal(
                                issues ->
                                        Issues.NO_ISSUE.formatted(
                                                issues.resolve("ladder"), "ladder.md"))),
                Arguments.of(
                        "an assignee the file of the people does not name",
                        Map.of(
                                "trench.md",
                                file(header(Issues.ASSIGNEE, Trench.OLAV), theTrench())),
                        null,
                        refusal(
                                issues ->
                                        Issues.NO_ASSIGNEE.formatted(
                                                issues.resolve("trench.md"),
                                                Trench.OLAV,
                                                issues.resolveSibling(People.FILE)))),
                Arguments.of(
                        "an issue that is another's, without its key",
                        Map.of("trench.md", file(header(Issues.SYNC, Pages.CHILDREN), theTrench())),
                        null,
                        refusal(
                                issues ->
                                        Issues.HANGS_ON_NO_ISSUE.formatted(
                                                issues.resolve("trench.md")))),
                Arguments.of(
                        "one file that is no issue of the folder",
                        Map.of("trench.md", file(theTrench())),
                        "water.md",
                        refusal(
                                issues ->
                                        Issues.NO_ISSUE_OF.formatted(
                                                issues.resolve("water.md"), issues))),
                Arguments.of(
                        "one file whose parent is not in Jira",
                        Map.of(
                                "ladder/ladder.md",
                                file(title("Build the ladder")),
                                "ladder/rung.md",
                                rung),
                        "ladder/rung.md",
                        refusal(
                                issues ->
                                        Issues.PARENT_FIRST.formatted(
                                                issues.resolve("ladder/rung.md"),
                                                issues.resolve("ladder/ladder.md")))));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("aFolderThatIsRefused")
    void aPushIsRefusedWithTheFileAndWhatItLacks(
            String rule, Map<String, String> files, String only, Function<Path, String> message)
            throws IOException {
        for (Map.Entry<String, String> file : files.entrySet()) {
            issue(file.getKey(), file.getValue());
        }
        Path one = only == null ? null : issues.resolve(only);

        Refused refused = assertThrows(Refused.class, () -> tool().plan(one, true));

        assertEquals(message.apply(issues), refused.getMessage());
        assertEquals(List.of(), jira.sent);
    }

    static Stream<Arguments> anIssueOfJiraAndWhatIsShown() {
        return Stream.of(
                Arguments.of(
                        "its type, status, parent, labels, assignee, summary, and description",
                        fields(
                                "summary", "Dig the trench",
                                "description", "Five meters.",
                                "issuetype", named("Story"),
                                "status", named("In Progress"),
                                "parent", keyed(key(1)),
                                "labels", List.of("trench", "deep"),
                                "assignee",
                                        object(
                                                "displayName",
                                                "Greta Gnome",
                                                "accountId",
                                                GRETAS_ACCOUNT)),
                        printed(
                                Issues.ISSUE_LINE.formatted(key(2), "Story", "In Progress"),
                                Issues.PARENT_LINE.formatted(key(1)),
                                Issues.LABELS_LINE.formatted("trench deep"),
                                Issues.ASSIGNEE_LINE.formatted("Greta Gnome", GRETAS_ACCOUNT),
                                "",
                                title("Dig the trench"),
                                "",
                                "Five meters.")),
                Arguments.of(
                        "a dash where it has no parent and no assignee",
                        fields(
                                "summary",
                                "Dig the trench",
                                "description",
                                null,
                                "issuetype",
                                named(Issues.TASK),
                                "status",
                                named("To Do"),
                                "labels",
                                List.of(),
                                "assignee",
                                null),
                        printed(
                                Issues.ISSUE_LINE.formatted(key(2), Issues.TASK, "To Do"),
                                Issues.PARENT_LINE.formatted(Issues.NONE),
                                Issues.LABELS_LINE.formatted(""),
                                Issues.ASSIGNEE_LINE.formatted(Issues.NONE, ""),
                                "",
                                title("Dig the trench"),
                                "",
                                "")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("anIssueOfJiraAndWhatIsShown")
    void showPrintsAnIssueOfJira(String rule, Map<String, Object> issue, String shown) {
        String asked = Issues.SHOWN.formatted(key(2));
        jira.answers(asked, issue);

        tool().show(key(2));

        assertEquals(shown, out.text());
        assertEquals(List.of(asked), jira.asked);
    }

    static Stream<Arguments> aListAndWhatIsAsked() {
        String ofTheProject = search(Issues.OF_THE_PROJECT.formatted(PROJECT));
        String ofAJql = search("labels = deep");
        String theNext = ofTheProject + Issues.NEXT.formatted("t2");
        Map<String, Object> full =
                object(
                        "key",
                        key(2),
                        "fields",
                        object(
                                "summary", "Dig the trench",
                                "issuetype", named("Story"),
                                "status", named("In Progress"),
                                "assignee", object("displayName", "Greta Gnome"),
                                "parent", keyed(key(1)),
                                "priority", named("High"),
                                "updated", "2026-12-14T09:30:00.000+0100",
                                "labels", List.of("trench", "deep")));
        Map<String, Object> sparse =
                object(
                        "key",
                        key(3),
                        "fields",
                        object(
                                "summary", "Pump the water",
                                "issuetype", named(Issues.TASK),
                                "status", named("To Do"),
                                "labels", List.of()));
        String fullLine =
                tabbed(
                        key(2),
                        "Story",
                        "In Progress",
                        "Greta Gnome",
                        key(1),
                        "High",
                        "2026-12-14",
                        "trench deep",
                        "Dig the trench");
        String sparseLine =
                tabbed(
                        key(3),
                        Issues.TASK,
                        "To Do",
                        Issues.NONE,
                        Issues.NONE,
                        Issues.NONE,
                        "",
                        "",
                        "Pump the water");
        return Stream.of(
                Arguments.of(
                        "without a JQL, the issues of the project by their key, a line each",
                        null,
                        Map.of(ofTheProject, object("issues", List.of(full))),
                        List.of(ofTheProject),
                        printed(fullLine)),
                Arguments.of(
                        "the JQL that is given is asked, and a field an issue lacks is a dash",
                        "labels = deep",
                        Map.of(ofAJql, object("issues", List.of(sparse))),
                        List.of(ofAJql),
                        printed(sparseLine)),
                Arguments.of(
                        "an answer that names a next part is followed to its end",
                        null,
                        Map.of(
                                ofTheProject,
                                object("issues", List.of(full), "nextPageToken", "t2"),
                                theNext,
                                object("issues", List.of(sparse))),
                        List.of(ofTheProject, theNext),
                        printed(fullLine, sparseLine)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("aListAndWhatIsAsked")
    void listPrintsTheIssuesALineEach(
            String rule,
            String jql,
            Map<String, Map<String, Object>> answers,
            List<String> asked,
            String lines) {
        answers.forEach(jira::answers);

        tool().list(jql);

        assertEquals(asked, jira.asked);
        assertEquals(lines, out.text());
    }

    @Test
    void typesPrintsTheIssueTypesOfTheProjectTheHighestLevelFirst() {
        tool().types();

        assertEquals(
                printed(
                        tabbed("1", "12", "Epic", ""),
                        tabbed("0", "11", Issues.TASK, ""),
                        tabbed("0", "10", "Story", ""),
                        tabbed("-1", "13", "Sub-task", Issues.SUB_TASK)),
                out.text());
    }

    private void theIssueCanGoTo(String... statuses) {
        List<Object> transitions =
                Stream.of(statuses)
                        .<Object>map(status -> transition("to-" + status, status))
                        .toList();
        jira.answers(Issues.TRANSITIONS.formatted(key(2)), object("transitions", transitions));
    }

    @Test
    void moveTakesTheTransitionThatLeadsToTheStatusWhateverItsCase() {
        theIssueCanGoTo("To Do", "In Progress");

        tool().move(key(2), "in progress");

        assertEquals(
                List.of(
                        sent(
                                POST,
                                Issues.TRANSITIONS.formatted(key(2)),
                                object("transition", object("id", "to-In Progress")))),
                jira.sent);
        assertEquals(printed(updated(key(2), "in progress")), out.text());
    }

    @Test
    void aStatusNoTransitionLeadsToIsRefusedWithTheOnesTheIssueCanGoTo() {
        theIssueCanGoTo("To Do", "In Progress");

        Refused refused = assertThrows(Refused.class, () -> tool().move(key(2), "Done"));

        assertEquals(
                Issues.NO_TRANSITION.formatted(key(2), "Done", "To Do, In Progress"),
                refused.getMessage());
        assertEquals(List.of(), jira.sent);
    }

    static Stream<Arguments> aDescriptionAndWhatIsWritten() {
        return Stream.of(
                Arguments.of(
                        "append: an issue without a description gets the text",
                        null,
                        "Mind the water.",
                        null,
                        "Mind the water."),
                Arguments.of(
                        "append: the text is a paragraph after what is there",
                        "Five meters deep.\n\n",
                        "Mind the water.",
                        null,
                        "Five meters deep.\n\nMind the water."),
                Arguments.of(
                        "replace: the new text stands in every place of the text",
                        "Five meters deep, five meters wide.",
                        "meters",
                        "metres",
                        "Five metres deep, five metres wide."));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("aDescriptionAndWhatIsWritten")
    void theDescriptionOfAnIssueOfJiraIsWrittenAgain(
            String rule, String description, String text, String newText, String written) {
        jira.answers(Issues.DESCRIBED.formatted(key(2)), fields("description", description));

        if (newText == null) {
            tool().append(key(2), text);
        } else {
            tool().replace(key(2), text, newText);
        }

        assertEquals(List.of(sent(PUT, of(key(2)), fields("description", written))), jira.sent);
        assertEquals(printed(Issues.CHANGED.formatted(key(2))), out.text());
    }

    @Test
    void aTextTheDescriptionDoesNotHoldIsRefusedAndNothingIsWritten() {
        jira.answers(
                Issues.DESCRIBED.formatted(key(2)), fields("description", "Five meters deep."));

        Refused refused =
                assertThrows(Refused.class, () -> tool().replace(key(2), "yards", "feet"));

        assertEquals(Issues.NOT_HELD.formatted(key(2), "yards"), refused.getMessage());
        assertEquals(List.of(), jira.sent);
    }

    @Test
    void aCommentIsTheMarkdownOfAFileAndTheIssueStaysAsItIs() throws IOException {
        String name = "answer" + Pages.MD;
        Path answer = issue(name, "Mind the **water**, @Greta.Gnome.\n\n1. Dig.\n2. Climb.\n");

        tool().comment(key(2), issues, name);

        theIssueGotTheComment(Wiki.render(answer));
    }

    @Test
    void aCommentThatNamesNoFileOfMarkdownIsTheTextAsItIsWritten() {
        String text = "Mind the *water*.";

        tool().comment(key(2), issues, text);

        theIssueGotTheComment(text);
    }

    /// One comment, nothing else written, and the line of the issue with its link.
    private void theIssueGotTheComment(String body) {
        String comments = Issues.COMMENTS.formatted(key(2));
        assertEquals(List.of(sent(POST, comments, Map.of("body", body))), jira.sent);
        String link = Issues.LINK.formatted(Trench.SITE, key(2));
        assertEquals(printed(Issues.UPDATE.formatted(key(2), link)), out.text());
    }

    /// An issue as it is asked for its type and its parent.
    private static Map<String, Object> typed(String type, String parent) {
        return parent == null
                ? fields("issuetype", named(type))
                : fields("issuetype", named(type), "parent", keyed(parent));
    }

    private void theMoveIsQueuedAndEnds(Map<String, Object> queued) {
        jira.answersTo(POST, Issues.MOVE, object("taskId", "q1"));
        jira.answers(Issues.QUEUE.formatted("q1"), queued);
    }

    static Stream<Arguments> anIssueAndItsNewType() {
        Map<String, Object> move =
                object(
                        "sendBulkNotification",
                        true,
                        "targetToSourcesMapping",
                        object(
                                PROJECT + ",10",
                                object(
                                        "issueIdsOrKeys", List.of(key(2)),
                                        "inferClassificationDefaults", true,
                                        "inferFieldDefaults", true,
                                        "inferStatusDefaults", true,
                                        "inferSubtaskTypeDefault", true)));
        return Stream.of(
                Arguments.of(
                        "an issue of that type already is not moved",
                        "Story",
                        null,
                        List.of(),
                        Issues.NONE),
                Arguments.of(
                        "an issue of another type is moved to the id the project has for the type",
                        Issues.TASK,
                        null,
                        List.of(sent(POST, Issues.MOVE, move)),
                        Issues.NONE),
                Arguments.of(
                        "the parent that is named is written",
                        "Story",
                        key(1),
                        List.of(sent(PUT, of(key(2)), fields("parent", keyed(key(1))))),
                        key(1)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("anIssueAndItsNewType")
    void retypeGivesAnIssueOfJiraTheTypeAndTheParent(
            String rule, String was, String parent, List<StandInSite.Sent> sent, String under) {
        jira.answers(Issues.TYPED.formatted(key(2)), typed(was, null), typed("Story", parent));
        theMoveIsQueuedAndEnds(object("status", "COMPLETE"));

        tool().retype(key(2), "Story", parent);

        assertEquals(sent, jira.sent);
        assertEquals(printed(Issues.RETYPED.formatted(key(2), "Story", under)), out.text());
    }

    static Stream<Arguments> aMoveThatDidNotEndWell() {
        return Stream.of(
                Arguments.of("a move that failed", object("status", "FAILED")),
                Arguments.of(
                        "a move that is complete and names an issue it left",
                        object(
                                "status",
                                "COMPLETE",
                                "failedAccessibleIssues",
                                object(key(2), List.of("no")))));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("aMoveThatDidNotEndWell")
    void aMoveThatDidNotEndWellIsRefusedWithWhatJiraAnswered(
            String rule, Map<String, Object> queued) {
        jira.answers(Issues.TYPED.formatted(key(2)), typed(Issues.TASK, null));
        theMoveIsQueuedAndEnds(queued);

        Refused refused = assertThrows(Refused.class, () -> tool().retype(key(2), "Story", null));

        assertEquals(
                Issues.MOVE_FAILED.formatted(key(2), "Story", node(queued)), refused.getMessage());
    }

    @Test
    void aTypeTheProjectDoesNotHaveIsRefusedBeforeAnythingIsSent() {
        Refused refused = assertThrows(Refused.class, () -> tool().retype(key(2), "Saga", null));

        assertEquals(Issues.NO_TYPE.formatted(PROJECT, "Saga"), refused.getMessage());
        assertEquals(List.of(), jira.sent);
    }
}
