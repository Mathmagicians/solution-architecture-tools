package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.Cases.BY_ITS_RULE;
import static dk.mathmagicians.archie.Gnomes.GUILD;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.TD;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.TH;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.WRITTEN_ON;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.asWideAsThePage;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.attachment;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.checksum;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.child;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.created;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.heading;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.idOf;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.layout;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.line;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.listed;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.paragraph;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.table;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.updated;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.withAnId;
import static dk.mathmagicians.archie.atlassian.FileFixtures.betweenTheMarks;
import static dk.mathmagicians.archie.atlassian.FileFixtures.drawio;
import static dk.mathmagicians.archie.atlassian.FileFixtures.file;
import static dk.mathmagicians.archie.atlassian.FileFixtures.header;
import static dk.mathmagicians.archie.atlassian.FileFixtures.image;
import static dk.mathmagicians.archie.atlassian.FileFixtures.label;
import static dk.mathmagicians.archie.atlassian.FileFixtures.md;
import static dk.mathmagicians.archie.atlassian.FileFixtures.printed;
import static dk.mathmagicians.archie.atlassian.FileFixtures.row;
import static dk.mathmagicians.archie.atlassian.FileFixtures.title;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.numbered;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.object;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.results;
import static dk.mathmagicians.archie.atlassian.StandInSite.POST;
import static dk.mathmagicians.archie.atlassian.StandInSite.PUT;
import static dk.mathmagicians.archie.atlassian.StandInSite.call;
import static dk.mathmagicians.archie.atlassian.StandInSite.sent;
import static dk.mathmagicians.archie.atlassian.Trench.A_HAT;
import static dk.mathmagicians.archie.atlassian.Trench.A_LADDER;
import static dk.mathmagicians.archie.atlassian.Trench.A_LATER_VERSION;
import static dk.mathmagicians.archie.atlassian.Trench.DEEP;
import static dk.mathmagicians.archie.atlassian.Trench.DEEPER;
import static dk.mathmagicians.archie.atlassian.Trench.DRAFT;
import static dk.mathmagicians.archie.atlassian.Trench.ELSEWHERE;
import static dk.mathmagicians.archie.atlassian.Trench.FIVE_RUNGS;
import static dk.mathmagicians.archie.atlassian.Trench.FOUR_RUNGS;
import static dk.mathmagicians.archie.atlassian.Trench.HAT;
import static dk.mathmagicians.archie.atlassian.Trench.LADDER;
import static dk.mathmagicians.archie.atlassian.Trench.OF_ANOTHER;
import static dk.mathmagicians.archie.atlassian.Trench.OF_THE_GUILD;
import static dk.mathmagicians.archie.atlassian.Trench.PAGES;
import static dk.mathmagicians.archie.atlassian.Trench.PNG;
import static dk.mathmagicians.archie.atlassian.Trench.ROOT;
import static dk.mathmagicians.archie.atlassian.Trench.SIX_RUNGS;
import static dk.mathmagicians.archie.atlassian.Trench.THE_ELSEWHERE;
import static dk.mathmagicians.archie.atlassian.Trench.THE_GUILD;
import static dk.mathmagicians.archie.atlassian.Trench.THE_HASH_OF_ANOTHER_TEXT;
import static dk.mathmagicians.archie.atlassian.Trench.THE_LADDER;
import static dk.mathmagicians.archie.atlassian.Trench.THE_TRENCH;
import static dk.mathmagicians.archie.atlassian.Trench.TRENCH;
import static dk.mathmagicians.archie.atlassian.Trench.theLadder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dk.mathmagicians.archie.Printed;
import dk.mathmagicians.archie.Refused;
import dk.mathmagicians.archie.atlassian.ConfluenceFixtures.There;
import dk.mathmagicians.archie.atlassian.Plan.Sign;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class PlanTest {

    /// names the lambda of a case, which a list of arguments cannot
    private static Consumer<There> where(Consumer<There> change) {
        return change;
    }

    private static Function<Path, String> refusal(Function<Path, String> ofThePages) {
        return ofThePages;
    }

    /// The blocks as Confluence holds them, a paragraph each.
    private static String paragraphs(String... blocks) {
        return Stream.of(blocks).map(ConfluenceFixtures::paragraph).collect(Collectors.joining());
    }

    private static List<String> fiveRungs() {
        return theLadder(FIVE_RUNGS);
    }

    /// What a plan says of the ladder that was edited in Confluence, at the version.
    private static String seen(String version) {
        return Plan.SEEN.formatted(THE_LADDER, version, Plan.DAY.format(WRITTEN_ON), LADDER);
    }

    private static String today() {
        return Plan.DAY.format(LocalDate.now());
    }

    @TempDir Path folder;

    private final Printed out = new Printed();
    private final StandInSite confluence = new StandInSite();
    private final ConfluenceFixtures there = new ConfluenceFixtures(confluence);
    private Path pages;
    private Path people;
    private Path trench;
    private Path ladder;

    @BeforeEach
    void thePagesOfTheTrench() throws IOException {
        pages = Files.createDirectory(folder.resolve(PAGES));
        people = Files.writeString(folder.resolve(People.FILE), Trench.people());
        trench = page(TRENCH, file(title(THE_TRENCH)));
        ladder = page(md(A_LADDER, A_LADDER), file(fiveRungs()));
    }

    private Path page(String name, String content) throws IOException {
        Path file = pages.resolve(name);
        Files.createDirectories(file.getParent());
        return Files.writeString(file, content);
    }

    private Plan plan(Push push, boolean force) {
        Storage storage = new Storage(pages, people, "", null, Trench.SIZES);
        return new Plan(confluence, storage, pages, ROOT, DRAFT, out.stream(), push, force);
    }

    private Plan status() {
        return plan(null, false);
    }

    private Push push() {
        return new Push(confluence, Trench.MESSAGE, "");
    }

    private Pull pull() {
        return new Pull(confluence, people, Trench.SITE, Trench.SIZES);
    }

    /// Confluence has the page under the parent, as a push of the file left it.
    private There pushed(String id, String parent, Path file) {
        return there.has(id, parent, Pages.title(file), status().hash(file, Plan.images(file)));
    }

    /// The trench and the ladder under it, as a push of their files left them, and a page no file
    /// names beside the ladder.
    private There theTrenchAsPushed() {
        pushed(ROOT, "", trench);
        there.has(ELSEWHERE, ROOT, THE_ELSEWHERE, null);
        return pushed(LADDER, ROOT, ladder);
    }

    private void inConfluence() {
        there.answer();
    }

    @Test
    void theTreeConfluenceHasIsListedEachPageUnderItsParentWithTheSignOfOneNoFileNames() {
        theTrenchAsPushed();
        inConfluence();

        status().tree(null);

        assertEquals(
                printed(
                        listed(Sign.SAME, 0, ROOT, THE_TRENCH),
                        listed(Sign.NOT_OURS, 1, ELSEWHERE, THE_ELSEWHERE),
                        listed(Sign.SAME, 1, LADDER, THE_LADDER)),
                out.text());
        assertEquals(List.of(), confluence.sent);
    }

    @Test
    void theTreeOfOneFileIsItsPageAndWhatConfluenceHasBelowIt() {
        theTrenchAsPushed();
        String rung = "400";
        String aRung = THE_LADDER + " | A Rung";
        there.has(rung, LADDER, aRung, null);
        inConfluence();

        status().tree(ladder);

        assertEquals(
                printed(
                        listed(Sign.SAME, 0, LADDER, THE_LADDER),
                        listed(Sign.NOT_OURS, 1, rung, aRung)),
                out.text());
        assertEquals(List.of(), confluence.sent);
    }

    @Test
    void theTreeOfAFileWhosePageConfluenceDoesNotHaveIsRefused() {
        pushed(ROOT, "", trench);
        inConfluence();

        Refused refused = assertThrows(Refused.class, () -> status().tree(ladder));

        assertEquals(Plan.NOT_THERE_YET.formatted(ladder), refused.getMessage());
    }

    static Stream<Arguments> aPageAndWhereItsDayGoes() {
        String day = "2026-12-14";
        String text = paragraph(FIVE_RUNGS);
        String status = ConfluenceFixtures.row(TD, "Status", DRAFT);
        String headed = ConfluenceFixtures.row(TH, "Status", DRAFT);
        return Stream.of(
                Arguments.of(
                        "a page that opens with text says the day in its first line",
                        day,
                        text,
                        updated(day) + text),
                Arguments.of(
                        "the table a page opens with gets the day as its last row",
                        day,
                        table(status),
                        table(status, updated(TD, day))),
                Arguments.of(
                        "a table whose first column is its header gets the day under a header",
                        day,
                        table(headed),
                        table(headed, updated(TH, day))),
                Arguments.of(
                        "a table further down gets no day",
                        day,
                        table(status) + text + table(status),
                        table(status, updated(TD, day)) + text + table(status)),
                Arguments.of(
                        "a mirrored file says the day it was generated",
                        day,
                        paragraph("GENERATED " + Plan.GENERATED),
                        updated(day) + paragraph("GENERATED " + day)),
                Arguments.of(
                        "a page in a layout says the day in the first line of its first cell",
                        day,
                        layout(asWideAsThePage(heading("The ladder"))),
                        layout(asWideAsThePage(updated(day) + heading("The ladder")))),
                Arguments.of(
                        "the table the first cell of a layout opens with gets the day",
                        day,
                        layout(asWideAsThePage(table(status))),
                        layout(asWideAsThePage(table(status, updated(TD, day))))));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aPageAndWhereItsDayGoes")
    void theDayAPageIsWrittenGoesIntoItsStorageFormat(
            String rule, String day, String storage, String dated) {
        assertEquals(dated, Plan.stamped(storage, day));
    }

    static Stream<Arguments> aFileAndTheStatusOfItsPage() {
        return Stream.of(
                Arguments.of("the row Status says it", row("Status", "In review"), "In review"),
                Arguments.of(
                        "in the words Confluence shows it by, whatever its case",
                        row("status", "in REVIEW"),
                        "In review"),
                Arguments.of("a bold word is the word", row("Status", "**Decided**"), "Decided"),
                Arguments.of(
                        "a status label is the word in it",
                        row("Status", label("DECIDED", "#D3F1A7")),
                        "Decided"),
                Arguments.of("another word is taken as written", row("Status", "Parked"), "Parked"),
                Arguments.of("an empty cell is the default", row("Status", ""), DRAFT),
                Arguments.of("a file without the row has the default", FIVE_RUNGS, DRAFT));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aFileAndTheStatusOfItsPage")
    void theStatusOfAPageIsWhatTheRowStatusOfItsFileSays(String rule, String line, String status)
            throws IOException {
        Files.writeString(ladder, file(fiveRungs(), "", line));

        assertEquals(status, Plan.status(ladder, DRAFT));
    }

    static Stream<Arguments> aPageInConfluenceAndItsLine() {
        return Stream.of(
                Arguments.of(
                        "a page as its file has no line, and a page no file names has none",
                        where(page -> {}),
                        printed(Plan.NOTHING)),
                Arguments.of(
                        "another hash, the file changed since its push: updated",
                        where(page -> page.hash = THE_HASH_OF_ANOTHER_TEXT),
                        printed(line(Sign.UPDATE, THE_LADDER))),
                Arguments.of(
                        "under another parent: moved",
                        where(page -> page.parent = ELSEWHERE),
                        printed(line(Sign.MOVE, THE_LADDER))),
                Arguments.of(
                        "in another status: it gets the status of the file",
                        where(page -> page.state = "Decided"),
                        printed(line(Sign.STATUS, THE_LADDER, DRAFT))),
                Arguments.of(
                        "another version than the push wrote: edited in Confluence",
                        where(page -> page.version = "4"),
                        printed(line(Sign.EDITED, seen("4")))),
                Arguments.of(
                        "edited in Confluence and changed in its file: edited, and no other line",
                        where(
                                page -> {
                                    page.version = "4";
                                    page.hash = THE_HASH_OF_ANOTHER_TEXT;
                                    page.state = "Decided";
                                }),
                        printed(line(Sign.EDITED, seen("4")))),
                Arguments.of(
                        "a push that kept no version, and left its message: not edited",
                        where(page -> page.written = null),
                        printed(Plan.NOTHING)),
                Arguments.of(
                        "a push that kept no version, and the page at its first: not edited",
                        where(
                                page -> {
                                    page.written = null;
                                    page.message = "";
                                    page.version = "1";
                                }),
                        printed(Plan.NOTHING)),
                Arguments.of(
                        "a push that kept no version, and a later one of another message: edited",
                        where(
                                page -> {
                                    page.written = null;
                                    page.message = "a typo";
                                }),
                        printed(line(Sign.EDITED, seen("3")))),
                Arguments.of(
                        "a page no push wrote: edited in Confluence",
                        where(
                                page -> {
                                    page.written = null;
                                    page.hash = null;
                                    page.version = "1";
                                }),
                        printed(line(Sign.EDITED, seen("1")))),
                Arguments.of(
                        "what is no page, a folder or a whiteboard of that title: created",
                        where(page -> page.type = "whiteboard"),
                        created(THE_LADDER)));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aPageInConfluenceAndItsLine")
    void theStatusSaysWhatAPushChangesAndWritesNothing(
            String rule, Consumer<There> change, String printed) throws IOException {
        change.accept(theTrenchAsPushed());
        inConfluence();

        status().print(null);

        assertEquals(printed, out.text());
        assertEquals(List.of(), confluence.sent);
        assertEquals(file(fiveRungs()), Files.readString(ladder));
    }

    @Test
    void aPageEditedInConfluenceIsOneAPushStopsOn() {
        theTrenchAsPushed().version = "4";
        inConfluence();
        Plan plan = status();

        plan.print(null);

        assertEquals(List.of(seen("4")), plan.edited());
    }

    @Test
    void aFileConfluenceHasNoPageForIsCreatedWithTheImagesItNames() throws IOException {
        pushed(ROOT, "", trench);
        inConfluence();
        page(A_LADDER + "/" + HAT, PNG);
        Files.writeString(ladder, file(fiveRungs(), "", image(A_HAT, HAT)));

        status().print(null);

        assertEquals(
                printed(
                        line(Sign.CREATE, THE_LADDER),
                        line(Sign.ATTACH, THE_LADDER, HAT),
                        line(Sign.STATUS, THE_LADDER, DRAFT)),
                out.text());
        assertEquals(List.of(), confluence.attached);
    }

    @Test
    void aPageWhoseImageChangedIsUpdatedAndItsImageAttached() throws IOException {
        Path hat = page(A_LADDER + "/" + HAT, PNG);
        Files.writeString(ladder, file(fiveRungs(), "", image(A_HAT, HAT)));
        theTrenchAsPushed();
        inConfluence();
        Files.writeString(hat, "another png");

        status().print(null);

        assertEquals(
                printed(line(Sign.UPDATE, THE_LADDER), line(Sign.ATTACH, THE_LADDER, HAT)),
                out.text());
    }

    @Test
    void aPageIsFoundByTheIdItsHeaderNamesWhenItsTitleIsAnother() throws IOException {
        Files.writeString(ladder, file(header(Pages.ID, LADDER), fiveRungs()));
        theTrenchAsPushed().title = "Trench | The Stairs";
        inConfluence();

        status().print(null);

        assertEquals(printed(line(Sign.UPDATE, THE_LADDER)), out.text());
    }

    @Test
    void theChildrenOfAPageAreReadToTheEndOfTheirList() {
        theTrenchAsPushed();
        inConfluence();
        String first = Plan.CHILDREN.formatted(ROOT);
        String next = first + "&cursor=next";
        confluence.answers(first, object("results", List.of(), "_links", object("next", next)));
        confluence.answers(next, results(child(LADDER, THE_LADDER, "page")));

        status().print(null);

        assertEquals(printed(Plan.NOTHING), out.text());
    }

    @Test
    void thePageOfOneFileIsPlannedAlone() {
        pushed(ROOT, "", trench).hash = THE_HASH_OF_ANOTHER_TEXT;
        pushed(LADDER, ROOT, ladder).state = "Decided";
        inConfluence();

        status().print(ladder);

        assertEquals(printed(line(Sign.STATUS, THE_LADDER, DRAFT)), out.text());
    }

    static Stream<Arguments> aTreeThatIsRefused() {
        String rung = "Trench | The Rung";
        return Stream.of(
                Arguments.of(
                        "a header that names a page Confluence has not under the root",
                        Map.of("ladder/ladder.md", file(header(Pages.ID, "999"), fiveRungs())),
                        null,
                        refusal(
                                pages ->
                                        Plan.NO_SUCH_PAGE.formatted(
                                                pages.resolve("ladder/ladder.md"), "999"))),
                Arguments.of(
                        "a page that is another's, without its id",
                        Map.of(
                                "guild/guild.md",
                                file(header(Pages.SYNC, Pages.CHILDREN), title("Guild"))),
                        null,
                        refusal(
                                pages ->
                                        Plan.HANGS_ON_NO_PAGE.formatted(
                                                pages.resolve("guild/guild.md")))),
                Arguments.of(
                        "one file that is no page of the folder",
                        Map.of(),
                        "ladder/rung.md",
                        refusal(
                                pages ->
                                        Plan.NO_PAGE_OF.formatted(
                                                pages.resolve("ladder/rung.md"), pages))),
                Arguments.of(
                        "one file whose parent is not in Confluence",
                        Map.of("ladder/rung.md", file(title(rung))),
                        "ladder/rung.md",
                        refusal(
                                pages ->
                                        Plan.PARENT_FIRST.formatted(
                                                rung,
                                                THE_LADDER,
                                                pages.resolve("ladder/ladder.md")))));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aTreeThatIsRefused")
    void aPlanIsRefusedWithTheFileAndWhatItLacks(
            String rule, Map<String, String> files, String only, Function<Path, String> message)
            throws IOException {
        for (Map.Entry<String, String> file : files.entrySet()) {
            page(file.getKey(), file.getValue());
        }
        pushed(ROOT, "", trench);
        inConfluence();
        Path one = only == null ? null : pages.resolve(only);

        Refused refused = assertThrows(Refused.class, () -> plan(push(), false).print(one));

        assertEquals(message.apply(pages), refused.getMessage());
        assertEquals(List.of(), confluence.sent);
    }

    @Test
    void aPushOfPagesThatAreAsTheFilesSendsNothing() {
        theTrenchAsPushed();
        inConfluence();

        plan(push(), false).print(null);

        assertEquals(printed(Plan.NOTHING), out.text());
        assertEquals(List.of(), confluence.sent);
    }

    @Test
    void aPushCreatesThePageUnderItsParentNamesItInTheFileAndRemembersWhatItWrote()
            throws IOException {
        String id = "201";
        pushed(ROOT, "", trench);
        inConfluence();
        confluence.answersTo(POST, Plan.PAGES, object("id", id));
        String before = today();

        plan(push(), false).print(null);

        assertEquals(created(THE_LADDER), out.text());
        StandInSite.Sent created = confluence.sent.get(0);
        assertEquals(Trench.SPACE, created.body().path("spaceId").asString());
        assertEquals(ROOT, created.body().path("parentId").asString());
        assertEquals(THE_LADDER, created.body().path("title").asString());
        // the day of the run, and the next one where the run passes midnight
        String written = created.body().path("body").path("value").asString();
        assertTrue(
                Stream.of(before, today())
                        .anyMatch(day -> written.equals(updated(day) + paragraph(FIVE_RUNGS))),
                written);
        String property = call(POST, Plan.PROPERTIES.formatted(id));
        assertEquals(
                List.of(
                        call(POST, Plan.PAGES),
                        call(PUT, Push.STATE.formatted(id)),
                        property,
                        property,
                        property,
                        property),
                confluence.sentTo());
        assertEquals(file(header(Pages.ID, id), fiveRungs()), Files.readString(ladder));
    }

    static Stream<Arguments> aPageThatChangedAndTheVersionThatIsWritten() {
        return Stream.of(
                Arguments.of(
                        "a page whose file changed is written as the version after its own",
                        where(page -> page.hash = THE_HASH_OF_ANOTHER_TEXT),
                        false,
                        4,
                        List.of(Plan.HASH)),
                Arguments.of(
                        "forced, a page that was edited in Confluence is written over",
                        where(
                                page -> {
                                    page.hash = THE_HASH_OF_ANOTHER_TEXT;
                                    page.version = "7";
                                }),
                        true,
                        8,
                        List.of(Plan.HASH, Plan.WRITTEN)),
                Arguments.of(
                        "forced, it is written over where its file is as the last push left it",
                        where(page -> page.version = "7"),
                        true,
                        8,
                        List.of(Plan.WRITTEN)));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aPageThatChangedAndTheVersionThatIsWritten")
    void aPushWritesAPageThatChangedAndRemembersWhatItWrote(
            String rule, Consumer<There> change, boolean force, int version, List<String> kept) {
        change.accept(theTrenchAsPushed());
        inConfluence();

        plan(push(), force).print(null);

        assertEquals(printed(line(Sign.UPDATE, THE_LADDER)), out.text());
        assertEquals(version, confluence.sent.get(0).body().path("version").path("number").asInt());
        // a property is written where the push changed it: the hash, and the version it found
        assertEquals(
                Stream.concat(
                                Stream.of(Plan.PAGE.formatted(LADDER)),
                                kept.stream()
                                        .map(
                                                key ->
                                                        Push.PROPERTY.formatted(
                                                                LADDER, idOf(key, LADDER))))
                        .map(path -> call(PUT, path))
                        .toList(),
                confluence.sentTo());
    }

    /// The ladder as Confluence holds it since a push of an older file: written on the day of the
    /// stand-in, with the elements.
    private There theLadderHolds(String... elements) {
        There page = theTrenchAsPushed();
        page.hash = "of an older file";
        page.storage = updated(Plan.DAY.format(WRITTEN_ON)) + String.join("", elements);
        return page;
    }

    /// Where Confluence keeps the hash of the ladder.
    private static String theHashOfTheLadder() {
        return Push.PROPERTY.formatted(LADDER, idOf(Plan.HASH, LADDER));
    }

    @Test
    void aPageThatSaysWhatItsFileSaysHasNoLineThoughItsHashIsOfAnOlderFile() {
        theLadderHolds(withAnId(paragraph(FIVE_RUNGS)));
        inConfluence();

        status().print(null);

        assertEquals(printed(Plan.NOTHING), out.text());
    }

    @Test
    void aPushOfAPageThatSaysWhatItsFileSaysWritesNoVersionOfIt() {
        theLadderHolds(withAnId(paragraph(FIVE_RUNGS)));
        inConfluence();

        plan(push(), false).print(null);

        // the hash of the file is remembered, and the page is not sent
        assertEquals(List.of(call(PUT, theHashOfTheLadder())), confluence.sentTo());
    }

    @Test
    void aPushWritesTheLineThatChangedAndLeavesTheRestAsConfluenceHoldsIt() throws IOException {
        String fourHold = withAnId(paragraph("Four hold."));
        theLadderHolds(
                withAnId(paragraph(FIVE_RUNGS)), fourHold, withAnId(paragraph("One is loose.")));
        inConfluence();
        Files.writeString(ladder, file(fiveRungs(), "", "Four hold.", "", "All hold."));

        plan(push(), false).print(null);

        assertEquals(printed(line(Sign.UPDATE, THE_LADDER)), out.text());
        String written = confluence.sent.get(0).body().path("body").path("value").asString();
        assertTrue(written.contains(fourHold + paragraph("All hold.")), written);
        assertFalse(written.contains("One is loose."), written);
    }

    @Test
    void forcedAPushWritesOverWhatAColleagueWroteAndLeavesTheRestAsConfluenceHoldsIt()
            throws IOException {
        String fourHold = withAnId(paragraph("Four hold."));
        String theirs = "A colleague was here.";
        There page =
                theLadderHolds(
                        withAnId(paragraph(FIVE_RUNGS)), fourHold, withAnId(paragraph(theirs)));
        page.version = "7";
        inConfluence();
        Files.writeString(ladder, file(fiveRungs(), "", "Four hold."));

        plan(push(), true).print(null);

        assertEquals(printed(line(Sign.UPDATE, THE_LADDER)), out.text());
        String written = confluence.sent.get(0).body().path("body").path("value").asString();
        assertTrue(written.endsWith(fourHold), written);
        assertFalse(written.contains(theirs), written);
    }

    /// The ladder shows the hat. Confluence holds the page with the text, and the hat as an
    /// attachment that was sent from a file of the checksum.
    private void theLadderShowsTheHat(String held, String checksum) throws IOException {
        page(A_LADDER + "/" + HAT, PNG);
        Files.writeString(ladder, file(fiveRungs(), "", image(A_HAT, HAT)));
        theLadderHolds(
                withAnId(paragraph(held)),
                withAnId(paragraph(ConfluenceFixtures.image(A_HAT, HAT))));
        inConfluence();
        confluence.answers(Push.ATTACHMENTS.formatted(LADDER), results(attachment(HAT, checksum)));
    }

    @Test
    void anImageThePageHoldsAsItsFileIsIsNotAttachedAgainWhereALineOfThePageChanges()
            throws IOException {
        theLadderShowsTheHat(FOUR_RUNGS, checksum(PNG));

        plan(push(), false).print(null);

        assertEquals(printed(line(Sign.UPDATE, THE_LADDER)), out.text());
        assertEquals(List.of(), confluence.attached);
    }

    @Test
    void anImageWhoseFileChangedIsAttachedAndThePageThatSaysTheSameGetsNoVersion()
            throws IOException {
        theLadderShowsTheHat(FIVE_RUNGS, checksum("an older png"));

        plan(push(), false).print(null);

        assertEquals(
                printed(line(Sign.UPDATE, THE_LADDER), line(Sign.ATTACH, THE_LADDER, HAT)),
                out.text());
        assertEquals(
                List.of(HAT),
                confluence.attached.stream().map(StandInSite.Attached::name).toList());
        assertEquals(List.of(call(PUT, theHashOfTheLadder())), confluence.sentTo());
    }

    @Test
    void aDrawingThatIsNeitherOnThePageNorBesideItStopsThePlanBeforeAPageIsWritten()
            throws IOException {
        String drawing = "The ladder-17.drawio";
        Files.writeString(ladder, file(fiveRungs(), "", drawio(drawing)));
        theLadderHolds(withAnId(paragraph(FIVE_RUNGS)));
        inConfluence();

        Refused refused = assertThrows(Refused.class, () -> plan(push(), false).print(null));

        assertEquals(Push.NO_DRAWING.formatted(ladder, drawing), refused.getMessage());
        assertEquals(List.of(), confluence.sent);
    }

    @Test
    void aPushGivesAPageTheStatusOfItsFile() {
        theTrenchAsPushed().state = "Decided";
        inConfluence();

        plan(push(), false).print(null);

        assertEquals(
                List.of(
                        sent(
                                PUT,
                                Push.STATE.formatted(LADDER),
                                object("name", DRAFT, "color", Push.COLOURS.get(DRAFT)))),
                confluence.sent);
    }

    /// The trench as pushed, and the folder of the guild beside it: its page hangs on the page of
    /// another, which stays as it is.
    private Path theGuildHangsOnAPageOfAnother() throws IOException {
        Path guild =
                page(
                        md(GUILD, GUILD),
                        file(
                                header(Pages.ID, THE_GUILD, Pages.SYNC, Pages.CHILDREN),
                                title(OF_THE_GUILD)));
        theTrenchAsPushed();
        there.has(THE_GUILD, "", OF_ANOTHER, null);
        return guild;
    }

    @Test
    void aPageThatIsAnothersStaysAsItIsAndItsChildrenHangOnIt() throws IOException {
        String rules = OF_THE_GUILD + " | The Rules";
        theGuildHangsOnAPageOfAnother();
        page(md(GUILD, "rules"), file(title(rules)));
        inConfluence();
        confluence.answersTo(POST, Plan.PAGES, object("id", "501"));

        plan(push(), false).print(null);

        assertEquals(created(rules), out.text());
        assertEquals(THE_GUILD, confluence.sent.get(0).body().path("parentId").asString());
        assertTrue(
                confluence.sentTo().stream().noneMatch(sent -> sent.contains("/" + THE_GUILD)),
                confluence.sentTo().toString());
    }

    @Test
    void theTreeUnderAPageOfAnotherIsListedAndNothingIsSent() throws IOException {
        String tracker = "502";
        String aTracker = OF_ANOTHER + " | A Tracker";
        Path guild = theGuildHangsOnAPageOfAnother();
        there.has(tracker, THE_GUILD, aTracker, null);
        inConfluence();

        status().tree(guild);

        assertEquals(
                printed(
                        listed(Sign.SAME, 0, THE_GUILD, OF_ANOTHER),
                        listed(Sign.NOT_OURS, 1, tracker, aTracker)),
                out.text());
        assertEquals(List.of(), confluence.sent);
    }

    /// The ladder as a push wrote it, in the storage format, and as a colleague edited it in
    /// Confluence since, a version later.
    private void theLadderWasEditedInConfluence(String pushed, String edited) {
        There page = theTrenchAsPushed();
        page.version = A_LATER_VERSION;
        page.storage = edited;
        there.atVersion(LADDER, page.written, pushed);
        inConfluence();
    }

    @Test
    void aPullWritesAPageEditedInConfluenceIntoItsFileAndKeepsItsVersion() throws IOException {
        theLadderWasEditedInConfluence(paragraph(FIVE_RUNGS), paragraph(SIX_RUNGS));

        status().pull(pull(), null);

        assertEquals(printed(line(Sign.PULLED, seen(A_LATER_VERSION))), out.text());
        assertEquals(file(theLadder(SIX_RUNGS)), Files.readString(ladder));
        String written = idOf(Plan.WRITTEN, LADDER);
        assertEquals(
                List.of(
                        sent(
                                PUT,
                                Push.PROPERTY.formatted(LADDER, written),
                                object(
                                        "key",
                                        Plan.WRITTEN,
                                        "value",
                                        A_LATER_VERSION,
                                        "version",
                                        numbered(2)))),
                confluence.sent);
    }

    @Test
    void aPullKeepsABlockOnlyTheFileChangedBesideTheBlockEditedInConfluence() throws IOException {
        Files.writeString(ladder, file(theLadder(FOUR_RUNGS, DEEP)));
        theLadderWasEditedInConfluence(
                paragraphs(FIVE_RUNGS, DEEP), paragraphs(FIVE_RUNGS, DEEPER));
        Plan plan = status();

        plan.pull(pull(), null);

        assertEquals(file(theLadder(FOUR_RUNGS, DEEPER)), Files.readString(ladder));
        assertEquals(List.of(), plan.marked());
    }

    @Test
    void aPullOfABlockEditedInBothPlacesLeavesBothBetweenTheMarksAndNamesTheFile()
            throws IOException {
        Files.writeString(ladder, file(theLadder(FOUR_RUNGS)));
        theLadderWasEditedInConfluence(paragraph(FIVE_RUNGS), paragraph(SIX_RUNGS));
        Plan plan = status();

        plan.pull(pull(), null);

        assertEquals(
                file(theLadder(betweenTheMarks(FOUR_RUNGS, SIX_RUNGS))), Files.readString(ladder));
        assertEquals(List.of(ladder), plan.marked());
    }

    static Stream<Arguments> aPageNoPullBrings() {
        return Stream.of(
                Arguments.of(
                        "a page whose file changed, and that no one edited in Confluence",
                        where(page -> page.hash = THE_HASH_OF_ANOTHER_TEXT)),
                Arguments.of(
                        "a file Confluence has no page for",
                        where(page -> page.type = "whiteboard")));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aPageNoPullBrings")
    void aPullLeavesAFileWhosePageWasNotEditedInConfluence(String rule, Consumer<There> change)
            throws IOException {
        There page = theTrenchAsPushed();
        page.storage = paragraph(SIX_RUNGS);
        change.accept(page);
        inConfluence();

        status().pull(pull(), null);

        assertEquals(printed(Plan.NOTHING_TO_PULL), out.text());
        assertEquals(file(fiveRungs()), Files.readString(ladder));
        assertEquals(List.of(), confluence.sent);
    }

    @Test
    void aDiffShowsALineOfConfluenceThatGoesAndTheLineOfTheFileThatComes() {
        theTrenchAsPushed().storage = paragraph(SIX_RUNGS);
        inConfluence();

        status().diff(pull(), null);

        assertTrue(out.text().contains("-" + SIX_RUNGS), out.text());
        assertTrue(out.text().contains("+" + FIVE_RUNGS), out.text());
        assertEquals(List.of(), confluence.sent);
    }
}
