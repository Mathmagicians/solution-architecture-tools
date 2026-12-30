package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.Refused;
import dk.mathmagicians.archie.atlassian.InConfluence.Field;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import tools.jackson.databind.JsonNode;

/// What a push writes: a page created or written again, its images and its drawings attached, its
/// status, and the properties that say what was written. The plan decides, and calls this.
final class Push {

    /// the property of a page that has the id
    static final String PROPERTY = Plan.PROPERTIES + "/%s";

    static final String ATTACHMENTS = Plan.PAGE + "/attachments?limit=250";
    static final String ATTACH = "/wiki/rest/api/content/%s/child/attachment";
    static final String STATE = Plan.STATE + "?status=current";
    static final String NO_DRAWING = "%s: the drawing %s has no file beside the page";

    static final String CURRENT = "current";
    static final String STORAGE = "storage";

    /// the line of a body that names a drawing: this mark, the file, its checksum, and the width
    /// and the height of what it draws, with a tab between them
    static final String DRAWING = "@@DRAWIO@@";

    static final String BETWEEN = "\t";
    static final String DRAWING_TYPE = "application/vnd.jgraph.mxfile";

    /// the width a page is shown at, where its header names none, and how Confluence names a width
    static final String FULL = "full";

    static final String WIDTH = "%s-width";

    static final List<String> WIDTH_KEYS =
            List.of("content-appearance-published", "content-appearance-draft");

    /// the colours Confluence shows a status in: on its way, in review, agreed, and any other
    private static final String ON_ITS_WAY = "#FFC400";

    private static final String IN_REVIEW = "#2684FF";
    private static final String AGREED = "#57D9A3";
    static final Map<String, String> COLOURS =
            Map.of(
                    Plan.DRAFT, ON_ITS_WAY,
                    Plan.READY_FOR_REVIEW, IN_REVIEW,
                    Plan.IN_REVIEW, IN_REVIEW,
                    Plan.IN_PROGRESS, IN_REVIEW,
                    Plan.APPROVED, AGREED,
                    Plan.DECIDED, AGREED);

    static final String OTHER_COLOUR = "#8777D9";

    /// the type a PNG is attached with
    static final String PNG = "image/png";

    /// The names draw.io has for the parameters of its macro, and for the types of their values.
    interface Drawio {
        String REVISION = "revision";
        String PAGE = "page-id";
        String NAME = "diagram-name";
        String DISPLAY_NAME = "diagram-display-name";
        String WIDTH = "width";
        String HEIGHT = "height";
        String LOCAL_ID = "local-id";

        /// the end of a local id: which drawing of the page it is
        String COUNTED = "%012d";

        String BOOLEAN = "boolean";
        String INTEGER = "integer";
        String DOUBLE = "double";
    }

    /// the type of a parameter of the macro, where its value is no text
    static final String TYPED = " type=\"%s\"";

    private final Site site;
    private final String message;
    private final String drawioMacro;

    /// The message is what a version a push writes says, and the macro the key Confluence has for
    /// draw.io on the site.
    Push(Site site, String message, String drawioMacro) {
        this.site = site;
        this.message = message;
        this.drawioMacro = drawioMacro;
    }

    /// Creates the page and gives its id. A drawing is an attachment of a page that is there: the
    /// page is created without, and written again with it.
    String create(
            String spaceId,
            String parentId,
            String title,
            Path file,
            String body,
            List<Path> images) {
        String without =
                body.lines()
                        .filter(line -> !line.startsWith(DRAWING))
                        .reduce("", (text, line) -> text + line + "\n");
        Map<String, Object> page = new LinkedHashMap<>();
        page.put(Field.SPACE_ID, spaceId);
        page.put(Field.STATUS, CURRENT);
        page.put(Field.TITLE, title);
        page.put(Field.PARENT_ID, parentId);
        page.put(Field.BODY, InConfluence.body(without));
        String id = new InConfluence.Page(site.send(Site.POST, Plan.PAGES, page)).id();
        attach(id, images);
        if (!without.equals(body)) {
            write(id, "", title, drawn(id, file, body), 2);
        }
        return id;
    }

    /// Writes the page again, as the version after the one it has, under the parent where one is
    /// given. The images and the drawings go first: the body names them.
    void update(
            String id,
            String parentId,
            String title,
            Path file,
            String body,
            List<Path> images,
            long version) {
        attach(id, images);
        write(id, parentId, title, drawn(id, file, body), version + 1);
    }

    private void write(String id, String parentId, String title, String body, long version) {
        Map<String, Object> page = new LinkedHashMap<>();
        page.put(Field.ID, id);
        page.put(Field.STATUS, CURRENT);
        page.put(Field.TITLE, title);
        page.put(Field.BODY, InConfluence.body(body));
        page.put(Field.VERSION, Map.of(Field.NUMBER, version, Field.MESSAGE, message));
        if (!parentId.isEmpty()) {
            page.put(Field.PARENT_ID, parentId);
        }
        site.send(Site.PUT, Plan.PAGE.formatted(id), page);
    }

    /// Each image as an attachment of the page, with the checksum of its file as its comment; an
    /// attachment of that name gets a new version.
    void attach(String id, List<Path> images) {
        for (Path image : images) {
            byte[] bytes = bytes(image);
            site.attach(
                    ATTACH.formatted(id),
                    image.getFileName().toString(),
                    bytes,
                    type(image),
                    String.valueOf(Checksum.of(bytes)));
        }
    }

    private static String type(Path image) {
        String name = image.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(Pages.SVG)) {
            return "image/svg+xml";
        } else if (name.endsWith(".png")) {
            return PNG;
        } else if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (name.endsWith(".gif")) {
            return "image/gif";
        }
        return "application/octet-stream";
    }

    private static byte[] bytes(Path file) {
        try {
            return Files.readAllBytes(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// The body with the macro of draw.io in place of each line that names a drawing. A drawing is
    /// an attachment of the page, sent when the page holds none of that name with the checksum of
    /// the file as its comment.
    private String drawn(String id, Path file, String body) {
        if (body.lines().noneMatch(line -> line.startsWith(DRAWING))) {
            return body;
        }
        drawable(file, body);
        List<InConfluence.Attachment> attachments =
                InConfluence.attachments(site, ATTACHMENTS.formatted(id));
        Path beside = file.toAbsolutePath().getParent();
        List<String> lines = new ArrayList<>();
        int count = 0;
        for (String line : body.lines().toList()) {
            if (!line.startsWith(DRAWING)) {
                lines.add(line);
                continue;
            }
            String[] drawing = line.split(BETWEEN);
            String name = drawing[1];
            String sum = drawing[2];
            String revision = "";
            for (InConfluence.Attachment attachment : attachments) {
                if (attachment.is(name, sum)) {
                    revision = attachment.revision();
                    break;
                }
            }
            if (revision.isEmpty()) {
                JsonNode sent =
                        site.attach(
                                ATTACH.formatted(id),
                                name,
                                bytes(beside.resolve(name)),
                                DRAWING_TYPE,
                                sum);
                revision = InConfluence.attached(sent).revision();
            }
            lines.add(macro(id, name, sum, drawing[3], drawing[4], revision, ++count));
        }
        return String.join("\n", lines) + "\n";
    }

    /// Refuses a line that names a drawing without its file: the page does not hold that drawing,
    /// and no file is beside it to draw it from.
    static void drawable(Path file, String body) {
        for (String line : body.lines().toList()) {
            String[] drawing = line.split(BETWEEN);
            if (line.startsWith(DRAWING) && drawing.length < 3) {
                throw new Refused(NO_DRAWING, file, drawing[1]);
            }
        }
    }

    /// The images the page does not hold as their files are: an attachment says the checksum of the
    /// file it was sent from in its comment.
    static List<Path> unsent(Site site, String id, List<Path> images) {
        if (images.isEmpty()) {
            return images;
        }
        List<InConfluence.Attachment> attachments =
                InConfluence.attachments(site, ATTACHMENTS.formatted(id));
        List<Path> unsent = new ArrayList<>();
        for (Path image : images) {
            String name = image.getFileName().toString();
            String sum = String.valueOf(Checksum.of(bytes(image)));
            boolean held = false;
            for (InConfluence.Attachment attachment : attachments) {
                held |= attachment.is(name, sum);
            }
            if (!held) {
                unsent.add(image);
            }
        }
        return unsent;
    }

    /// How the id of a macro of draw.io opens: with the checksum of the file it was drawn from, so
    /// a page says which file its drawing is.
    static String drawnFrom(String sum) {
        return "%08x-0000-4000-8000-".formatted(Long.parseLong(sum));
    }

    private String macro(
            String page,
            String name,
            String sum,
            String width,
            String height,
            String revision,
            int count) {
        String local = drawnFrom(sum) + Drawio.COUNTED.formatted(count);
        String node =
                "<ac:adf-node type=\"extension\"><ac:adf-attribute key=\"extension-key\">"
                        + drawioMacro
                        + "</ac:adf-attribute><ac:adf-attribute key=\"extension-type\">"
                        + "com.atlassian.ecosystem</ac:adf-attribute>"
                        + "<ac:adf-attribute key=\"parameters\">"
                        + parameter("layout", "", "extension")
                        + parameter(
                                "guest-params",
                                "",
                                parameter("p-center", Drawio.BOOLEAN, String.valueOf(false))
                                        + parameter("zoom", Drawio.INTEGER, "100")
                                        + parameter(Drawio.REVISION, Drawio.INTEGER, revision)
                                        + parameter("lbox", Drawio.BOOLEAN, String.valueOf(true))
                                        + parameter(Drawio.PAGE, "", page)
                                        + parameter(
                                                Drawio.DISPLAY_NAME,
                                                "",
                                                name.replaceFirst("\\.drawio$", ""))
                                        + parameter("simple", Drawio.BOOLEAN, String.valueOf(false))
                                        + parameter(Drawio.NAME, "", name)
                                        + parameter(Drawio.WIDTH, Drawio.DOUBLE, width)
                                        + parameter(Drawio.HEIGHT, Drawio.DOUBLE, height))
                        + parameter("forge-environment", "", "PRODUCTION")
                        + parameter(Drawio.LOCAL_ID, "", local)
                        + parameter(
                                "extension-id", "", "ari:cloud:ecosystem::extension/" + drawioMacro)
                        + parameter("extension-title", "", "draw.io Diagram")
                        + "</ac:adf-attribute>"
                        + "<ac:adf-attribute key=\"text\">draw.io Diagram</ac:adf-attribute>"
                        + "<ac:adf-attribute key=\"layout\">default</ac:adf-attribute>"
                        + "<ac:adf-attribute key=\"local-id\">"
                        + local
                        + "</ac:adf-attribute></ac:adf-node>";
        return "<ac:adf-extension>"
                + node
                + "<ac:adf-fallback>"
                + node
                + "</ac:adf-fallback></ac:adf-extension>";
    }

    private static String parameter(String key, String type, String value) {
        return "<ac:adf-parameter key=\""
                + key
                + "\""
                + (type.isEmpty() ? "" : TYPED.formatted(type))
                + ">"
                + value
                + "</ac:adf-parameter>";
    }

    /// The header of the file names the page, so the page is found when its title changes.
    static void nameThePage(Path file, String id) {
        Pages.name(file, Pages.ID, id);
    }

    /// The page gets the status, in its colour.
    void status(String id, String status) {
        site.send(
                Site.PUT,
                STATE.formatted(id),
                Map.of(
                        Field.NAME,
                        status,
                        Field.COLOUR,
                        COLOURS.getOrDefault(status, OTHER_COLOUR)));
    }

    /// What says a page was written: its width, the hash of what was written, and the version the
    /// write gave it. A property is what Confluence answered for it, missing on a new page.
    void remember(
            String id,
            Path file,
            String hash,
            InConfluence.Property hashed,
            InConfluence.Property written) {
        String width = Pages.header(file, Pages.WIDTH);
        for (String key : WIDTH_KEYS) {
            keep(id, key, WIDTH.formatted(width.isEmpty() ? FULL : width), property(id, key));
        }
        keep(id, Plan.HASH, hash, hashed);
        keep(
                id,
                Plan.WRITTEN,
                InConfluence.page(site, Plan.PAGE.formatted(id)).version().number(),
                written);
    }

    /// The property of a page as Confluence answers it, a missing one where the page has none.
    InConfluence.Property property(String id, String key) {
        return InConfluence.property(site, Plan.PROPERTY.formatted(id, key));
    }

    /// The page has the property with the value.
    private void keep(String id, String key, String value, InConfluence.Property property) {
        keep(site, id, key, value, property);
    }

    /// The page of the site has the property with the value.
    static void keep(
            Site site, String id, String key, String value, InConfluence.Property property) {
        String propertyId = property.id();
        if (propertyId.isEmpty()) {
            site.send(
                    Site.POST,
                    Plan.PROPERTIES.formatted(id),
                    Map.of(Field.KEY, key, Field.VALUE, value));
        } else if (!property.value().equals(value)) {
            Map<String, Object> next = new LinkedHashMap<>();
            next.put(Field.KEY, key);
            next.put(Field.VALUE, value);
            next.put(Field.VERSION, Map.of(Field.NUMBER, property.version().count() + 1));
            site.send(Site.PUT, PROPERTY.formatted(id, propertyId), next);
        }
    }
}
