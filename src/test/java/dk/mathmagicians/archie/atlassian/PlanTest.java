package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.Cases.BY_ITS_RULE;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.A_WHITEBOARD;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.TD;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.TH;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.THAT_DAY;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.WRITTEN_ON;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.asWideAsThePage;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.attachment;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.checksum;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.child;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.contents;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.created;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.createdAs;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.goingOn;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.heading;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.idOf;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.inColour;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.isTo;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.layout;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.line;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.listed;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.paragraph;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.storageOf;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.table;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.theContentsLostIn;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.theNextPart;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.toKeep;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.updated;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.versionOf;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.withAnId;
import static dk.mathmagicians.archie.atlassian.FileFixtures.betweenTheMarks;
import static dk.mathmagicians.archie.atlassian.FileFixtures.comes;
import static dk.mathmagicians.archie.atlassian.FileFixtures.drawio;
import static dk.mathmagicians.archie.atlassian.FileFixtures.file;
import static dk.mathmagicians.archie.atlassian.FileFixtures.goes;
import static dk.mathmagicians.archie.atlassian.FileFixtures.header;
import static dk.mathmagicians.archie.atlassian.FileFixtures.image;
import static dk.mathmagicians.archie.atlassian.FileFixtures.label;
import static dk.mathmagicians.archie.atlassian.FileFixtures.printed;
import static dk.mathmagicians.archie.atlassian.FileFixtures.row;
import static dk.mathmagicians.archie.atlassian.FileFixtures.title;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.results;
import static dk.mathmagicians.archie.atlassian.StandInSite.POST;
import static dk.mathmagicians.archie.atlassian.StandInSite.PUT;
import static dk.mathmagicians.archie.atlassian.StandInSite.call;
import static dk.mathmagicians.archie.atlassian.StandInSite.sent;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.anchor;
import static dk.mathmagicians.archie.atlassian.StorageFixtures.ofTheEditor;
import static dk.mathmagicians.archie.atlassian.Trench.ALL_HOLD;
import static dk.mathmagicians.archie.atlassian.Trench.A_HAT;
import static dk.mathmagicians.archie.atlassian.Trench.A_LATER_VERSION;
import static dk.mathmagicians.archie.atlassian.Trench.A_TYPO;
import static dk.mathmagicians.archie.atlassian.Trench.DECIDED;
import static dk.mathmagicians.archie.atlassian.Trench.DEEP;
import static dk.mathmagicians.archie.atlassian.Trench.DEEPER;
import static dk.mathmagicians.archie.atlassian.Trench.DRAFT;
import static dk.mathmagicians.archie.atlassian.Trench.ELSEWHERE;
import static dk.mathmagicians.archie.atlassian.Trench.FIVE_RUNGS;
import static dk.mathmagicians.archie.atlassian.Trench.FOUR_HOLD;
import static dk.mathmagicians.archie.atlassian.Trench.FOUR_RUNGS;
import static dk.mathmagicians.archie.atlassian.Trench.HAT;
import static dk.mathmagicians.archie.atlassian.Trench.IN_REVIEW;
import static dk.mathmagicians.archie.atlassian.Trench.LADDER;
import static dk.mathmagicians.archie.atlassian.Trench.NO_SUCH_PAGE;
import static dk.mathmagicians.archie.atlassian.Trench.OF_ANOTHER;
import static dk.mathmagicians.archie.atlassian.Trench.ONE_IS_LOOSE;
import static dk.mathmagicians.archie.atlassian.Trench.PAGES;
import static dk.mathmagicians.archie.atlassian.Trench.PARKED;
import static dk.mathmagicians.archie.atlassian.Trench.PNG;
import static dk.mathmagicians.archie.atlassian.Trench.ROOT;
import static dk.mathmagicians.archie.atlassian.Trench.RULES;
import static dk.mathmagicians.archie.atlassian.Trench.RUNG;
import static dk.mathmagicians.archie.atlassian.Trench.SIX_RUNGS;
import static dk.mathmagicians.archie.atlassian.Trench.STATUS_ROW;
import static dk.mathmagicians.archie.atlassian.Trench.THE_FIRST_VERSION;
import static dk.mathmagicians.archie.atlassian.Trench.THE_GUILD;
import static dk.mathmagicians.archie.atlassian.Trench.THE_HASH_OF_ANOTHER_TEXT;
import static dk.mathmagicians.archie.atlassian.Trench.THE_PUSHED_VERSION;
import static dk.mathmagicians.archie.atlassian.Trench.THE_RUNG;
import static dk.mathmagicians.archie.atlassian.Trench.TRACKER;
import static dk.mathmagicians.archie.atlassian.Trench.TRENCH;
import static dk.mathmagicians.archie.atlassian.Trench.WHY;
import static dk.mathmagicians.archie.atlassian.Trench.WHY_UPWARDS;
import static dk.mathmagicians.archie.atlassian.Trench.theLadder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dk.mathmagicians.archie.Printed;
import dk.mathmagicians.archie.Refused;
import dk.mathmagicians.archie.atlassian.ConfluenceFixtures.There;
import dk.mathmagicians.archie.atlassian.InConfluence.Field;
import dk.mathmagicians.archie.atlassian.Plan.Sign;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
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
        return Plan.SEEN.formatted(
                LADDER.title(), version, Plan.DAY.format(WRITTEN_ON), LADDER.id());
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
        trench = page(TRENCH.file(), file(title(TRENCH.title())));
        ladder = page(LADDER.inItsFolder(), file(fiveRungs()));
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

    /// Confluence has the page under its parent, as a push of the file left it.
    private There pushed(Trench.Page page, Path file) {
        return there.has(
                page.id(),
                page.parent(),
                Pages.title(file),
                status().hash(file, Plan.images(file)));
    }

    /// The trench and the ladder under it, as a push of their files left them, and a page no file
    /// names beside the ladder.
    private There theTrenchAsPushed() {
        pushed(TRENCH, trench);
        there.has(ELSEWHERE);
        return pushed(LADDER, ladder);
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
                        listed(Sign.SAME, 0, TRENCH),
                        listed(Sign.NOT_OURS, 1, ELSEWHERE),
                        listed(Sign.SAME, 1, LADDER)),
                out.text());
        assertEquals(List.of(), confluence.sent);
    }

    @Test
    void theTreeOfOneFileIsItsPageAndWhatConfluenceHasBelowIt() {
        theTrenchAsPushed();
        there.has(RUNG);
        inConfluence();

        status().tree(ladder);

        assertEquals(
                printed(listed(Sign.SAME, 0, LADDER), listed(Sign.NOT_OURS, 1, RUNG)), out.text());
        assertEquals(List.of(), confluence.sent);
    }

    @Test
    void theTreeOfAFileWhosePageConfluenceDoesNotHaveIsRefused() {
        pushed(TRENCH, trench);
        inConfluence();

        Refused refused = assertThrows(Refused.class, () -> status().tree(ladder));

        assertEquals(Plan.NOT_THERE_YET.formatted(ladder), refused.getMessage());
    }

    static Stream<Arguments> aPageAndWhereItsDayGoes() {
        String day = THAT_DAY;
        String text = paragraph(FIVE_RUNGS);
        String status = ConfluenceFixtures.row(TD, STATUS_ROW, DRAFT);
        String headed = ConfluenceFixtures.row(TH, STATUS_ROW, DRAFT);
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
                        paragraph(FIVE_RUNGS + Plan.GENERATED),
                        updated(day) + paragraph(FIVE_RUNGS + day)),
                Arguments.of(
                        "a page in a layout says the day in the first line of its first cell",
                        day,
                        layout(asWideAsThePage(heading(LADDER.name()))),
                        layout(asWideAsThePage(updated(day) + heading(LADDER.name())))),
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
                Arguments.of("the row Status says it", row(STATUS_ROW, IN_REVIEW), IN_REVIEW),
                Arguments.of(
                        "in the words Confluence shows it by, whatever its case",
                        row(
                                STATUS_ROW.toLowerCase(Locale.ROOT),
                                IN_REVIEW.toUpperCase(Locale.ROOT)),
                        IN_REVIEW),
                Arguments.of(
                        "a bold word is the word",
                        row(STATUS_ROW, FileFixtures.bold(DECIDED)),
                        DECIDED),
                Arguments.of(
                        "a status label is the word in it",
                        row(
                                STATUS_ROW,
                                label(DECIDED.toUpperCase(Locale.ROOT), Push.COLOURS.get(DECIDED))),
                        DECIDED),
                Arguments.of("another word is taken as written", row(STATUS_ROW, PARKED), PARKED),
                Arguments.of("an empty cell is the default", row(STATUS_ROW, ""), DRAFT),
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
                        printed(line(Sign.UPDATE, LADDER.title()))),
                Arguments.of(
                        "under another parent: moved",
                        where(page -> page.parent = ELSEWHERE.id()),
                        printed(line(Sign.MOVE, LADDER.title()))),
                Arguments.of(
                        "in another status: it gets the status of the file",
                        where(page -> page.state = DECIDED),
                        printed(line(Sign.STATUS, LADDER.title(), DRAFT))),
                Arguments.of(
                        "another version than the push wrote: edited in Confluence",
                        where(page -> page.version = A_LATER_VERSION),
                        printed(line(Sign.EDITED, seen(A_LATER_VERSION)))),
                Arguments.of(
                        "edited in Confluence and changed in its file: edited, and no other line",
                        where(
                                page -> {
                                    page.version = A_LATER_VERSION;
                                    page.hash = THE_HASH_OF_ANOTHER_TEXT;
                                    page.state = DECIDED;
                                }),
                        printed(line(Sign.EDITED, seen(A_LATER_VERSION)))),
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
                                    page.version = THE_FIRST_VERSION;
                                }),
                        printed(Plan.NOTHING)),
                Arguments.of(
                        "a push that kept no version, and a later one of another message: edited",
                        where(
                                page -> {
                                    page.written = null;
                                    page.message = A_TYPO;
                                }),
                        printed(line(Sign.EDITED, seen(THE_PUSHED_VERSION)))),
                Arguments.of(
                        "a page no push wrote: edited in Confluence",
                        where(
                                page -> {
                                    page.written = null;
                                    page.hash = null;
                                    page.version = THE_FIRST_VERSION;
                                }),
                        printed(line(Sign.EDITED, seen(THE_FIRST_VERSION)))),
                Arguments.of(
                        "what is no page, a folder or a whiteboard of that title: created",
                        where(page -> page.type = A_WHITEBOARD),
                        created(LADDER.title())));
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
        theTrenchAsPushed().version = A_LATER_VERSION;
        inConfluence();
        Plan plan = status();

        plan.print(null);

        assertEquals(List.of(seen(A_LATER_VERSION)), plan.edited());
    }

    @Test
    void aFileConfluenceHasNoPageForIsCreatedWithTheImagesItNames() throws IOException {
        pushed(TRENCH, trench);
        inConfluence();
        page(LADDER.beside(HAT), PNG);
        Files.writeString(ladder, file(fiveRungs(), "", image(A_HAT, HAT)));

        status().print(null);

        assertEquals(
                printed(
                        line(Sign.CREATE, LADDER.title()),
                        line(Sign.ATTACH, LADDER.title(), HAT),
                        line(Sign.STATUS, LADDER.title(), DRAFT)),
                out.text());
        assertEquals(List.of(), confluence.attached);
    }

    @Test
    void aPageWhoseImageChangedIsUpdatedAndItsImageAttached() throws IOException {
        Path hat = page(LADDER.beside(HAT), PNG);
        Files.writeString(ladder, file(fiveRungs(), "", image(A_HAT, HAT)));
        theTrenchAsPushed();
        inConfluence();
        Files.writeString(hat, Trench.ANOTHER_PNG);

        status().print(null);

        assertEquals(
                printed(line(Sign.UPDATE, LADDER.title()), line(Sign.ATTACH, LADDER.title(), HAT)),
                out.text());
    }

    @Test
    void aPageIsFoundByTheIdItsHeaderNamesWhenItsTitleIsAnother() throws IOException {
        Files.writeString(ladder, file(header(Pages.ID, LADDER.id()), fiveRungs()));
        theTrenchAsPushed().title = Trench.STAIRS.title();
        inConfluence();

        status().print(null);

        assertEquals(printed(line(Sign.UPDATE, LADDER.title())), out.text());
    }

    @Test
    void theChildrenOfAPageAreReadToTheEndOfTheirList() {
        theTrenchAsPushed();
        inConfluence();
        String first = Plan.CHILDREN.formatted(ROOT);
        String next = theNextPart(first);
        confluence.answers(first, goingOn(next));
        confluence.answers(next, results(child(LADDER)));

        status().print(null);

        assertEquals(printed(Plan.NOTHING), out.text());
    }

    @Test
    void thePageOfOneFileIsPlannedAlone() {
        pushed(TRENCH, trench).hash = THE_HASH_OF_ANOTHER_TEXT;
        pushed(LADDER, ladder).state = DECIDED;
        inConfluence();

        status().print(ladder);

        assertEquals(printed(line(Sign.STATUS, LADDER.title(), DRAFT)), out.text());
    }

    static Stream<Arguments> aTreeThatIsRefused() {
        String ladder = LADDER.inItsFolder();
        String guild = THE_GUILD.inItsFolder();
        String rung = LADDER.over(RUNG);
        return Stream.of(
                Arguments.of(
                        "a header that names a page Confluence has not under the root",
                        Map.of(ladder, file(header(Pages.ID, NO_SUCH_PAGE), fiveRungs())),
                        null,
                        refusal(
                                pages ->
                                        Plan.NO_SUCH_PAGE.formatted(
                                                pages.resolve(ladder), NO_SUCH_PAGE))),
                Arguments.of(
                        "a page that is another's, without its id",
                        Map.of(
                                guild,
                                file(header(Pages.SYNC, Pages.CHILDREN), title(THE_GUILD.title()))),
                        null,
                        refusal(pages -> Plan.HANGS_ON_NO_PAGE.formatted(pages.resolve(guild)))),
                Arguments.of(
                        "one file that is no page of the folder",
                        Map.of(),
                        rung,
                        refusal(pages -> Plan.NO_PAGE_OF.formatted(pages.resolve(rung), pages))),
                Arguments.of(
                        "one file whose parent is not in Confluence",
                        Map.of(rung, file(title(RUNG.title()))),
                        rung,
                        refusal(
                                pages ->
                                        Plan.PARENT_FIRST.formatted(
                                                RUNG.title(),
                                                LADDER.title(),
                                                pages.resolve(ladder)))));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aTreeThatIsRefused")
    void aPlanIsRefusedWithTheFileAndWhatItLacks(
            String rule, Map<String, String> files, String only, Function<Path, String> message)
            throws IOException {
        for (Map.Entry<String, String> file : files.entrySet()) {
            page(file.getKey(), file.getValue());
        }
        pushed(TRENCH, trench);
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
        String id = LADDER.id();
        pushed(TRENCH, trench);
        inConfluence();
        confluence.answersTo(POST, Plan.PAGES, createdAs(id));
        String before = today();

        plan(push(), false).print(null);

        assertEquals(created(LADDER.title()), out.text());
        StandInSite.Sent created = confluence.sent.get(0);
        assertEquals(Trench.SPACE, created.body().path(Field.SPACE_ID).asString());
        assertEquals(ROOT, created.body().path(Field.PARENT_ID).asString());
        assertEquals(LADDER.title(), created.body().path(Field.TITLE).asString());
        // the day of the run, and the next one where the run passes midnight
        String written = storageOf(created);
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
                        Trench.after(THE_PUSHED_VERSION),
                        List.of(Plan.HASH)),
                Arguments.of(
                        "forced, a page that was edited in Confluence is written over",
                        where(
                                page -> {
                                    page.hash = THE_HASH_OF_ANOTHER_TEXT;
                                    page.version = A_LATER_VERSION;
                                }),
                        true,
                        Trench.after(A_LATER_VERSION),
                        List.of(Plan.HASH, Plan.WRITTEN)),
                Arguments.of(
                        "forced, it is written over where its file is as the last push left it",
                        where(page -> page.version = A_LATER_VERSION),
                        true,
                        Trench.after(A_LATER_VERSION),
                        List.of(Plan.WRITTEN)));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aPageThatChangedAndTheVersionThatIsWritten")
    void aPushWritesAPageThatChangedAndRemembersWhatItWrote(
            String rule, Consumer<There> change, boolean force, int version, List<String> kept) {
        change.accept(theTrenchAsPushed());
        inConfluence();

        plan(push(), force).print(null);

        assertEquals(printed(line(Sign.UPDATE, LADDER.title())), out.text());
        assertEquals(version, versionOf(confluence.sent.get(0)));
        // a property is written where the push changed it: the hash, and the version it found
        assertEquals(
                Stream.concat(
                                Stream.of(Plan.PAGE.formatted(LADDER.id())),
                                kept.stream()
                                        .map(
                                                key ->
                                                        Push.PROPERTY.formatted(
                                                                LADDER.id(),
                                                                idOf(key, LADDER.id()))))
                        .map(path -> call(PUT, path))
                        .toList(),
                confluence.sentTo());
    }

    /// The ladder as Confluence holds it since a push of an older file: written on the day of the
    /// stand-in, with the elements.
    private There theLadderHolds(String... elements) {
        There page = theTrenchAsPushed();
        page.hash = Trench.THE_HASH_OF_AN_OLDER_FILE;
        page.storage = updated(THAT_DAY) + String.join("", elements);
        return page;
    }

    /// Where Confluence keeps the hash of the ladder.
    private static String theHashOfTheLadder() {
        return Push.PROPERTY.formatted(LADDER.id(), idOf(Plan.HASH, LADDER.id()));
    }

    @Test
    void aPageThatSaysWhatItsFileSaysHasNoLineThoughItsHashIsOfAnOlderFile() {
        theLadderHolds(withAnId(paragraph(FIVE_RUNGS)));
        inConfluence();

        status().print(null);

        assertEquals(printed(Plan.NOTHING), out.text());
    }

    @Test
    void aPageThatLosesWhatNoFileHoldsHasTheSignOfALossAndTheLineThatSaysWhat() {
        theLadderHolds(withAnId(paragraph(SIX_RUNGS + contents())));
        inConfluence();
        Plan plan = status();

        plan.print(null);

        String lost = Plan.OF_A_PAGE.formatted(ladder, theContentsLostIn(SIX_RUNGS));
        assertEquals(
                printed(line(Sign.UPDATE, LADDER.title()), line(Sign.LOSES, lost)), out.text());
        assertEquals(List.of(lost), plan.lost());
        assertEquals(List.of(), confluence.sent);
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
        String fourHold = withAnId(paragraph(FOUR_HOLD));
        theLadderHolds(
                withAnId(paragraph(FIVE_RUNGS)), fourHold, withAnId(paragraph(ONE_IS_LOOSE)));
        inConfluence();
        Files.writeString(ladder, file(fiveRungs(), "", FOUR_HOLD, "", ALL_HOLD));

        plan(push(), false).print(null);

        assertEquals(printed(line(Sign.UPDATE, LADDER.title())), out.text());
        String written = storageOf(confluence.sent.get(0));
        assertTrue(written.contains(fourHold + paragraph(ALL_HOLD)), written);
        assertFalse(written.contains(ONE_IS_LOOSE), written);
    }

    @Test
    void forcedAPushWritesOverWhatAColleagueWroteAndLeavesTheRestAsConfluenceHoldsIt()
            throws IOException {
        String fourHold = withAnId(paragraph(FOUR_HOLD));
        String theirs = Trench.A_COLLEAGUE_WAS_HERE;
        There page =
                theLadderHolds(
                        withAnId(paragraph(FIVE_RUNGS)), fourHold, withAnId(paragraph(theirs)));
        page.version = A_LATER_VERSION;
        inConfluence();
        Files.writeString(ladder, file(fiveRungs(), "", FOUR_HOLD));

        plan(push(), true).print(null);

        assertEquals(printed(line(Sign.UPDATE, LADDER.title())), out.text());
        String written = storageOf(confluence.sent.get(0));
        assertTrue(written.endsWith(fourHold), written);
        assertFalse(written.contains(theirs), written);
    }

    /// The ladder shows the hat. Confluence holds the page with the text, and the hat as an
    /// attachment that was sent from a file of the checksum.
    private void theLadderShowsTheHat(String held, String checksum) throws IOException {
        page(LADDER.beside(HAT), PNG);
        Files.writeString(ladder, file(fiveRungs(), "", image(A_HAT, HAT)));
        theLadderHolds(
                withAnId(paragraph(held)),
                withAnId(paragraph(ConfluenceFixtures.image(A_HAT, HAT))));
        inConfluence();
        confluence.answers(
                Push.ATTACHMENTS.formatted(LADDER.id()), results(attachment(HAT, checksum)));
    }

    @Test
    void anImageThePageHoldsAsItsFileIsIsNotAttachedAgainWhereALineOfThePageChanges()
            throws IOException {
        theLadderShowsTheHat(FOUR_RUNGS, checksum(PNG));

        plan(push(), false).print(null);

        assertEquals(printed(line(Sign.UPDATE, LADDER.title())), out.text());
        assertEquals(List.of(), confluence.attached);
    }

    @Test
    void anImageWhoseFileChangedIsAttachedAndThePageThatSaysTheSameGetsNoVersion()
            throws IOException {
        theLadderShowsTheHat(FIVE_RUNGS, checksum(Trench.AN_OLDER_PNG));

        plan(push(), false).print(null);

        assertEquals(
                printed(line(Sign.UPDATE, LADDER.title()), line(Sign.ATTACH, LADDER.title(), HAT)),
                out.text());
        assertEquals(
                List.of(HAT),
                confluence.attached.stream().map(StandInSite.Attached::name).toList());
        assertEquals(List.of(call(PUT, theHashOfTheLadder())), confluence.sentTo());
    }

    @Test
    void aDrawingThatIsNeitherOnThePageNorBesideItStopsThePlanBeforeAPageIsWritten()
            throws IOException {
        String drawing = Trench.THEIR_DRAWING;
        Files.writeString(ladder, file(fiveRungs(), "", drawio(drawing)));
        theLadderHolds(withAnId(paragraph(FIVE_RUNGS)));
        inConfluence();

        Refused refused = assertThrows(Refused.class, () -> plan(push(), false).print(null));

        assertEquals(Push.NO_DRAWING.formatted(ladder, drawing), refused.getMessage());
        assertEquals(List.of(), confluence.sent);
    }

    @Test
    void aPushGivesAPageTheStatusOfItsFile() {
        theTrenchAsPushed().state = DECIDED;
        inConfluence();

        plan(push(), false).print(null);

        assertEquals(
                List.of(
                        sent(
                                PUT,
                                Push.STATE.formatted(LADDER.id()),
                                inColour(DRAFT, Push.COLOURS.get(DRAFT)))),
                confluence.sent);
    }

    /// The trench as pushed, and the folder of the guild beside it: its page hangs on the page of
    /// another, which stays as it is.
    private Path theGuildHangsOnAPageOfAnother() throws IOException {
        Path guild =
                page(
                        THE_GUILD.inItsFolder(),
                        file(
                                header(Pages.ID, THE_GUILD.id(), Pages.SYNC, Pages.CHILDREN),
                                title(THE_GUILD.title())));
        theTrenchAsPushed();
        there.has(OF_ANOTHER);
        return guild;
    }

    @Test
    void aPageThatIsAnothersStaysAsItIsAndItsChildrenHangOnIt() throws IOException {
        theGuildHangsOnAPageOfAnother();
        page(THE_GUILD.over(RULES), file(title(RULES.title())));
        inConfluence();
        confluence.answersTo(POST, Plan.PAGES, createdAs(RULES.id()));

        plan(push(), false).print(null);

        assertEquals(created(RULES.title()), out.text());
        assertEquals(
                THE_GUILD.id(), confluence.sent.get(0).body().path(Field.PARENT_ID).asString());
        assertTrue(
                confluence.sentTo().stream().noneMatch(sent -> isTo(THE_GUILD.id(), sent)),
                confluence.sentTo().toString());
    }

    @Test
    void theTreeUnderAPageOfAnotherIsListedAndNothingIsSent() throws IOException {
        Path guild = theGuildHangsOnAPageOfAnother();
        there.has(TRACKER);
        inConfluence();

        status().tree(guild);

        assertEquals(
                printed(listed(Sign.SAME, 0, OF_ANOTHER), listed(Sign.NOT_OURS, 1, TRACKER)),
                out.text());
        assertEquals(List.of(), confluence.sent);
    }

    /// The ladder as a push wrote it, in the storage format, and as a colleague edited it in
    /// Confluence since, a version later.
    private void theLadderWasEditedInConfluence(String pushed, String edited) {
        There page = theTrenchAsPushed();
        page.version = A_LATER_VERSION;
        page.storage = edited;
        there.atVersion(LADDER.id(), page.written, pushed);
        inConfluence();
    }

    @Test
    void aPullWritesAPageEditedInConfluenceIntoItsFileAndKeepsItsVersion() throws IOException {
        theLadderWasEditedInConfluence(paragraph(FIVE_RUNGS), paragraph(SIX_RUNGS));

        status().pull(pull(), null);

        assertEquals(printed(line(Sign.PULLED, seen(A_LATER_VERSION))), out.text());
        assertEquals(file(theLadder(SIX_RUNGS)), Files.readString(ladder));
        String written = idOf(Plan.WRITTEN, LADDER.id());
        assertEquals(
                List.of(
                        sent(
                                PUT,
                                Push.PROPERTY.formatted(LADDER.id(), written),
                                toKeep(Plan.WRITTEN, A_LATER_VERSION, 2))),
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
                        where(page -> page.type = A_WHITEBOARD)));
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

        assertTrue(out.text().contains(goes(SIX_RUNGS)), out.text());
        assertTrue(out.text().contains(comes(FIVE_RUNGS)), out.text());
        assertEquals(List.of(), confluence.sent);
    }

    /// The ladder under a heading, as a file that holds no anchor writes it.
    private void theLadderIsUnderAHeadingWithoutItsAnchor() throws IOException {
        Files.writeString(ladder, file(theLadder(FileFixtures.heading(WHY), FIVE_RUNGS)));
    }

    /// A line under its heading as Confluence holds them, with the anchor a colleague placed in the
    /// heading.
    private static String underItsHeading(String heading, String line) {
        return heading(heading + ofTheEditor(anchor(THE_RUNG))) + paragraph(line);
    }

    static Stream<Arguments> anEditOfAPageWhoseAnchorItsFileDoesNotHold() {
        String placed = FileFixtures.anchor(THE_RUNG);
        return Stream.of(
                Arguments.of(
                        "a heading a colleague edited comes with its anchor, and no mark",
                        underItsHeading(WHY_UPWARDS, FIVE_RUNGS),
                        theLadder(FileFixtures.heading(WHY_UPWARDS + placed), FIVE_RUNGS)),
                Arguments.of(
                        "a heading nobody edited stays as its file writes it",
                        underItsHeading(WHY, SIX_RUNGS),
                        theLadder(FileFixtures.heading(WHY), SIX_RUNGS)));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("anEditOfAPageWhoseAnchorItsFileDoesNotHold")
    void aPullOfAPageWhoseAnchorItsFileDoesNotHoldBringsTheEditAndLeavesNoMark(
            String rule, String edited, List<String> pulled) throws IOException {
        theLadderIsUnderAHeadingWithoutItsAnchor();
        theLadderWasEditedInConfluence(underItsHeading(WHY, FIVE_RUNGS), edited);
        Plan plan = status();

        plan.pull(pull(), null);

        assertEquals(file(pulled), Files.readString(ladder));
        assertEquals(List.of(), plan.marked());
    }

    static Stream<Arguments> aPageWithAnAnchorItsFileDoesNotHold() {
        return Stream.of(
                Arguments.of("an anchor in a heading", underItsHeading(WHY, FIVE_RUNGS)),
                Arguments.of(
                        "an anchor on a line of its own",
                        paragraph(ofTheEditor(anchor(THE_RUNG)))
                                + heading(WHY)
                                + paragraph(FIVE_RUNGS)));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aPageWithAnAnchorItsFileDoesNotHold")
    void aDiffHasNoLineForAnAnchorItsFileDoesNotHold(String rule, String held) throws IOException {
        theLadderIsUnderAHeadingWithoutItsAnchor();
        theTrenchAsPushed().storage = held;
        inConfluence();

        status().diff(pull(), null);

        assertEquals("", out.text());
    }

    @Test
    void aDiffOfAVersionBesideItsFileHasNoLineForAnAnchorTheFileDoesNotHold() throws IOException {
        theLadderIsUnderAHeadingWithoutItsAnchor();
        There page = theTrenchAsPushed();
        there.atVersion(LADDER.id(), page.written, underItsHeading(WHY, FIVE_RUNGS));
        inConfluence();

        status().diff(pull(), ladder, page.written, null);

        assertEquals("", out.text());
    }

    static Stream<Arguments> aHelpAndASignALineOfItsCommandStartsWith() {
        return Stream.concat(
                Stream.of(Sign.values())
                        .filter(sign -> sign != Sign.SAME)
                        .map(sign -> Arguments.of(Confluence.COMMAND, Confluence.HELP, sign)),
                Stream.of(Sign.CREATE, Sign.UPDATE)
                        .map(sign -> Arguments.of(Jira.COMMAND, Jira.HELP, sign)));
    }

    @ParameterizedTest(name = "{0} {2}")
    @MethodSource("aHelpAndASignALineOfItsCommandStartsWith")
    void theHelpOfACommandSaysWhatEachSignOfALineMeans(String command, String help, Sign sign) {
        assertTrue(ConfluenceFixtures.explains(help, sign), help);
    }
}
