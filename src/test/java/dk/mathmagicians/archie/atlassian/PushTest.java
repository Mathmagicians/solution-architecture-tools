package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.Cases.BY_ITS_RULE;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.at;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.body;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.checksum;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.createdAs;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.drawn;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.inColour;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.paragraph;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.property;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.storageOf;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.theMacroNames;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.toCreate;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.toKeep;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.toWrite;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.versionOf;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.wide;
import static dk.mathmagicians.archie.atlassian.FileFixtures.file;
import static dk.mathmagicians.archie.atlassian.FileFixtures.header;
import static dk.mathmagicians.archie.atlassian.FileFixtures.title;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.node;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.object;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.results;
import static dk.mathmagicians.archie.atlassian.StandInSite.ATTACH;
import static dk.mathmagicians.archie.atlassian.StandInSite.GET;
import static dk.mathmagicians.archie.atlassian.StandInSite.POST;
import static dk.mathmagicians.archie.atlassian.StandInSite.PUT;
import static dk.mathmagicians.archie.atlassian.StandInSite.call;
import static dk.mathmagicians.archie.atlassian.StandInSite.sent;
import static dk.mathmagicians.archie.atlassian.Trench.A_LATER_VERSION;
import static dk.mathmagicians.archie.atlassian.Trench.A_PROPERTY;
import static dk.mathmagicians.archie.atlassian.Trench.DECIDED;
import static dk.mathmagicians.archie.atlassian.Trench.FIVE_RUNGS;
import static dk.mathmagicians.archie.atlassian.Trench.FLOW;
import static dk.mathmagicians.archie.atlassian.Trench.HAT;
import static dk.mathmagicians.archie.atlassian.Trench.ITS_KEY;
import static dk.mathmagicians.archie.atlassian.Trench.KEPT_AT;
import static dk.mathmagicians.archie.atlassian.Trench.LADDER;
import static dk.mathmagicians.archie.atlassian.Trench.NARROW;
import static dk.mathmagicians.archie.atlassian.Trench.PNG;
import static dk.mathmagicians.archie.atlassian.Trench.ROOT;
import static dk.mathmagicians.archie.atlassian.Trench.SPACE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dk.mathmagicians.archie.Refused;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class PushTest {

    @TempDir Path pages;

    private final StandInSite confluence = new StandInSite();
    private final Push push = new Push(confluence, Trench.MESSAGE, Trench.DRAWIO_MACRO);

    private Path aFile(String name, String content) throws IOException {
        return Files.writeString(pages.resolve(name), content);
    }

    private Path ladder() throws IOException {
        return aFile(LADDER.file(), "");
    }

    private static String fiveRungs() {
        return paragraph(FIVE_RUNGS);
    }

    private static String page() {
        return Plan.PAGE.formatted(LADDER.id());
    }

    private static String properties() {
        return Plan.PROPERTIES.formatted(LADDER.id());
    }

    private static String attachment() {
        return Push.ATTACH.formatted(LADDER.id());
    }

    private static Map<String, Object> created() {
        return createdAs(LADDER.id());
    }

    /// The storage format a page was sent with: the first thing a push sends, or the one after it.
    private String written(int at) {
        return storageOf(confluence.sent.get(at));
    }

    @Test
    void aPageIsCreatedUnderItsParentAndItsImagesAreAttachedToIt() throws IOException {
        confluence.answersTo(POST, Plan.PAGES, created());
        Path hat = aFile(HAT, PNG);

        String id = push.create(SPACE, ROOT, LADDER.title(), ladder(), fiveRungs(), List.of(hat));

        assertEquals(LADDER.id(), id);
        assertEquals(
                List.of(sent(POST, Plan.PAGES, toCreate(LADDER, fiveRungs()))), confluence.sent);
        assertEquals(
                List.of(
                        new StandInSite.Attached(
                                attachment(), HAT, PNG, Trench.AS_A_PNG, checksum(PNG))),
                confluence.attached);
    }

    @ParameterizedTest(name = "under the parent \"{0}\"")
    @ValueSource(strings = {ROOT, ""})
    void aPageIsWrittenAgainAsItsNextVersionAfterItsImagesAreAttached(String parent)
            throws IOException {
        Path hat = aFile(HAT, PNG);
        Map<String, Object> page = toWrite(LADDER, parent, fiveRungs(), 4);

        push.update(LADDER.id(), parent, LADDER.title(), ladder(), fiveRungs(), List.of(hat), 3);

        assertEquals(List.of(call(ATTACH, attachment()), call(PUT, page())), confluence.calls);
        assertEquals(List.of(sent(PUT, page(), page)), confluence.sent);
    }

    /// The types by the ending of a name, typed here: that an image is attached with them is what
    /// the test proves.
    @ParameterizedTest(name = "{0} is attached as {1}")
    @CsvSource({
        "hat.svg, image/svg+xml",
        "hat.png, image/png",
        "hat.jpg, image/jpeg",
        "hat.jpeg, image/jpeg",
        "hat.gif, image/gif",
        "HAT.PNG, image/png",
        "hat.webp, application/octet-stream"
    })
    void anImageIsAttachedWithTheTypeOfItsName(String name, String type) throws IOException {
        Path image = aFile(name, PNG);

        push.update(LADDER.id(), "", LADDER.title(), ladder(), fiveRungs(), List.of(image), 3);

        assertEquals(type, confluence.attached.get(0).type());
    }

    private static Map<String, Object> held(String checksum, int revision) {
        return results(ConfluenceFixtures.attachment(FLOW.file(), checksum, revision));
    }

    static Stream<Arguments> theDrawingsConfluenceHoldsAndWhatIsAttached() {
        return Stream.of(
                Arguments.of(
                        "no drawing of that name: the file is attached, with its checksum",
                        results(),
                        results(at(1)),
                        true,
                        1),
                Arguments.of(
                        "the drawing with that checksum: nothing is attached",
                        held(FLOW.checksum(), 7),
                        object(),
                        false,
                        7),
                Arguments.of(
                        "the drawing with another checksum: the file is attached again",
                        held(Trench.ANOTHER_CHECKSUM, 7),
                        at(8),
                        true,
                        8));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("theDrawingsConfluenceHoldsAndWhatIsAttached")
    void aDrawingIsAttachedWhereConfluenceHoldsNoneOfItsChecksumAndTheMacroNamesItsRevision(
            String rule,
            Map<String, Object> held,
            Map<String, Object> answer,
            boolean attached,
            int revision)
            throws IOException {
        confluence.answers(Push.ATTACHMENTS.formatted(LADDER.id()), held);
        confluence.answersAnAttachment(attachment(), answer);
        aFile(FLOW.file(), Trench.OF_DRAWIO);
        String body = fiveRungs() + drawn(FLOW);

        push.update(LADDER.id(), "", LADDER.title(), ladder(), body, List.of(), 3);

        assertEquals(
                attached
                        ? List.of(
                                new StandInSite.Attached(
                                        attachment(),
                                        FLOW.file(),
                                        Trench.OF_DRAWIO,
                                        Push.DRAWING_TYPE,
                                        FLOW.checksum()))
                        : List.of(),
                confluence.attached);
        String written = written(0);
        assertTrue(written.startsWith(fiveRungs()), written);
        assertFalse(written.contains(Push.DRAWING), written);
        for (String named : theMacroNames(LADDER.id(), FLOW, String.valueOf(revision))) {
            assertTrue(written.contains(named), named + " is not in " + written);
        }
    }

    @Test
    void theAttachmentsOfAPageAreReadToTheEndOfTheirList() throws IOException {
        String first = Push.ATTACHMENTS.formatted(LADDER.id());
        String next = ConfluenceFixtures.theNextPart(first);
        confluence.answers(first, ConfluenceFixtures.goingOn(next));
        confluence.answers(next, held(FLOW.checksum(), 7));
        confluence.answersAnAttachment(attachment(), at(8));
        aFile(FLOW.file(), Trench.OF_DRAWIO);
        String body = fiveRungs() + drawn(FLOW);

        push.update(LADDER.id(), "", LADDER.title(), ladder(), body, List.of(), 3);

        assertEquals(List.of(), confluence.attached);
    }

    @Test
    void aPageWithADrawingIsCreatedWithoutItAndWrittenAgainWithIt() throws IOException {
        confluence.answersTo(POST, Plan.PAGES, created());
        confluence.answersAnAttachment(attachment(), at(1));
        aFile(FLOW.file(), Trench.OF_DRAWIO);
        String body = fiveRungs() + drawn(FLOW);

        push.create(SPACE, ROOT, LADDER.title(), ladder(), body, List.of());

        assertEquals(
                List.of(
                        call(POST, Plan.PAGES),
                        call(GET, Push.ATTACHMENTS.formatted(LADDER.id())),
                        call(ATTACH, attachment()),
                        call(PUT, page())),
                confluence.calls);
        assertEquals(fiveRungs(), written(0));
        assertEquals(2, versionOf(confluence.sent.get(1)));
    }

    @Test
    void aDrawingWithoutAFileBesideThePageStopsThePushOfThatPage() throws IOException {
        String drawing = Trench.THEIR_DRAWING;
        Path ladder = ladder();

        Refused refused =
                assertThrows(
                        Refused.class,
                        () ->
                                push.update(
                                        LADDER.id(),
                                        "",
                                        LADDER.title(),
                                        ladder,
                                        fiveRungs() + drawn(drawing),
                                        List.of(),
                                        3));

        assertEquals(Push.NO_DRAWING.formatted(ladder, drawing), refused.getMessage());
        assertEquals(List.of(), confluence.calls);
    }

    static Stream<Arguments> aStatusAndItsColour() {
        return Stream.of(
                Arguments.of("a status the tool knows", DECIDED, Push.COLOURS.get(DECIDED)),
                Arguments.of("another word", Trench.PARKED, Push.OTHER_COLOUR));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aStatusAndItsColour")
    void aPageGetsItsStatusInTheColourOfTheStatusAndAnotherWordInItsOwn(
            String rule, String status, String colour) {
        push.status(LADDER.id(), status);

        assertEquals(
                List.of(sent(PUT, Push.STATE.formatted(LADDER.id()), inColour(status, colour))),
                confluence.sent);
    }

    static Stream<Arguments> aPropertyAsConfluenceHasItAndWhatIsSent() {
        return Stream.of(
                Arguments.of(
                        "a page without the property gets it",
                        InConfluence.Property.none(),
                        List.of(sent(POST, properties(), toKeep(ITS_KEY, KEPT_AT)))),
                Arguments.of(
                        "another value is written as the next version of the property",
                        new InConfluence.Property(
                                node(property(A_PROPERTY, ITS_KEY, Trench.ITS_VALUE, 2))),
                        List.of(
                                sent(
                                        PUT,
                                        Push.PROPERTY.formatted(LADDER.id(), A_PROPERTY),
                                        toKeep(ITS_KEY, KEPT_AT, 3)))),
                Arguments.of(
                        "the value it has already is not written",
                        new InConfluence.Property(node(property(A_PROPERTY, ITS_KEY, KEPT_AT, 2))),
                        List.of()));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aPropertyAsConfluenceHasItAndWhatIsSent")
    void aPropertyOfAPageIsKeptAtItsValue(
            String rule, InConfluence.Property property, List<StandInSite.Sent> sent) {
        Push.keep(confluence, LADDER.id(), ITS_KEY, KEPT_AT, property);

        assertEquals(sent, confluence.sent);
    }

    static Stream<Arguments> aHeaderAndTheWidthOfItsPage() {
        return Stream.of(
                Arguments.of("a header that names no width", header(), wide(Push.FULL)),
                Arguments.of(
                        "a header that names the narrow one",
                        header(Pages.WIDTH, NARROW),
                        wide(NARROW)));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aHeaderAndTheWidthOfItsPage")
    void aPushRemembersTheWidthTheHashAndTheVersionItWrote(
            String rule, List<String> header, String width) throws IOException {
        confluence.answers(page(), at(Integer.parseInt(A_LATER_VERSION)));
        Path ladder = aFile(LADDER.file(), file(header, title(LADDER.title())));

        push.remember(
                LADDER.id(),
                ladder,
                Trench.THE_HASH_OF_THE_FILE,
                InConfluence.Property.none(),
                InConfluence.Property.none());

        assertEquals(
                Stream.of(
                                toKeep(Push.WIDTH_KEYS.get(0), width),
                                toKeep(Push.WIDTH_KEYS.get(1), width),
                                toKeep(Plan.HASH, Trench.THE_HASH_OF_THE_FILE),
                                toKeep(Plan.WRITTEN, A_LATER_VERSION))
                        .map(property -> sent(POST, properties(), property))
                        .toList(),
                confluence.sent);
    }

    static Stream<Arguments> aFileAndTheHeaderThatNamesItsPage() {
        List<String> page = List.of(title(LADDER.title()), "", FIVE_RUNGS);
        return Stream.of(
                Arguments.of(
                        "a file without a header gets one",
                        file(page),
                        file(header(Pages.ID, LADDER.id()), page)),
                Arguments.of(
                        "a header keeps its lines, under the one that names the page",
                        file(header(Pages.WIDTH, NARROW), page),
                        file(header(Pages.ID, LADDER.id(), Pages.WIDTH, NARROW), page)),
                Arguments.of(
                        "a header that names another page names this one",
                        file(header(Pages.ID, Trench.ELSEWHERE.id()), page),
                        file(header(Pages.ID, LADDER.id()), page)));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aFileAndTheHeaderThatNamesItsPage")
    void theHeaderOfAFileNamesItsPage(String rule, String file, String named) throws IOException {
        Path ladder = aFile(LADDER.file(), file);

        Push.nameThePage(ladder, LADDER.id());

        assertEquals(named, Files.readString(ladder));
    }
}
