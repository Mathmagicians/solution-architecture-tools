package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.Refused;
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

    private static final String PAGES = "/wiki/api/v2/pages";
    private static final String PAGE = PAGES + "/%s";
    private static final String PROPERTIES = PAGE + "/properties";
    private static final String PROPERTY = PROPERTIES + "/%s";
    private static final String ATTACHMENTS = PAGE + "/attachments?limit=250";
    private static final String ATTACH = "/wiki/rest/api/content/%s/child/attachment";
    private static final String STATE = "/wiki/rest/api/content/%s/state?status=current";

    private static final String CURRENT = "current";
    private static final String STORAGE = "storage";
    static final String DRAWING = "@@DRAWIO@@";
    private static final String NO_DRAWING = "%s: the drawing %s has no file beside the page";
    private static final String DRAWING_TYPE = "application/vnd.jgraph.mxfile";
    private static final String HEADER = "---";
    private static final String ID_LINE = Pages.ID + ": ";

    /// the width a page is shown at, where its header names none
    private static final String FULL = "full";

    private static final List<String> WIDTH_KEYS =
            List.of("content-appearance-published", "content-appearance-draft");

    /// the colours Confluence shows a status in: on its way, in review, agreed, and any other
    private static final Map<String, String> COLOURS =
            Map.of(
                    "Draft", "#FFC400",
                    "Ready for review", "#2684FF",
                    "In review", "#2684FF",
                    "In progress", "#2684FF",
                    "Approved", "#57D9A3",
                    "Decided", "#57D9A3");

    private static final String OTHER_COLOUR = "#8777D9";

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
        page.put("spaceId", spaceId);
        page.put("status", CURRENT);
        page.put("title", title);
        page.put("parentId", parentId);
        page.put("body", Map.of("representation", STORAGE, "value", without));
        String id = Site.text(site.send("POST", PAGES, page).path("id"));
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
        page.put("id", id);
        page.put("status", CURRENT);
        page.put("title", title);
        page.put("body", Map.of("representation", STORAGE, "value", body));
        page.put("version", Map.of("number", version, "message", message));
        if (!parentId.isEmpty()) {
            page.put("parentId", parentId);
        }
        site.send("PUT", PAGE.formatted(id), page);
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
        if (name.endsWith(".svg")) {
            return "image/svg+xml";
        } else if (name.endsWith(".png")) {
            return "image/png";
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
        JsonNode attachments = site.get(ATTACHMENTS.formatted(id)).path("results");
        Path beside = file.toAbsolutePath().getParent();
        List<String> lines = new ArrayList<>();
        int count = 0;
        for (String line : body.lines().toList()) {
            if (!line.startsWith(DRAWING)) {
                lines.add(line);
                continue;
            }
            String[] drawing = line.split("\t");
            String name = drawing[1];
            String sum = drawing[2];
            String revision = "";
            for (JsonNode attachment : attachments) {
                if (Site.text(attachment.path("title")).equals(name)
                        && Site.text(attachment.path("comment")).equals(sum)) {
                    revision = Site.text(attachment.path("version").path("number"));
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
                JsonNode first = sent.path("results").path(0);
                revision =
                        Site.text(
                                (first.isMissingNode() ? sent : first)
                                        .path("version")
                                        .path("number"));
            }
            lines.add(macro(id, name, sum, drawing[3], drawing[4], revision, ++count));
        }
        return String.join("\n", lines) + "\n";
    }

    /// Refuses a line that names a drawing without its file: the page does not hold that drawing,
    /// and no file is beside it to draw it from.
    static void drawable(Path file, String body) {
        for (String line : body.lines().toList()) {
            String[] drawing = line.split("\t");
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
        JsonNode attachments = site.get(ATTACHMENTS.formatted(id)).path("results");
        List<Path> unsent = new ArrayList<>();
        for (Path image : images) {
            String name = image.getFileName().toString();
            String sum = String.valueOf(Checksum.of(bytes(image)));
            boolean held = false;
            for (JsonNode attachment : attachments) {
                held |=
                        Site.text(attachment.path("title")).equals(name)
                                && Site.text(attachment.path("comment")).equals(sum);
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
        String local = drawnFrom(sum) + "%012d".formatted(count);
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
                                parameter("p-center", "boolean", "false")
                                        + parameter("zoom", "integer", "100")
                                        + parameter("revision", "integer", revision)
                                        + parameter("lbox", "boolean", "true")
                                        + parameter("page-id", "", page)
                                        + parameter(
                                                "diagram-display-name",
                                                "",
                                                name.replaceFirst("\\.drawio$", ""))
                                        + parameter("simple", "boolean", "false")
                                        + parameter("diagram-name", "", name)
                                        + parameter("width", "double", width)
                                        + parameter("height", "double", height))
                        + parameter("forge-environment", "", "PRODUCTION")
                        + parameter("local-id", "", local)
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
                + (type.isEmpty() ? "" : " type=\"" + type + "\"")
                + ">"
                + value
                + "</ac:adf-parameter>";
    }

    /// The header of the file names the page, so the page is found when its title changes.
    static void nameThePage(Path file, String id) {
        List<String> lines = Text.lines(file);
        List<String> named = new ArrayList<>();
        if (lines.isEmpty() || !lines.get(0).equals(HEADER)) {
            named.addAll(List.of(HEADER, ID_LINE + id, HEADER));
            named.addAll(lines);
        } else {
            int end = Pages.body(lines);
            named.add(HEADER);
            named.add(ID_LINE + id);
            for (int at = 1; at < lines.size(); at++) {
                if (at < end && lines.get(at).startsWith(Pages.ID + ":")) {
                    continue;
                }
                named.add(lines.get(at));
            }
        }
        try {
            Files.writeString(file, String.join("\n", named) + "\n");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// The page gets the status, in its colour.
    void status(String id, String status) {
        site.send(
                "PUT",
                STATE.formatted(id),
                Map.of("name", status, "color", COLOURS.getOrDefault(status, OTHER_COLOUR)));
    }

    /// What says a page was written: its width, the hash of what was written, and the version the
    /// write gave it. A property is what Confluence answered for it, missing on a new page.
    void remember(String id, Path file, String hash, JsonNode hashed, JsonNode written) {
        String width = Pages.header(file, Pages.WIDTH);
        for (String key : WIDTH_KEYS) {
            keep(id, key, (width.isEmpty() ? FULL : width) + "-width", property(id, key));
        }
        keep(id, Plan.HASH, hash, hashed);
        keep(
                id,
                Plan.WRITTEN,
                Site.text(site.get(PAGE.formatted(id)).path("version").path("number")),
                written);
    }

    /// The property of a page as Confluence answers it, a missing node where the page has none.
    JsonNode property(String id, String key) {
        return site.get(PROPERTIES.formatted(id) + "?key=" + key).path("results").path(0);
    }

    /// The page has the property with the value.
    private void keep(String id, String key, String value, JsonNode property) {
        keep(site, id, key, value, property);
    }

    /// The page of the site has the property with the value.
    static void keep(Site site, String id, String key, String value, JsonNode property) {
        String propertyId = Site.text(property.path("id"));
        if (propertyId.isEmpty()) {
            site.send("POST", PROPERTIES.formatted(id), Map.of("key", key, "value", value));
        } else if (!Site.text(property.path("value")).equals(value)) {
            Map<String, Object> next = new LinkedHashMap<>();
            next.put("key", key);
            next.put("value", value);
            next.put(
                    "version",
                    Map.of("number", property.path("version").path("number").asLong() + 1));
            site.send("PUT", PROPERTY.formatted(id, propertyId), next);
        }
    }
}
