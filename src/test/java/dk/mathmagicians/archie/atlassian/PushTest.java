package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.Cases.BY_ITS_RULE;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.attribute;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.body;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.checksum;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.drawn;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.paragraph;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.parameter;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.property;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.version;
import static dk.mathmagicians.archie.atlassian.ConfluenceFixtures.wide;
import static dk.mathmagicians.archie.atlassian.FileFixtures.file;
import static dk.mathmagicians.archie.atlassian.FileFixtures.header;
import static dk.mathmagicians.archie.atlassian.FileFixtures.title;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.node;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.numbered;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.object;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.results;
import static dk.mathmagicians.archie.atlassian.StandInSite.ATTACH;
import static dk.mathmagicians.archie.atlassian.StandInSite.GET;
import static dk.mathmagicians.archie.atlassian.StandInSite.POST;
import static dk.mathmagicians.archie.atlassian.StandInSite.PUT;
import static dk.mathmagicians.archie.atlassian.StandInSite.call;
import static dk.mathmagicians.archie.atlassian.StandInSite.sent;
import static dk.mathmagicians.archie.atlassian.Trench.HAT;
import static dk.mathmagicians.archie.atlassian.Trench.LADDER;
import static dk.mathmagicians.archie.atlassian.Trench.PNG;
import static dk.mathmagicians.archie.atlassian.Trench.ROOT;
import static dk.mathmagicians.archie.atlassian.Trench.SPACE;
import static dk.mathmagicians.archie.atlassian.Trench.THE_LADDER;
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
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.MissingNode;

class PushTest {

    @TempDir Path pages;

    private final StandInSite confluence = new StandInSite();
    private final Push push = new Push(confluence, Trench.MESSAGE, Trench.DRAWIO_MACRO);

    private Path aFile(String name, String content) throws IOException {
        return Files.writeString(pages.resolve(name), content);
    }

    private Path ladder() throws IOException {
        return aFile("ladder.md", "");
    }

    private static String fiveRungs() {
        return paragraph("Five rungs.");
    }

    private static String page() {
        return Plan.PAGE.formatted(LADDER);
    }

    private static String properties() {
        return Plan.PROPERTIES.formatted(LADDER);
    }

    private static String attachment() {
        return Push.ATTACH.formatted(LADDER);
    }

    private static Map<String, Object> created() {
        return object("id", LADDER);
    }

    /// The storage format a page was sent with: the first thing a push sends, or the one after it.
    private String written(int at) {
        return confluence.sent.get(at).body().path("body").path("value").asString();
    }

    @Test
    void aPageIsCreatedUnderItsParentAndItsImagesAreAttachedToIt() throws IOException {
        confluence.answersTo(POST, Plan.PAGES, created());
        Path hat = aFile(HAT, PNG);

        String id = push.create(SPACE, ROOT, THE_LADDER, ladder(), fiveRungs(), List.of(hat));

        assertEquals(LADDER, id);
        assertEquals(
                List.of(
                        sent(
                                POST,
                                Plan.PAGES,
                                object(
                                        "spaceId", SPACE,
                                        "status", Push.CURRENT,
                                        "title", THE_LADDER,
                                        "parentId", ROOT,
                                        "body", body(fiveRungs())))),
                confluence.sent);
        assertEquals(
                List.of(
                        new StandInSite.Attached(
                                attachment(), HAT, PNG, "image/png", checksum(PNG))),
                confluence.attached);
    }

    @ParameterizedTest(name = "under the parent \"{0}\"")
    @CsvSource({ROOT, "''"})
    void aPageIsWrittenAgainAsItsNextVersionAfterItsImagesAreAttached(String parent)
            throws IOException {
        Path hat = aFile(HAT, PNG);
        Map<String, Object> page =
                object(
                        "id",
                        LADDER,
                        "status",
                        Push.CURRENT,
                        "title",
                        THE_LADDER,
                        "body",
                        body(fiveRungs()),
                        "version",
                        version(4, Trench.MESSAGE));
        if (!parent.isEmpty()) {
            page.put("parentId", parent);
        }

        push.update(LADDER, parent, THE_LADDER, ladder(), fiveRungs(), List.of(hat), 3);

        assertEquals(List.of(call(ATTACH, attachment()), call(PUT, page())), confluence.calls);
        assertEquals(List.of(sent(PUT, page(), page)), confluence.sent);
    }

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
        Path image = aFile(name, "an image");

        push.update(LADDER, "", THE_LADDER, ladder(), fiveRungs(), List.of(image), 3);

        assertEquals(type, confluence.attached.get(0).type());
    }

    private static Map<String, Object> held(String checksum, int revision) {
        return results(
                object("title", "flow.drawio", "comment", checksum, "version", numbered(revision)));
    }

    static Stream<Arguments> theDrawingsConfluenceHoldsAndWhatIsAttached() {
        return Stream.of(
                Arguments.of(
                        "no drawing of that name: the file is attached, with its checksum",
                        results(),
                        results(object("version", numbered(1))),
                        true,
                        "1"),
                Arguments.of(
                        "the drawing with that checksum: nothing is attached",
                        held("4711", 7),
                        object(),
                        false,
                        "7"),
                Arguments.of(
                        "the drawing with another checksum: the file is attached again",
                        held("1234", 7),
                        object("version", numbered(8)),
                        true,
                        "8"));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("theDrawingsConfluenceHoldsAndWhatIsAttached")
    void aDrawingIsAttachedWhereConfluenceHoldsNoneOfItsChecksumAndTheMacroNamesItsRevision(
            String rule,
            Map<String, Object> held,
            Map<String, Object> answer,
            boolean attached,
            String revision)
            throws IOException {
        confluence.answers(Push.ATTACHMENTS.formatted(LADDER), held);
        confluence.answersAnAttachment(attachment(), answer);
        aFile("flow.drawio", "<mxfile/>");
        String body = fiveRungs() + drawn("flow.drawio", "4711", "202", "102");

        push.update(LADDER, "", THE_LADDER, ladder(), body, List.of(), 3);

        assertEquals(
                attached
                        ? List.of(
                                new StandInSite.Attached(
                                        attachment(),
                                        "flow.drawio",
                                        "<mxfile/>",
                                        Push.DRAWING_TYPE,
                                        "4711"))
                        : List.of(),
                confluence.attached);
        String written = written(0);
        assertTrue(written.startsWith(fiveRungs()), written);
        assertFalse(written.contains(Push.DRAWING), written);
        for (String named :
                List.of(
                        attribute("extension-key", Trench.DRAWIO_MACRO),
                        parameter("revision", "integer", revision),
                        parameter("page-id", "", LADDER),
                        parameter("diagram-name", "", "flow.drawio"),
                        parameter("diagram-display-name", "", "flow"),
                        parameter("width", "double", "202"),
                        parameter("height", "double", "102"))) {
            assertTrue(written.contains(named), named + " is not in " + written);
        }
    }

    @Test
    void aPageWithADrawingIsCreatedWithoutItAndWrittenAgainWithIt() throws IOException {
        confluence.answersTo(POST, Plan.PAGES, created());
        confluence.answersAnAttachment(attachment(), object("version", numbered(1)));
        aFile("flow.drawio", "<mxfile/>");
        String body = fiveRungs() + drawn("flow.drawio", "4711", "202", "102");

        push.create(SPACE, ROOT, THE_LADDER, ladder(), body, List.of());

        assertEquals(
                List.of(
                        call(POST, Plan.PAGES),
                        call(GET, Push.ATTACHMENTS.formatted(LADDER)),
                        call(ATTACH, attachment()),
                        call(PUT, page())),
                confluence.calls);
        assertEquals(fiveRungs(), written(0));
        assertEquals(2, confluence.sent.get(1).body().path("version").path("number").asInt());
    }

    @Test
    void aDrawingWithoutAFileBesideThePageStopsThePushOfThatPage() throws IOException {
        String drawing = "The ladder-17.drawio";
        Path ladder = ladder();

        Refused refused =
                assertThrows(
                        Refused.class,
                        () ->
                                push.update(
                                        LADDER,
                                        "",
                                        THE_LADDER,
                                        ladder,
                                        fiveRungs() + drawn(drawing),
                                        List.of(),
                                        3));

        assertEquals(Push.NO_DRAWING.formatted(ladder, drawing), refused.getMessage());
        assertEquals(List.of(), confluence.calls);
    }

    static Stream<Arguments> aStatusAndItsColour() {
        return Stream.of(
                Arguments.of("a status the tool knows", "Decided", Push.COLOURS.get("Decided")),
                Arguments.of("another word", "Parked", Push.OTHER_COLOUR));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aStatusAndItsColour")
    void aPageGetsItsStatusInTheColourOfTheStatusAndAnotherWordInItsOwn(
            String rule, String status, String colour) {
        push.status(LADDER, status);

        assertEquals(
                List.of(
                        sent(
                                PUT,
                                Push.STATE.formatted(LADDER),
                                object("name", status, "color", colour))),
                confluence.sent);
    }

    static Stream<Arguments> aPropertyAsConfluenceHasItAndWhatIsSent() {
        Map<String, Object> wanted = object("key", "the-key", "value", "new");
        return Stream.of(
                Arguments.of(
                        "a page without the property gets it",
                        MissingNode.getInstance(),
                        List.of(sent(POST, properties(), wanted))),
                Arguments.of(
                        "another value is written as the next version of the property",
                        node(property("p1", "the-key", "old", 2)),
                        List.of(
                                sent(
                                        PUT,
                                        Push.PROPERTY.formatted(LADDER, "p1"),
                                        object(
                                                "key", "the-key",
                                                "value", "new",
                                                "version", numbered(3))))),
                Arguments.of(
                        "the value it has already is not written",
                        node(property("p1", "the-key", "new", 2)),
                        List.of()));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aPropertyAsConfluenceHasItAndWhatIsSent")
    void aPropertyOfAPageIsKeptAtItsValue(
            String rule, JsonNode property, List<StandInSite.Sent> sent) {
        Push.keep(confluence, LADDER, "the-key", "new", property);

        assertEquals(sent, confluence.sent);
    }

    static Stream<Arguments> aHeaderAndTheWidthOfItsPage() {
        return Stream.of(
                Arguments.of("a header that names no width", header(), wide(Push.FULL)),
                Arguments.of(
                        "a header that names the narrow one",
                        header(Pages.WIDTH, "fixed"),
                        wide("fixed")));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aHeaderAndTheWidthOfItsPage")
    void aPushRemembersTheWidthTheHashAndTheVersionItWrote(
            String rule, List<String> header, String width) throws IOException {
        confluence.answers(page(), object("version", numbered(4)));
        Path ladder = aFile("ladder.md", file(header, title(THE_LADDER)));

        push.remember(
                LADDER, ladder, "the-hash", MissingNode.getInstance(), MissingNode.getInstance());

        assertEquals(
                Stream.of(
                                object("key", Push.WIDTH_KEYS.get(0), "value", width),
                                object("key", Push.WIDTH_KEYS.get(1), "value", width),
                                object("key", Plan.HASH, "value", "the-hash"),
                                object("key", Plan.WRITTEN, "value", "4"))
                        .map(property -> sent(POST, properties(), property))
                        .toList(),
                confluence.sent);
    }

    static Stream<Arguments> aFileAndTheHeaderThatNamesItsPage() {
        List<String> page = List.of(title(THE_LADDER), "", "Five rungs.");
        return Stream.of(
                Arguments.of(
                        "a file without a header gets one",
                        file(page),
                        file(header(Pages.ID, LADDER), page)),
                Arguments.of(
                        "a header keeps its lines, under the one that names the page",
                        file(header(Pages.WIDTH, "fixed"), page),
                        file(header(Pages.ID, LADDER, Pages.WIDTH, "fixed"), page)),
                Arguments.of(
                        "a header that names another page names this one",
                        file(header(Pages.ID, "999"), page),
                        file(header(Pages.ID, LADDER), page)));
    }

    @ParameterizedTest(name = BY_ITS_RULE)
    @MethodSource("aFileAndTheHeaderThatNamesItsPage")
    void theHeaderOfAFileNamesItsPage(String rule, String file, String named) throws IOException {
        Path ladder = aFile("ladder.md", file);

        Push.nameThePage(ladder, LADDER);

        assertEquals(named, Files.readString(ladder));
    }
}
