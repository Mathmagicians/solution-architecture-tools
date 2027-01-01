package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.atlassian.JsonFixtures.numbered;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.object;
import static dk.mathmagicians.archie.atlassian.JsonFixtures.results;

import dk.mathmagicians.archie.atlassian.InConfluence.Field;
import dk.mathmagicians.archie.atlassian.Storage.Name;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/// Confluence as a test says it is: the pages it has, with the answers of the stand-in for each,
/// its body, its properties, its status, and the children of its parent; and the storage format of
/// a body, built from its parts. A path is the one the code asks, by its name there.
final class ConfluenceFixtures {

    /// what Confluence says a child is that is no page
    static final String A_WHITEBOARD = "whiteboard";

    /// the first cell of a row: a header, or none
    static final String TH = "th";

    static final String TD = "td";

    /// the day every page of the stand-in was written, as a page says it, the time of that day, and
    /// the two as the site says them
    static final LocalDate WRITTEN_ON = LocalDate.of(2026, 12, 1);

    /// a line of a help that explains a sign, as a pattern reads it: the sign, spaces, and words
    private static final String A_SIGN_EXPLAINED = "^ +%s {2,}\\S";

    static final String THAT_DAY = Plan.DAY.format(WRITTEN_ON);
    private static final String AT_NINE = "09:00";
    private static final String WRITTEN_AT = WRITTEN_ON + "T" + AT_NINE + ":00.000Z";

    /// A version as the list of the versions of a page names it: its number, who wrote it, and its
    /// message.
    static Map<String, Object> version(String number, String account, String message) {
        Map<String, Object> version = version(Integer.parseInt(number), message);
        version.put(Field.CREATED_AT, WRITTEN_AT);
        version.put(Field.AUTHOR_ID, account);
        return version;
    }

    /// A line of the log of a page: a version, when it was written, who wrote it, and its message.
    static String logged(String number, String who, String message) {
        String when = Plan.WHEN.formatted(THAT_DAY, AT_NINE);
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

    /// Whether a help explains a sign: a line of it opens with the sign, and says more after it.
    static boolean explains(String help, Plan.Sign sign) {
        String opens = Pattern.quote(String.valueOf(sign.sign));
        return Pattern.compile(A_SIGN_EXPLAINED.formatted(opens), Pattern.MULTILINE)
                .matcher(help)
                .find();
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

    /// The line of a page of the team in the tree Confluence has.
    static String listed(Plan.Sign sign, int deep, Trench.Page page) {
        return listed(sign, deep, page.id(), page.title());
    }

    /// The line the lines of a set of pages stand under.
    static String ofTheSet(String name) {
        return FileFixtures.printed(Confluence.HEADING.formatted(name));
    }

    static String paragraph(String text) {
        return StorageFixtures.onItsLine("<p>%s</p>".formatted(text));
    }

    static String heading(String text) {
        return StorageFixtures.onItsLine("<h2>%s</h2>".formatted(text));
    }

    static String strong(String text) {
        return "<strong>%s</strong>".formatted(text);
    }

    static String mention(String account) {
        return "<ac:link><ri:user ri:account-id=\"%s\"/></ac:link>".formatted(account);
    }

    /// What the site answers when it is asked who an account is: the name it shows the person by.
    static Map<String, Object> theSiteNames(String person) {
        return results(object(Field.DISPLAY_NAME, person));
    }

    /// What the site is asked, to say who an account is.
    static Map<String, Object> whoIs(String account) {
        return object(Field.ACCOUNT_IDS, List.of(account));
    }

    static String image(String alt, String file) {
        return "<ac:image ac:alt=\"%s\"><ri:attachment ri:filename=\"%s\"/></ac:image>"
                .formatted(alt, file);
    }

    /// A fold: the macro with its title, none for a fold without one, around the elements of its
    /// body.
    static String expand(String title, String... elements) {
        return StorageFixtures.onItsLine(
                StorageFixtures.macro(
                        Name.EXPAND,
                        title.isEmpty() ? "" : StorageFixtures.parameter(Name.TITLE, title),
                        StorageFixtures.richText(
                                FileFixtures.LINE_BREAK + String.join("", elements))));
    }

    /// Words a colleague put a comment on.
    static String commented(String words) {
        return "<ac:inline-comment-marker ac:ref=\"held\">%s</ac:inline-comment-marker>"
                .formatted(words);
    }

    /// The macro of the contents as a colleague put it on a page: no file holds it.
    static String contents() {
        return StorageFixtures.ofTheEditor(StorageFixtures.macro(Trench.CONTENTS));
    }

    /// What a push loses with the macro of the contents, and the line of its file it stood in.
    static String theContentsLostIn(String line) {
        return Kept.LOST.formatted(FromStorage.A_MACRO.formatted(Trench.CONTENTS), line);
    }

    /// Words as a colleague marked them italic on a page: no file holds the mark.
    static String italic(String words) {
        return StorageFixtures.cell(Trench.ITALIC, words);
    }

    /// What a push loses with words marked italic, and the line of its file they stand in.
    static String theItalicLostIn(String line) {
        return Kept.LOST.formatted(FromStorage.AN_ELEMENT.formatted(Trench.ITALIC), line);
    }

    /// What a push loses with a comment on the words, and the line of its file they stand in.
    static String theCommentLostOn(String words, String line) {
        return Kept.LOST.formatted(Kept.A_COMMENT.formatted(words), line);
    }

    /// The text with the addition before the first place the mark stands.
    private static String before(String mark, String text, String addition) {
        int at = text.indexOf(mark);
        return text.substring(0, at) + addition + text.substring(at);
    }

    /// The elements as Confluence holds them: on one line, without the breaks between them.
    static String asHeld(String... elements) {
        return String.join("", elements).replace(">" + FileFixtures.LINE_BREAK, ">");
    }

    /// What a push writes of the parts: a part a line.
    static String written(String... parts) {
        return Stream.of(parts)
                .map(
                        part ->
                                part.endsWith(FileFixtures.LINE_BREAK)
                                        ? part
                                        : StorageFixtures.onItsLine(part))
                .collect(Collectors.joining());
    }

    /// The empty paragraph Confluence holds where a colleague left a line open.
    static String emptyLine() {
        return StorageFixtures.onItsLine("<p" + StorageFixtures.ITS_ID + " />");
    }

    /// The table as Confluence holds it after a colleague widened it: on one line, with its layout
    /// and the width of a column, which no file writes.
    static String widenedTable(String table) {
        return StorageFixtures.onItsLine(widened(asHeld(table)));
    }

    /// A table under the layout and the width of a column a colleague gave it: what a push writes
    /// of the rows its file gives in the place of a widened table.
    static String widened(String table) {
        return before(
                Plan.TABLE_BODY,
                ofWideLayout(table),
                "<colgroup><col style=\"width: 90px;\" /></colgroup>");
    }

    /// A table with the layout a colleague gave it, and no width of a column.
    static String ofWideLayout(String table) {
        return before(">", table, StorageFixtures.WIDE_LAYOUT);
    }

    /// The fold as Confluence holds it after a colleague widened it: with the id of its macro and
    /// its width, which no file writes.
    static String widenedFold(String fold) {
        String attributes =
                StorageFixtures.ITS_VERSION
                        + StorageFixtures.WIDE_LAYOUT
                        + StorageFixtures.ITS_MACRO_ID;
        return before(Kept.BODY, before(">", fold, attributes), StorageFixtures.itsWidth());
    }

    /// A parameter of the macro of draw.io, typed where its value is a number.
    static String parameter(String key, String type, String value) {
        return "<ac:adf-parameter key=\"%s\"%s>%s</ac:adf-parameter>"
                .formatted(key, type.isEmpty() ? "" : Push.TYPED.formatted(type), value);
    }

    /// An attribute of the macro of draw.io.
    static String attribute(String key, String value) {
        return "<ac:adf-attribute key=\"%s\">%s</ac:adf-attribute>".formatted(key, value);
    }

    /// The line the storage format leaves for a drawing, which a push puts the macro in place of.
    static String drawn(String file, String checksum, String width, String height) {
        return StorageFixtures.onItsLine(
                String.join(Push.BETWEEN, Push.DRAWING, file, checksum, width, height));
    }

    /// The line the storage format leaves for a drawing of the team.
    static String drawn(Trench.Drawing drawing) {
        return drawn(drawing.file(), drawing.checksum(), drawing.width(), drawing.height());
    }

    /// The line the storage format leaves for a drawing that has no file beside its page.
    static String drawn(String file) {
        return StorageFixtures.onItsLine(String.join(Push.BETWEEN, Push.DRAWING, file));
    }

    /// What the macro of draw.io a push writes names: the key the site has for it, the page, and
    /// the drawing by its file, at the revision, with the name draw.io shows it by, and its size.
    static List<String> theMacroNames(String page, Trench.Drawing drawing, String revision) {
        return List.of(
                attribute("extension-key", Trench.DRAWIO_MACRO),
                parameter(Push.Drawio.REVISION, Push.Drawio.INTEGER, revision),
                parameter(Push.Drawio.PAGE, "", page),
                parameter(Push.Drawio.NAME, "", drawing.file()),
                parameter(Push.Drawio.DISPLAY_NAME, "", drawing.name()),
                parameter(Push.Drawio.WIDTH, Push.Drawio.DOUBLE, drawing.width()),
                parameter(Push.Drawio.HEIGHT, Push.Drawio.DOUBLE, drawing.height()));
    }

    /// The element as Confluence holds it: with the id it gives one, which no file writes.
    static String withAnId(String element) {
        return element.replaceFirst(">", StorageFixtures.ITS_ID + ">");
    }

    /// An attachment as a list of attachments names it: its name, and as its comment the checksum
    /// of the file it was sent from.
    static Map<String, Object> attachment(String name, String checksum) {
        return object(Field.TITLE, name, Field.COMMENT, checksum);
    }

    /// The attachment as the list names one Confluence holds at a revision.
    static Map<String, Object> attachment(String name, String checksum, int revision) {
        Map<String, Object> attachment = attachment(name, checksum);
        attachment.put(Field.VERSION, numbered(revision));
        return attachment;
    }

    /// What Confluence answers where it is asked for a page, an attachment, or a property that is
    /// at the version.
    static Map<String, Object> at(int version) {
        return object(Field.VERSION, numbered(version));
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
        version.put(Field.MESSAGE, message);
        return version;
    }

    /// The body of a page as it is sent.
    static Map<String, Object> body(String storage) {
        return object(Field.REPRESENTATION, Push.STORAGE, Field.VALUE, storage);
    }

    /// What Confluence answers a push that creates a page: the id it gave the page.
    static Map<String, Object> createdAs(String id) {
        return object(Field.ID, id);
    }

    /// A page of the team as a push sends it to create it: in the space of the team, under its
    /// parent, with the storage format as its body.
    static Map<String, Object> toCreate(Trench.Page page, String storage) {
        return object(
                Field.SPACE_ID,
                Trench.SPACE,
                Field.STATUS,
                Push.CURRENT,
                Field.TITLE,
                page.title(),
                Field.PARENT_ID,
                page.parent(),
                Field.BODY,
                body(storage));
    }

    /// A page of the team as a push sends it to write the version, under the parent where it names
    /// one.
    static Map<String, Object> toWrite(
            Trench.Page page, String parent, String storage, int version) {
        Map<String, Object> written =
                object(
                        Field.ID,
                        page.id(),
                        Field.STATUS,
                        Push.CURRENT,
                        Field.TITLE,
                        page.title(),
                        Field.BODY,
                        body(storage),
                        Field.VERSION,
                        version(version, Trench.MESSAGE));
        if (!parent.isEmpty()) {
            written.put(Field.PARENT_ID, parent);
        }
        return written;
    }

    /// The storage format a push sent as the body of a page.
    static String storageOf(StandInSite.Sent sent) {
        return sent.body().path(Field.BODY).path(Field.VALUE).asString();
    }

    /// The version a push sent a page as.
    static int versionOf(StandInSite.Sent sent) {
        return sent.body().path(Field.VERSION).path(Field.NUMBER).asInt();
    }

    /// The status of a page as a push sends it: its name, in its colour.
    static Map<String, Object> inColour(String status, String colour) {
        Map<String, Object> state = object(Field.NAME, status);
        state.put(Field.COLOUR, colour);
        return state;
    }

    /// A property as a push sends it where the page has none of the key.
    static Map<String, Object> toKeep(String key, String value) {
        return object(Field.KEY, key, Field.VALUE, value);
    }

    /// A property as a push sends it to write the version.
    static Map<String, Object> toKeep(String key, String value, int version) {
        Map<String, Object> kept = toKeep(key, value);
        kept.put(Field.VERSION, numbered(version));
        return kept;
    }

    /// The macro of draw.io that shows the drawing of the name, as far as a pull reads it.
    static String drawing(String name) {
        return extension(parameter(Push.Drawio.NAME, "", name));
    }

    /// The macro of a drawing a push drew from a file of the checksum: its id opens with the
    /// checksum.
    static String drawnFrom(String name, String checksum) {
        return extension(
                parameter(Push.Drawio.NAME, "", name)
                        + parameter(
                                Push.Drawio.LOCAL_ID,
                                "",
                                Push.drawnFrom(checksum) + Push.Drawio.COUNTED.formatted(1)));
    }

    private static String extension(String parameters) {
        return "<ac:adf-extension><ac:adf-node type=\"extension\">%s</ac:adf-node></ac:adf-extension>"
                .formatted(attribute("parameters", parameters));
    }

    static String table(String... rows) {
        return StorageFixtures.table(rows);
    }

    /// The row that heads a table: a header a cell.
    static String headerRow(String... cells) {
        return StorageFixtures.rowOf(
                Stream.of(cells)
                        .map(cell -> Storage.ELEMENT.formatted(TH, cell))
                        .toArray(String[]::new));
    }

    /// A row of two cells, the first one a `TH` or a `TD`.
    static String row(String first, String name, String value) {
        return StorageFixtures.onItsLine(
                "<tr><%1$s>%2$s</%1$s><td>%3$s</td></tr>".formatted(first, name, value));
    }

    /// The row a push writes the day into.
    static String updated(String first, String day) {
        return StorageFixtures.onItsLine(Plan.UPDATED_ROW.formatted(first, day));
    }

    /// The line a push writes the day into.
    static String updated(String day) {
        return StorageFixtures.onItsLine(Plan.UPDATED_LINE.formatted(day));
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
        String written = Trench.THE_PUSHED_VERSION;
        String version = Trench.THE_PUSHED_VERSION;
        String message = Trench.MESSAGE;
        String state = Trench.DRAFT;
        String type = InConfluence.A_PAGE;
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

    /// Confluence has the page of the team under its parent, as no push wrote it.
    There has(Trench.Page page) {
        return has(page.id(), page.parent(), page.title(), null);
    }

    /// A page as Confluence answers with it: its title, and the storage format as its body.
    private static Map<String, Object> withItsBody(String title, String storage) {
        return object(
                Field.TITLE, title, Field.BODY, object(Push.STORAGE, object(Field.VALUE, storage)));
    }

    /// Confluence has the version of the page, with the storage format as its body.
    void atVersion(String id, String number, String storage) {
        site.answers(
                Pull.VERSION_OF.formatted(id, number), withItsBody(there.get(id).title, storage));
    }

    /// Whether a call is to the page: its path holds the id as a part.
    static boolean isTo(String page, String call) {
        return call.contains(FileFixtures.path("", page));
    }

    /// The address of the part of a list after its first.
    static String theNextPart(String first) {
        return first + "&cursor=next";
    }

    /// A part of a list that goes on: what was found, and the address of the part after it.
    static Map<String, Object> goingOn(String next, Object... found) {
        Map<String, Object> part = results(found);
        part.put(Field.LINKS, object(Field.NEXT, next));
        return part;
    }

    /// The id Confluence has for a property of a page: the key and the page.
    static String idOf(String key, String page) {
        return key + "-" + page;
    }

    /// A page as a list of children names it.
    static Map<String, Object> child(String id, String title, String type) {
        return object(Field.ID, id, Field.TITLE, title, Field.TYPE, type);
    }

    /// A page of the team as a list of children names it.
    static Map<String, Object> child(Trench.Page page) {
        return child(page.id(), page.title(), InConfluence.A_PAGE);
    }

    /// A property as Confluence holds it, at a version.
    static Map<String, Object> property(String id, String key, String value, int version) {
        Map<String, Object> property = toKeep(key, value, version);
        property.put(Field.ID, id);
        return property;
    }

    /// The stand-in answers for the pages as they are now.
    void answer() {
        Map<String, List<Object>> children = new LinkedHashMap<>();
        for (There page : there.values()) {
            Map<String, Object> version = version(Integer.parseInt(page.version), page.message);
            version.put(Field.CREATED_AT, WRITTEN_AT);
            site.answers(
                    Plan.PAGE.formatted(page.id),
                    object(
                            Field.ID,
                            page.id,
                            Field.TITLE,
                            page.title,
                            Field.SPACE_ID,
                            Trench.SPACE,
                            Field.VERSION,
                            version));
            site.answers(Pull.PAGE.formatted(page.id), withItsBody(page.title, page.storage));
            held(page.id, Plan.HASH, page.hash);
            held(page.id, Plan.WRITTEN, page.written);
            Push.WIDTH_KEYS.forEach(
                    key -> held(page.id, key, page.hash == null ? null : wide(Push.FULL)));
            site.answers(
                    Plan.STATE.formatted(page.id),
                    object(Field.CONTENT_STATE, object(Field.NAME, page.state)));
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
