package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.atlassian.JsonFixtures.named;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.numbered;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.object;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.results;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/// Confluence as a test says it is: the pages it has, with the answers of the stand-in for each,
/// its body, its properties, its status, and the children of its parent; and the storage format of
/// a body, built from its parts. A path is the one the code asks, by its name there.
final class ConfluenceFixtures {

    /// the first cell of a row: a header, or none
    static final String TH = "th";

    static final String TD = "td";

    /// the day every page of the stand-in was written, the time of that day, and the two as the
    /// site says them
    static final LocalDate WRITTEN_ON = LocalDate.of(2026, 12, 1);

    private static final String AT_NINE = "09:00";
    private static final String WRITTEN_AT = WRITTEN_ON + "T" + AT_NINE + ":00.000Z";

    /// A version as the list of the versions of a page names it: its number, who wrote it, and its
    /// message.
    static Map<String, Object> version(String number, String account, String message) {
        Map<String, Object> version = version(Integer.parseInt(number), message);
        version.put("createdAt", WRITTEN_AT);
        version.put("authorId", account);
        return version;
    }

    /// A line of the log of a page: a version, when it was written, who wrote it, and its message.
    static String logged(String number, String who, String message) {
        String when = Plan.WHEN.formatted(WRITTEN_ON.format(Plan.DAY), AT_NINE);
        return Plan.VERSION.formatted(number, when, who, message).stripTrailing();
    }

    /// A line of the plan: its sign, and what it says.
    static String line(Plan.Sign sign, String what) {
        return Plan.LINE.formatted(sign.sign, what);
    }

    /// A line of the plan that says something of a page.
    static String line(Plan.Sign sign, String page, Object what) {
        return line(sign, Plan.OF_A_PAGE.formatted(page, what));
    }

    /// The lines of a page a push creates, from a file that names no status.
    static String created(String page) {
        return FileFixtures.printed(
                line(Plan.Sign.CREATE, page), line(Plan.Sign.STATUS, page, Trench.DRAFT));
    }

    /// A line of the tree Confluence has: the sign of the page, how deep it stands under the top,
    /// its id, and its title.
    static String listed(Plan.Sign sign, int deep, String id, String title) {
        return line(sign, Plan.DEEPER.repeat(deep) + Plan.LISTED.formatted(id, title));
    }

    /// The line the lines of a set of pages stand under.
    static String ofTheSet(String name) {
        return FileFixtures.printed(Confluence.HEADING.formatted(name));
    }

    static String paragraph(String text) {
        return "<p>%s</p>\n".formatted(text);
    }

    static String heading(String text) {
        return "<h2>%s</h2>\n".formatted(text);
    }

    static String mention(String account) {
        return "<ac:link><ri:user ri:account-id=\"%s\"/></ac:link>".formatted(account);
    }

    /// What the site answers when it is asked who an account is: the name it shows the person by.
    static Map<String, Object> theSiteNames(String person) {
        return results(object("displayName", person));
    }

    static String image(String alt, String file) {
        return "<ac:image ac:alt=\"%s\"><ri:attachment ri:filename=\"%s\"/></ac:image>"
                .formatted(alt, file);
    }

    /// A parameter of the macro of draw.io, typed where its value is a number.
    static String parameter(String key, String type, String value) {
        return "<ac:adf-parameter key=\"%s\"%s>%s</ac:adf-parameter>"
                .formatted(key, type.isEmpty() ? "" : " type=\"" + type + "\"", value);
    }

    /// An attribute of the macro of draw.io.
    static String attribute(String key, String value) {
        return "<ac:adf-attribute key=\"%s\">%s</ac:adf-attribute>".formatted(key, value);
    }

    /// The line the storage format leaves for a drawing, which a push puts the macro in place of.
    static String drawn(String file, String checksum, String width, String height) {
        return String.join(Push.BETWEEN, Push.DRAWING, file, checksum, width, height) + "\n";
    }

    /// The line the storage format leaves for a drawing that has no file beside its page.
    static String drawn(String file) {
        return String.join(Push.BETWEEN, Push.DRAWING, file) + "\n";
    }

    /// The element as Confluence holds it: with the id it gives one, which no file writes.
    static String withAnId(String element) {
        return element.replaceFirst(">", " local-id=\"held\">");
    }

    /// An attachment as a list of attachments names it: its name, and as its comment the checksum
    /// of the file it was sent from.
    static Map<String, Object> attachment(String name, String checksum) {
        return object("title", name, "comment", checksum);
    }

    /// The checksum of a file that holds the text, as an attachment says it.
    static String checksum(String text) {
        return String.valueOf(Checksum.of(text.getBytes(StandardCharsets.UTF_8)));
    }

    /// The width a page is remembered at.
    static String wide(String word) {
        return Push.WIDTH.formatted(word);
    }

    /// A version of a page, with the message it was written with.
    static Map<String, Object> version(int number, String message) {
        Map<String, Object> version = numbered(number);
        version.put("message", message);
        return version;
    }

    /// The body of a page as it is sent.
    static Map<String, Object> body(String storage) {
        return object("representation", Push.STORAGE, "value", storage);
    }

    /// The macro of draw.io that shows the drawing of the name, as far as a pull reads it.
    static String drawing(String name) {
        return ("<ac:adf-extension><ac:adf-node type=\"extension\"><ac:adf-attribute"
                        + " key=\"parameters\">%s</ac:adf-attribute></ac:adf-node>"
                        + "</ac:adf-extension>")
                .formatted(parameter("diagram-name", "", name));
    }

    static String table(String... rows) {
        return Plan.TABLE + "\n" + String.join("", rows) + Plan.TABLE_END + "\n";
    }

    /// A row of two cells, the first one a `TH` or a `TD`.
    static String row(String first, String name, String value) {
        return "<tr><%1$s>%2$s</%1$s><td>%3$s</td></tr>\n".formatted(first, name, value);
    }

    /// The row a push writes the day into.
    static String updated(String first, String day) {
        return Plan.UPDATED_ROW.formatted(first, day) + "\n";
    }

    /// The line a push writes the day into.
    static String updated(String day) {
        return Plan.UPDATED_LINE.formatted(day) + "\n";
    }

    static String layout(String... sections) {
        return Storage.LAYOUT.formatted(String.join("", sections));
    }

    static String asWideAsThePage(String cell) {
        return Storage.WIDE.formatted(cell);
    }

    static String sideBySide(String left, String right) {
        return Storage.SIDE_BY_SIDE.formatted(left, right);
    }

    /// A page as Confluence has it. One a push of a file left has the hash of the file, the version
    /// the push wrote, the message of the push, and the status of the file. A test changes what its
    /// case is about.
    static final class There {
        final String id;
        String parent;
        String title;
        String hash;
        String written = "3";
        String version = "3";
        String message = Trench.MESSAGE;
        String state = Trench.DRAFT;
        String type = "page";
        String storage = "";

        private There(String id, String parent, String title, String hash) {
            this.id = id;
            this.parent = parent;
            this.title = title;
            this.hash = hash;
        }
    }

    private final StandInSite site;
    private final Map<String, There> there = new LinkedHashMap<>();

    ConfluenceFixtures(StandInSite site) {
        this.site = site;
    }

    /// Confluence has the page under the parent, none for a page at the top, with the hash a push
    /// left on it, none for a page no push wrote.
    There has(String id, String parent, String title, String hash) {
        There page = new There(id, parent, title, hash);
        there.put(id, page);
        return page;
    }

    /// Confluence has the version of the page, with the storage format as its body.
    void atVersion(String id, String number, String storage) {
        site.answers(
                Pull.VERSION_OF.formatted(id, number),
                object(
                        "title",
                        there.get(id).title,
                        "body",
                        object(Push.STORAGE, object("value", storage))));
    }

    /// The id Confluence has for a property of a page: the key and the page.
    static String idOf(String key, String page) {
        return key + "-" + page;
    }

    /// A page as a list of children names it.
    static Map<String, Object> child(String id, String title, String type) {
        return object("id", id, "title", title, "type", type);
    }

    /// A property as Confluence holds it, at a version.
    static Map<String, Object> property(String id, String key, String value, int version) {
        return object("id", id, "key", key, "value", value, "version", numbered(version));
    }

    /// The stand-in answers for the pages as they are now.
    void answer() {
        Map<String, List<Object>> children = new LinkedHashMap<>();
        for (There page : there.values()) {
            Map<String, Object> version = version(Integer.parseInt(page.version), page.message);
            version.put("createdAt", WRITTEN_AT);
            site.answers(
                    Plan.PAGE.formatted(page.id),
                    object(
                            "id",
                            page.id,
                            "title",
                            page.title,
                            "spaceId",
                            Trench.SPACE,
                            "version",
                            version));
            site.answers(
                    Pull.PAGE.formatted(page.id),
                    object(
                            "title",
                            page.title,
                            "body",
                            object(Push.STORAGE, object("value", page.storage))));
            held(page.id, Plan.HASH, page.hash);
            held(page.id, Plan.WRITTEN, page.written);
            Push.WIDTH_KEYS.forEach(
                    key -> held(page.id, key, page.hash == null ? null : wide(Push.FULL)));
            site.answers(Plan.STATE.formatted(page.id), object("contentState", named(page.state)));
            if (!page.parent.isEmpty()) {
                children.computeIfAbsent(page.parent, parent -> new ArrayList<>())
                        .add(child(page.id, page.title, page.type));
            }
        }
        children.forEach(
                (parent, under) ->
                        site.answers(Plan.CHILDREN.formatted(parent), results(under.toArray())));
    }

    private void held(String page, String key, String value) {
        site.answers(
                Plan.PROPERTY.formatted(page, key),
                value == null ? results() : results(property(idOf(key, page), key, value, 1)));
    }
}
