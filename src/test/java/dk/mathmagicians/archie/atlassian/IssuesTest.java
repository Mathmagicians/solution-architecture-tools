package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.Cases.BY_ITS_RULE;
import static dk.mathmagicians.archie.Gnomes.GRETA;
import static dk.mathmagicians.archie.Gnomes.OLAV;
import static dk.mathmagicians.archie.Gnomes.PROJECT;
import static dk.mathmagicians.archie.atlassian.FileFixtures.file;
import static dk.mathmagicians.archie.atlassian.FileFixtures.header;
import static dk.mathmagicians.archie.atlassian.FileFixtures.md;
import static dk.mathmagicians.archie.atlassian.FileFixtures.printed;
import static dk.mathmagicians.archie.atlassian.FileFixtures.tabbed;
import static dk.mathmagicians.archie.atlassian.FileFixtures.title;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.A_JQL;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.BLOCKS;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.DUPLICATES;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.FOLDER;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.LADDER;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.RELATES;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.RUNG;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.WATER;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.comment;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.inwardFrom;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.issueType;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.issues;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.link;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.linkTypes;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.move;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.outwardTo;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.queuedAs;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.taking;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.task;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.transition;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.transitionTo;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.transitions;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.typeLine;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.types;
import static dk.mathmagicians.archie.atlassian.IssueFixtures.valued;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.keyed;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.node;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.object;
import static dk.mathmagicians.archie.atlassian.StandInSite.GET;
import static dk.mathmagicians.archie.atlassian.StandInSite.POST;
import static dk.mathmagicians.archie.atlassian.StandInSite.PUT;
import static dk.mathmagicians.archie.atlassian.StandInSite.call;
import static dk.mathmagicians.archie.atlassian.StandInSite.sent;
import static dk.mathmagicians.archie.atlassian.Trench.BUILD;
import static dk.mathmagicians.archie.atlassian.Trench.COMPONENTS;
import static dk.mathmagicians.archie.atlassian.Trench.CUT;
import static dk.mathmagicians.archie.atlassian.Trench.DEEP;
import static dk.mathmagicians.archie.atlassian.Trench.DEEPER;
import static dk.mathmagicians.archie.atlassian.Trench.DIG;
import static dk.mathmagicians.archie.atlassian.Trench.HIGH;
import static dk.mathmagicians.archie.atlassian.Trench.IN_PROGRESS;
import static dk.mathmagicians.archie.atlassian.Trench.ISSUES;
import static dk.mathmagicians.archie.atlassian.Trench.LABELLED;
import static dk.mathmagicians.archie.atlassian.Trench.LABELS;
import static dk.mathmagicians.archie.atlassian.Trench.OF_COMPONENTS;
import static dk.mathmagicians.archie.atlassian.Trench.PUMP;
import static dk.mathmagicians.archie.atlassian.Trench.STORY;
import static dk.mathmagicians.archie.atlassian.Trench.STORY_ID;
import static dk.mathmagicians.archie.atlassian.Trench.TO_DO;
import static dk.mathmagicians.archie.atlassian.Trench.TRENCH;
import static dk.mathmagicians.archie.atlassian.Trench.WARNING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dk.mathmagicians.archie.Gnomes;
import dk.mathmagicians.archie.Printed;
import dk.mathmagicians.archie.Refused;
import dk.mathmagicians.archie.atlassian.Issues.Field;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import tools.jackson.databind.JsonNode;

class IssuesTest {

    @TempDir Path folder;

    private final Printed out = new Printed();
    private final StandInSite jira = new StandInSite();
    private Path issues;
    private Path people;

    @BeforeEach
    void theIssuesOfTheTrench() throws IOException {
        issues = Files.createDirectory(folder.resolve(ISSUES));
        people = Files.writeString(folder.resolve(People.FILE), Trench.people());
        jira.answersTo(POST, Issues.ISSUE, keyed(key(1)), keyed(key(2)));
        jira.answers(
                Issues.PROJECT.formatted(PROJECT),
                types(
                        issueType(Trench.TASK_ID, Issues.TASK, Trench.LEVEL, false),
                        issueType(STORY_ID, STORY, Trench.LEVEL, false),
                        issueType(Trench.EPIC_ID, Trench.EPIC, Trench.ABOVE, false),
                        issueType(Trench.SUB_TASK_ID, Trench.SUB_TASK, Trench.BELOW, true)));
        jira.answers(Issues.LINK_TYPES, linkTypes(BLOCKS, RELATES));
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
        return Gnomes.issue(number);
    }

    private static String of(String key) {
        return Issues.OF_KEY.formatted(key);
    }

    private static String search(String jql) {
        return Issues.SEARCH.formatted(Issues.inAnAddress(jql));
    }

    /// The lines of the file of an issue: its summary, and its description.
    private static List<String> anIssue(String summary, String description) {
        return List.of(title(summary), "", description);
    }

    private static List<String> theTrench() {
        return anIssue(DIG, DEEP);
    }

    /// A paragraph as a description of Jira holds it, closed by an empty line.
    private static String described(String paragraph) {
        return file(paragraph, "");
    }

    private static String created(String type, String summary) {
        return Issues.CREATE.formatted(type, summary);
    }

    private static String updated(String key, String summary) {
        return Issues.UPDATE.formatted(key, summary);
    }

    /// The trench as a push sends it: its summary, what its file says of it, and its labels.
    private static IssueFixtures theTrenchAsSent(String says, List<String> labels) {
        return IssueFixtures.issue().summary(DIG).description(described(says)).labels(labels);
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
                jira.answers(sent.path(), valued(sent.body()));
            }
        }
        jira.sent.clear();
        jira.asked.clear();
        out.reset();
    }

    static Stream<Arguments> aFileWithoutAKeyAndWhatAPushCreates() {
        List<String> said =
                List.of(
                        Issues.TYPE, STORY,
                        Issues.LABELS, LABELLED,
                        Issues.PRIORITY, HIGH,
                        Issues.ASSIGNEE, GRETA.name());
        String[] named =
                Stream.concat(Stream.of(Issues.KEY, key(1)), said.stream()).toArray(String[]::new);
        return Stream.of(
                Arguments.of(
                        "a file is a Task of the project, and gets a header that names its issue",
                        file(theTrench()),
                        created(Issues.TASK, DIG),
                        theTrenchAsSent(DEEP, List.of())
                                .project(PROJECT)
                                .type(Issues.TASK)
                                .fields(),
                        file(header(Issues.KEY, key(1)), theTrench())),
                Arguments.of(
                        "the header names the type, the labels, the priority, and the assignee",
                        file(header(said.toArray(String[]::new)), theTrench()),
                        created(STORY, DIG),
                        theTrenchAsSent(DEEP, LABELS)
                                .priority(HIGH)
                                .assignedTo(GRETA.account())
                                .project(PROJECT)
                                .type(STORY)
                                .fields(),
                        file(header(named), theTrench())),
                Arguments.of(
                        "the header names the components, a comma between them",
                        file(header(Issues.COMPONENTS, OF_COMPONENTS), theTrench()),
                        created(Issues.TASK, DIG),
                        theTrenchAsSent(DEEP, List.of())
                                .components(COMPONENTS)
                                .project(PROJECT)
                                .type(Issues.TASK)
                                .fields(),
                        file(
                                header(Issues.KEY, key(1), Issues.COMPONENTS, OF_COMPONENTS),
                                theTrench())),
                Arguments.of(
                        "the header names the parent of an issue no folder gives one",
                        file(header(Issues.PARENT, key(9)), theTrench()),
                        created(Issues.TASK, DIG),
                        theTrenchAsSent(DEEP, List.of())
                                .parent(key(9))
                                .project(PROJECT)
                                .type(Issues.TASK)
                                .fields(),
                        file(header(Issues.KEY, key(1), Issues.PARENT, key(9)), theTrench())));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aFileWithoutAKeyAndWhatAPushCreates")
    void theStatusOfAFileWithoutAKeyIsALineAndNothingIsSent(String rule, String file, String line)
            throws IOException {
        Path trench = issue(TRENCH.file(), file);

        tool().plan(null, false);

        assertEquals(printed(line), out.text());
        assertEquals(List.of(), jira.sent);
        assertEquals(file, Files.readString(trench));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aFileWithoutAKeyAndWhatAPushCreates")
    void aPushCreatesTheIssueOfAFileWithoutAKeyAndNamesItInTheFile(
            String rule, String file, String line, Map<String, Object> created, String named)
            throws IOException {
        Path trench = issue(TRENCH.file(), file);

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
        issue(RUNG.file(), RUNG.text());
        issue(LADDER.file(), LADDER.text());

        tool().plan(null, true);

        assertEquals(
                printed(
                        created(Issues.TASK, BUILD),
                        Issues.CREATED.formatted(key(1)),
                        created(Issues.TASK, CUT),
                        Issues.CREATED.formatted(key(2))),
                out.text());
        assertEquals(node(keyed(key(1))), parentOf(jira.sent.get(2)));
    }

    /// The parent an issue was sent with.
    private static JsonNode parentOf(StandInSite.Sent sent) {
        return sent.body().path(Field.FIELDS).path(Field.PARENT);
    }

    @Test
    void anIssueThatIsAnothersStaysAsItIsAndItsChildrenHangOnIt() throws IOException {
        String rule = Trench.RULES.name();
        issue(
                Trench.THE_GUILD.inItsFolder(),
                file(
                        header(Issues.KEY, key(9), Issues.SYNC, Pages.CHILDREN),
                        title(Trench.THE_GUILD.name())));
        issue(Trench.THE_GUILD.over(Trench.RULES), file(title(rule)));

        tool().plan(null, true);

        assertEquals(
                printed(created(Issues.TASK, rule), Issues.CREATED.formatted(key(1))), out.text());
        assertEquals(
                List.of(call(POST, Issues.ISSUE), call(PUT, Issues.PROPERTY.formatted(key(1)))),
                jira.sentTo());
        assertEquals(node(keyed(key(9))), parentOf(jira.sent.get(0)));
    }

    static Stream<Arguments> whatChangedInAFileSinceItsPush() {
        String changed = updated(key(1), DIG);
        String moat = PUMP;
        return Stream.of(
                Arguments.of(
                        "nothing: an issue as its file has no line",
                        List.of(),
                        theTrench(),
                        Issues.NOTHING),
                Arguments.of("its description", List.of(), anIssue(DIG, DEEPER), changed),
                Arguments.of(
                        "a line of its header",
                        List.of(Issues.LABELS, LABELLED),
                        theTrench(),
                        changed),
                Arguments.of(
                        "its assignee",
                        List.of(Issues.ASSIGNEE, GRETA.name()),
                        theTrench(),
                        changed),
                Arguments.of(
                        "its components",
                        List.of(Issues.COMPONENTS, OF_COMPONENTS),
                        theTrench(),
                        changed),
                Arguments.of("its parent", List.of(Issues.PARENT, key(9)), theTrench(), changed),
                Arguments.of(
                        "a link of its header",
                        List.of(BLOCKS.outward(), key(2)),
                        theTrench(),
                        changed),
                Arguments.of("its summary", List.of(), anIssue(moat, DEEP), updated(key(1), moat)));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("whatChangedInAFileSinceItsPush")
    void theStatusNamesAnIssueWhoseFileChangedSinceItsPush(
            String rule, List<String> said, List<String> issue, String line) throws IOException {
        Path trench = issue(TRENCH.file(), file(theTrench()));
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
        Path trench = issue(TRENCH.file(), file(theTrench()));
        issue(WATER.file(), WATER.text());
        pushed();
        Files.writeString(trench, file(header(Issues.KEY, key(1)), anIssue(DIG, DEEPER)));

        tool().plan(null, true);

        assertEquals(printed(updated(key(1), DIG)), out.text());
        assertEquals(
                sent(PUT, of(key(1)), theTrenchAsSent(DEEPER, List.of()).fields()),
                jira.sent.get(0));
        assertEquals(
                List.of(call(PUT, of(key(1))), call(PUT, Issues.PROPERTY.formatted(key(1)))),
                jira.sentTo());
    }

    static Stream<Arguments> aLineOfAHeaderAndTheLinksItSets() {
        return Stream.of(
                Arguments.of(
                        "the words of the outward end: the issue it names is the outward one",
                        BLOCKS.outward(),
                        key(2),
                        List.of(link(BLOCKS, key(1), key(2)))),
                Arguments.of(
                        "the words of the inward end: the issue it names is the inward one",
                        BLOCKS.inward(),
                        key(2),
                        List.of(link(BLOCKS, key(2), key(1)))),
                Arguments.of(
                        "words both ends are shown by: the issue it names is the outward one",
                        RELATES.outward(),
                        key(2),
                        List.of(link(RELATES, key(1), key(2)))),
                Arguments.of(
                        "the words in another case",
                        BLOCKS.outward().toUpperCase(Locale.ROOT),
                        key(2),
                        List.of(link(BLOCKS, key(1), key(2)))),
                Arguments.of(
                        "several issues, a space between them: a link each",
                        BLOCKS.outward(),
                        String.join(" ", key(2), key(3)),
                        List.of(link(BLOCKS, key(1), key(2)), link(BLOCKS, key(1), key(3)))));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aLineOfAHeaderAndTheLinksItSets")
    void aPushSetsTheLinksTheHeaderOfANewIssueNamesAfterItIsCreated(
            String rule, String words, String named, List<Map<String, Object>> links)
            throws IOException {
        issue(TRENCH.file(), file(header(words, named), theTrench()));

        tool().plan(null, true);

        List<String> calls = new ArrayList<>(List.of(call(POST, Issues.ISSUE)));
        links.forEach(link -> calls.add(call(POST, Issues.LINK_ISSUES)));
        calls.add(call(PUT, Issues.PROPERTY.formatted(key(1))));
        assertEquals(calls, jira.sentTo());
        assertEquals(links.stream().map(JsonFixtures::node).toList(), theLinksSet());
    }

    /// The links a push set, in the order it set them.
    private List<JsonNode> theLinksSet() {
        return jira.sent.stream()
                .filter(one -> one.path().equals(Issues.LINK_ISSUES))
                .map(StandInSite.Sent::body)
                .toList();
    }

    static Stream<Arguments> theLinksAnIssueHasAndTheOnesAPushSets() {
        Map<String, Object> blocks = link(BLOCKS, key(1), key(2));
        Map<String, Object> relates = link(RELATES, key(1), key(3));
        return Stream.of(
                Arguments.of(
                        "a link the issue has is not set again",
                        List.of(outwardTo(BLOCKS, key(2))),
                        List.of(relates)),
                Arguments.of(
                        "a link shown by the same words at both ends is there at either end",
                        List.of(inwardFrom(RELATES, key(3))),
                        List.of(blocks)),
                Arguments.of(
                        "a link to the same issue at its other end is another link",
                        List.of(inwardFrom(BLOCKS, key(2))),
                        List.of(blocks, relates)),
                Arguments.of(
                        "a link no line names stays as it is",
                        List.of(outwardTo(BLOCKS, key(9))),
                        List.of(blocks, relates)));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("theLinksAnIssueHasAndTheOnesAPushSets")
    void aPushSetsTheLinksAnIssueHasNotAndRemovesNone(
            String rule, List<Map<String, Object>> has, List<Map<String, Object>> set)
            throws IOException {
        String[] named = {Issues.KEY, key(1), BLOCKS.outward(), key(2), RELATES.outward(), key(3)};
        issue(TRENCH.file(), file(header(named), theTrench()));
        jira.answers(Issues.LINKED.formatted(key(1)), IssueFixtures.issue().links(has).fields());

        tool().plan(null, true);

        List<String> calls = new ArrayList<>(List.of(call(PUT, of(key(1)))));
        set.forEach(link -> calls.add(call(POST, Issues.LINK_ISSUES)));
        calls.add(call(PUT, Issues.PROPERTY.formatted(key(1))));
        assertEquals(calls, jira.sentTo());
        assertEquals(set.stream().map(JsonFixtures::node).toList(), theLinksSet());
    }

    @Test
    void anIssueNoPushWroteIsUpdated() throws IOException {
        issue(TRENCH.file(), file(header(Issues.KEY, key(1)), theTrench()));
        jira.refuses(GET, Issues.PROPERTY.formatted(key(1)));

        tool().plan(null, false);

        assertEquals(printed(updated(key(1), DIG)), out.text());
    }

    @Test
    void theStatusOfOneFileIsTheLineOfThatIssue() throws IOException {
        issue(TRENCH.file(), file(theTrench()));
        Path water = issue(WATER.file(), WATER.text());

        tool().plan(water, false);

        assertEquals(printed(created(Issues.TASK, PUMP)), out.text());
    }

    static Stream<Arguments> aFolderThatIsRefused() {
        String rung = file(title(CUT));
        return Stream.of(
                Arguments.of(
                        "a file without a summary",
                        Map.of(TRENCH.file(), file(DEEP)),
                        null,
                        refusal(
                                issues ->
                                        Issues.NO_SUMMARY.formatted(
                                                issues.resolve(TRENCH.file())))),
                Arguments.of(
                        "a folder without the file of its issue",
                        Map.of(RUNG.file(), rung),
                        null,
                        refusal(
                                issues ->
                                        Issues.NO_ISSUE.formatted(
                                                issues.resolve(FOLDER), md(FOLDER)))),
                Arguments.of(
                        "an assignee the file of the people does not name",
                        Map.of(
                                TRENCH.file(),
                                file(header(Issues.ASSIGNEE, OLAV.name()), theTrench())),
                        null,
                        refusal(
                                issues ->
                                        Issues.NO_ASSIGNEE.formatted(
                                                issues.resolve(TRENCH.file()),
                                                OLAV.name(),
                                                issues.resolveSibling(People.FILE)))),
                Arguments.of(
                        "an issue that is another's, without its key",
                        Map.of(
                                TRENCH.file(),
                                file(header(Issues.SYNC, Pages.CHILDREN), theTrench())),
                        null,
                        refusal(
                                issues ->
                                        Issues.HANGS_ON_NO_ISSUE.formatted(
                                                issues.resolve(TRENCH.file())))),
                Arguments.of(
                        "one file that is no issue of the folder",
                        Map.of(TRENCH.file(), file(theTrench())),
                        WATER.file(),
                        refusal(
                                issues ->
                                        Issues.NO_ISSUE_OF.formatted(
                                                issues.resolve(WATER.file()), issues))),
                Arguments.of(
                        "one file whose parent is not in Jira",
                        Map.of(LADDER.file(), LADDER.text(), RUNG.file(), rung),
                        RUNG.file(),
                        refusal(
                                issues ->
                                        Issues.PARENT_FIRST.formatted(
                                                issues.resolve(RUNG.file()),
                                                issues.resolve(LADDER.file())))),
                Arguments.of(
                        "a parent in the header of an issue in the folder of another",
                        Map.of(
                                LADDER.file(),
                                LADDER.text(),
                                RUNG.file(),
                                file(header(Issues.PARENT, key(9)), title(CUT))),
                        null,
                        refusal(
                                issues ->
                                        Issues.TWO_PARENTS.formatted(
                                                issues.resolve(RUNG.file()),
                                                issues.resolve(LADDER.file())))),
                Arguments.of(
                        "words no link of the site is shown by",
                        Map.of(TRENCH.file(), file(header(DUPLICATES, key(2)), theTrench())),
                        null,
                        refusal(
                                issues ->
                                        Issues.NO_LINK.formatted(
                                                issues.resolve(TRENCH.file()),
                                                DUPLICATES,
                                                Refused.listed(
                                                        List.of(
                                                                BLOCKS.outward(),
                                                                BLOCKS.inward(),
                                                                RELATES.outward()))))));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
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
                        "its type, status, parent, labels, assignee, components, and links, each"
                                + " as a header names it, its summary, and its description",
                        IssueFixtures.issue()
                                .summary(DIG)
                                .description(DEEP)
                                .type(STORY)
                                .status(IN_PROGRESS)
                                .parent(key(1))
                                .labels(LABELS)
                                .assignee(GRETA.shown(), GRETA.account())
                                .components(COMPONENTS)
                                .links(
                                        List.of(
                                                outwardTo(BLOCKS, key(3)),
                                                inwardFrom(RELATES, key(5)),
                                                outwardTo(BLOCKS, key(4))))
                                .fields(),
                        printed(
                                Issues.ISSUE_LINE.formatted(key(2), STORY, IN_PROGRESS),
                                Issues.PARENT_LINE.formatted(key(1)),
                                Issues.LABELS_LINE.formatted(LABELLED),
                                Issues.ASSIGNEE_LINE.formatted(GRETA.shown(), GRETA.account()),
                                Pages.SAYS.formatted(Issues.COMPONENTS, OF_COMPONENTS),
                                Pages.SAYS.formatted(
                                        BLOCKS.outward(), String.join(" ", key(3), key(4))),
                                Pages.SAYS.formatted(RELATES.inward(), key(5)),
                                "",
                                title(DIG),
                                "",
                                DEEP)),
                Arguments.of(
                        "a dash where it has no parent and no assignee, and no line for a link",
                        IssueFixtures.issue()
                                .summary(DIG)
                                .description(null)
                                .type(Issues.TASK)
                                .status(TO_DO)
                                .labels(List.of())
                                .unassigned()
                                .fields(),
                        printed(
                                Issues.ISSUE_LINE.formatted(key(2), Issues.TASK, TO_DO),
                                Issues.PARENT_LINE.formatted(Issues.NONE),
                                Issues.LABELS_LINE.formatted(""),
                                Issues.ASSIGNEE_LINE.formatted(Issues.NONE, ""),
                                Pages.SAYS.formatted(Issues.COMPONENTS, ""),
                                "",
                                title(DIG),
                                "",
                                "")));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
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
        String jql = A_JQL;
        String ofAJql = search(jql);
        String token = IssueFixtures.A_TOKEN;
        String theNext = ofTheProject + Issues.NEXT.formatted(token);
        Map<String, Object> full =
                IssueFixtures.issue()
                        .summary(DIG)
                        .type(STORY)
                        .status(IN_PROGRESS)
                        .assignee(GRETA.shown(), null)
                        .parent(key(1))
                        .priority(HIGH)
                        .updated(IssueFixtures.UPDATED_AT)
                        .labels(LABELS)
                        .keyedAs(key(2));
        Map<String, Object> sparse =
                IssueFixtures.issue()
                        .summary(PUMP)
                        .type(Issues.TASK)
                        .status(TO_DO)
                        .labels(List.of())
                        .keyedAs(key(3));
        String fullLine =
                tabbed(
                        key(2),
                        STORY,
                        IN_PROGRESS,
                        GRETA.shown(),
                        key(1),
                        HIGH,
                        IssueFixtures.UPDATED_ON,
                        LABELLED,
                        DIG);
        String sparseLine =
                tabbed(
                        key(3),
                        Issues.TASK,
                        TO_DO,
                        Issues.NONE,
                        Issues.NONE,
                        Issues.NONE,
                        "",
                        "",
                        PUMP);
        return Stream.of(
                Arguments.of(
                        "without a JQL, the issues of the project by their key, a line each",
                        null,
                        Map.of(ofTheProject, issues(null, full)),
                        List.of(ofTheProject),
                        printed(fullLine)),
                Arguments.of(
                        "the JQL that is given is asked, and a field an issue lacks is a dash",
                        jql,
                        Map.of(ofAJql, issues(null, sparse)),
                        List.of(ofAJql),
                        printed(sparseLine)),
                Arguments.of(
                        "an answer that names a next part is followed to its end",
                        null,
                        Map.of(ofTheProject, issues(token, full), theNext, issues(null, sparse)),
                        List.of(ofTheProject, theNext),
                        printed(fullLine, sparseLine)));
    }

    /// The JQL as an address holds it, typed here: that it is written so is what the test proves.
    @Test
    void aJqlGoesIntoTheAddressWithEachSpaceAsPercentTwenty() {
        assertEquals("labels%20%3D%20deep", Issues.inAnAddress(A_JQL));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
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
                        typeLine(Trench.ABOVE, Trench.EPIC_ID, Trench.EPIC, ""),
                        typeLine(Trench.LEVEL, Trench.TASK_ID, Issues.TASK, ""),
                        typeLine(Trench.LEVEL, STORY_ID, STORY, ""),
                        typeLine(
                                Trench.BELOW,
                                Trench.SUB_TASK_ID,
                                Trench.SUB_TASK,
                                Issues.SUB_TASK)),
                out.text());
    }

    private void theIssueCanGoTo(String... statuses) {
        Object[] reached =
                Stream.of(statuses)
                        .map(status -> transition(transitionTo(status), status))
                        .toArray();
        jira.answers(Issues.TRANSITIONS.formatted(key(2)), transitions(reached));
    }

    @Test
    void moveTakesTheTransitionThatLeadsToTheStatusWhateverItsCase() {
        theIssueCanGoTo(TO_DO, IN_PROGRESS);
        String typed = IN_PROGRESS.toLowerCase(Locale.ROOT);

        tool().move(key(2), typed);

        assertEquals(
                List.of(
                        sent(
                                POST,
                                Issues.TRANSITIONS.formatted(key(2)),
                                taking(transitionTo(IN_PROGRESS)))),
                jira.sent);
        assertEquals(printed(updated(key(2), typed)), out.text());
    }

    @Test
    void aStatusNoTransitionLeadsToIsRefusedWithTheOnesTheIssueCanGoTo() {
        theIssueCanGoTo(TO_DO, IN_PROGRESS);
        String done = Trench.DONE;

        Refused refused = assertThrows(Refused.class, () -> tool().move(key(2), done));

        assertEquals(
                Issues.NO_TRANSITION.formatted(
                        key(2), done, Refused.listed(List.of(TO_DO, IN_PROGRESS))),
                refused.getMessage());
        assertEquals(List.of(), jira.sent);
    }

    static Stream<Arguments> aDescriptionAndWhatIsWritten() {
        String wide = Trench.DEEP_AND_WIDE;
        String meters = Trench.METERS;
        String metres = Trench.METRES;
        return Stream.of(
                Arguments.of(
                        "append: an issue without a description gets the text",
                        null,
                        WARNING,
                        null,
                        WARNING),
                Arguments.of(
                        "append: the text is a paragraph after what is there",
                        described(DEEP),
                        WARNING,
                        null,
                        described(DEEP) + WARNING),
                Arguments.of(
                        "replace: the new text stands in every place of the text",
                        wide.formatted(meters),
                        meters,
                        metres,
                        wide.formatted(metres)));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aDescriptionAndWhatIsWritten")
    void theDescriptionOfAnIssueOfJiraIsWrittenAgain(
            String rule, String description, String text, String newText, String written) {
        theDescriptionIs(description);

        if (newText == null) {
            tool().append(key(2), text);
        } else {
            tool().replace(key(2), text, newText);
        }

        assertEquals(
                List.of(sent(PUT, of(key(2)), IssueFixtures.issue().description(written).fields())),
                jira.sent);
        assertEquals(printed(Issues.CHANGED.formatted(key(2))), out.text());
    }

    /// Jira answers the second issue with the description, null where it has none.
    private void theDescriptionIs(String description) {
        jira.answers(
                Issues.DESCRIBED.formatted(key(2)),
                IssueFixtures.issue().description(description).fields());
    }

    @Test
    void aTextTheDescriptionDoesNotHoldIsRefusedAndNothingIsWritten() {
        theDescriptionIs(DEEP);
        String yards = Trench.METRES;

        Refused refused =
                assertThrows(Refused.class, () -> tool().replace(key(2), yards, Trench.METERS));

        assertEquals(Issues.NOT_HELD.formatted(key(2), yards), refused.getMessage());
        assertEquals(List.of(), jira.sent);
    }

    @Test
    void aCommentIsTheMarkdownOfAFileAndTheIssueStaysAsItIs() throws IOException {
        tool().comment(key(2), issue(TRENCH.file(), file(theTrench())));

        theIssueGotTheComment(described(DEEP));
    }

    @Test
    void aCommentOfATextIsTheTextAsItIsWritten() {
        tool().comment(key(2), WARNING);

        theIssueGotTheComment(WARNING);
    }

    /// One comment, nothing else written, and the line of the issue with its link.
    private void theIssueGotTheComment(String body) {
        String comments = Issues.COMMENTS.formatted(key(2));
        assertEquals(List.of(sent(POST, comments, comment(body))), jira.sent);
        String link = Issues.LINK.formatted(Trench.SITE, key(2));
        assertEquals(printed(Issues.UPDATE.formatted(key(2), link)), out.text());
    }

    /// An issue as it is asked for its type and its parent.
    private static Map<String, Object> typed(String type, String parent) {
        IssueFixtures typed = IssueFixtures.issue().type(type);
        return (parent == null ? typed : typed.parent(parent)).fields();
    }

    private void theMoveIsQueuedAndEnds(Map<String, Object> queued) {
        String task = IssueFixtures.A_TASK;
        jira.answersTo(POST, Issues.MOVE, queuedAs(task));
        jira.answers(Issues.QUEUE.formatted(task), queued);
    }

    static Stream<Arguments> anIssueAndItsNewType() {
        Map<String, Object> move = move(key(2), PROJECT, STORY_ID);
        return Stream.of(
                Arguments.of(
                        "an issue of that type already is not moved",
                        STORY,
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
                        STORY,
                        key(1),
                        List.of(
                                sent(
                                        PUT,
                                        of(key(2)),
                                        IssueFixtures.issue().parent(key(1)).fields())),
                        key(1)));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("anIssueAndItsNewType")
    void retypeGivesAnIssueOfJiraTheTypeAndTheParent(
            String rule, String was, String parent, List<StandInSite.Sent> sent, String under) {
        jira.answers(Issues.TYPED.formatted(key(2)), typed(was, null), typed(STORY, parent));
        theMoveIsQueuedAndEnds(task(Issues.COMPLETE, null));

        tool().retype(key(2), STORY, parent);

        assertEquals(sent, jira.sent);
        assertEquals(printed(Issues.RETYPED.formatted(key(2), STORY, under)), out.text());
    }

    static Stream<Arguments> aMoveThatDidNotEndWell() {
        return Stream.of(
                Arguments.of("a move that failed", task(IssueFixtures.FAILED, null)),
                Arguments.of(
                        "a move that is complete and names an issue it left",
                        task(Issues.COMPLETE, object(key(2), List.of(IssueFixtures.NOT_MOVED)))));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aMoveThatDidNotEndWell")
    void aMoveThatDidNotEndWellIsRefusedWithWhatJiraAnswered(
            String rule, Map<String, Object> queued) {
        jira.answers(Issues.TYPED.formatted(key(2)), typed(Issues.TASK, null));
        theMoveIsQueuedAndEnds(queued);

        Refused refused = assertThrows(Refused.class, () -> tool().retype(key(2), STORY, null));

        assertEquals(
                Issues.MOVE_FAILED.formatted(key(2), STORY, node(queued)), refused.getMessage());
    }

    @Test
    void aTypeTheProjectDoesNotHaveIsRefusedBeforeAnythingIsSent() {
        String saga = Trench.SAGA;

        Refused refused = assertThrows(Refused.class, () -> tool().retype(key(2), saga, null));

        assertEquals(Issues.NO_TYPE.formatted(PROJECT, saga), refused.getMessage());
        assertEquals(List.of(), jira.sent);
    }
}
