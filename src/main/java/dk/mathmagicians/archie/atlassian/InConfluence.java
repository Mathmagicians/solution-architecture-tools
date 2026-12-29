package dk.mathmagicians.archie.atlassian;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.MissingNode;

/// What a site answers of Confluence, read: a page, a version, a property, an attachment, and a
/// list over its parts. The names Confluence has stand here, and where an answer holds what: a
/// class that asks the site reads the answer through this one.
final class InConfluence {

    /// The names Confluence has for the parts of what it is sent and of what it answers.
    interface Field {
        String ID = "id";
        String TITLE = "title";
        String TYPE = "type";
        String SPACE_ID = "spaceId";
        String PARENT_ID = "parentId";
        String STATUS = "status";
        String BODY = "body";
        String REPRESENTATION = "representation";
        String VALUE = "value";
        String VERSION = "version";
        String NUMBER = "number";
        String MESSAGE = "message";
        String CREATED_AT = "createdAt";
        String AUTHOR_ID = "authorId";
        String KEY = "key";
        String COMMENT = "comment";
        String CONTENT_STATE = "contentState";
        String NAME = "name";
        String COLOUR = "color";
        String DISPLAY_NAME = "displayName";
        String ACCOUNT_IDS = "accountIds";

        /// of a list, and of the part that follows it
        String RESULTS = "results";

        String LINKS = "_links";
        String NEXT = "next";
    }

    /// what Confluence says a child is that is a page
    static final String A_PAGE = "page";

    private InConfluence() {}

    /// The page the site has at the path.
    static Page page(Site site, String path) {
        return new Page(site.get(path));
    }

    /// The children the site lists at the path that are pages, over every part of the list.
    static List<Page> pages(Site site, String path) {
        List<Page> pages = new ArrayList<>();
        for (JsonNode child : each(site, path)) {
            if (Site.text(child.path(Field.TYPE)).equals(A_PAGE)) {
                pages.add(new Page(child));
            }
        }
        return pages;
    }

    /// The versions the site lists at the path, over every part of the list.
    static List<Version> versions(Site site, String path) {
        List<Version> versions = new ArrayList<>();
        each(site, path).forEach(version -> versions.add(new Version(version)));
        return versions;
    }

    /// The property the site has at the path, a missing one where the page has none.
    static Property property(Site site, String path) {
        return new Property(site.get(path).path(Field.RESULTS).path(0));
    }

    /// The attachments the site lists at the path, over every part of the list.
    static List<Attachment> attachments(Site site, String path) {
        List<Attachment> attachments = new ArrayList<>();
        each(site, path).forEach(held -> attachments.add(new Attachment(held)));
        return attachments;
    }

    /// What the site answered an attachment that was put: the first of a list, or the answer
    /// itself.
    static Attachment attached(JsonNode sent) {
        JsonNode first = sent.path(Field.RESULTS).path(0);
        return new Attachment(first.isMissingNode() ? sent : first);
    }

    /// The status the page at the path has, empty where it has none.
    static String state(Site site, String path) {
        return Site.text(site.get(path).path(Field.CONTENT_STATE).path(Field.NAME));
    }

    /// The name the site has for the account, asked at the path.
    static String person(Site site, String path, String account) {
        return Site.text(
                site.send(Site.POST, path, Map.of(Field.ACCOUNT_IDS, List.of(account)))
                        .path(Field.RESULTS)
                        .path(0)
                        .path(Field.DISPLAY_NAME));
    }

    /// A body as Confluence is sent one: the storage format, under the representation that names
    /// it.
    static Map<String, Object> body(String storage) {
        return Map.of(Field.REPRESENTATION, Push.STORAGE, Field.VALUE, storage);
    }

    /// What a list holds, part by part: a part names the path of the one after it.
    private static List<JsonNode> each(Site site, String path) {
        List<JsonNode> all = new ArrayList<>();
        String next = path;
        while (!next.isEmpty()) {
            JsonNode part = site.get(next);
            part.path(Field.RESULTS).forEach(all::add);
            next = Site.text(part.path(Field.LINKS).path(Field.NEXT));
        }
        return all;
    }

    /// A page as Confluence answers it: asked by its id, or a child in the list of its parent.
    record Page(JsonNode answered) {

        String id() {
            return Site.text(answered.path(Field.ID));
        }

        String title() {
            return Site.text(answered.path(Field.TITLE));
        }

        String space() {
            return Site.text(answered.path(Field.SPACE_ID));
        }

        Version version() {
            return new Version(answered.path(Field.VERSION));
        }

        /// Its body in the storage format, where the path asked for it.
        String storage() {
            return Site.text(answered.path(Field.BODY).path(Push.STORAGE).path(Field.VALUE));
        }
    }

    /// A version, as a page, a property, and an attachment carry one, and as the list of the
    /// versions of a page names it.
    record Version(JsonNode answered) {

        /// Its number as the site writes it, empty where the answer has none.
        String number() {
            return Site.text(answered.path(Field.NUMBER));
        }

        long count() {
            return answered.path(Field.NUMBER).asLong();
        }

        String message() {
            return Site.text(answered.path(Field.MESSAGE));
        }

        String at() {
            return Site.text(answered.path(Field.CREATED_AT));
        }

        String author() {
            return Site.text(answered.path(Field.AUTHOR_ID));
        }
    }

    /// A property of a page, missing where the page has none.
    record Property(JsonNode answered) {

        static Property none() {
            return new Property(MissingNode.getInstance());
        }

        String id() {
            return Site.text(answered.path(Field.ID));
        }

        String value() {
            return Site.text(answered.path(Field.VALUE));
        }

        Version version() {
            return new Version(answered.path(Field.VERSION));
        }
    }

    /// An attachment of a page: its comment says the checksum of the file it was sent from.
    record Attachment(JsonNode answered) {

        /// Whether it is the file of the name, as the file is.
        boolean is(String name, String sum) {
            return Site.text(answered.path(Field.TITLE)).equals(name)
                    && Site.text(answered.path(Field.COMMENT)).equals(sum);
        }

        String revision() {
            return new Version(answered.path(Field.VERSION)).number();
        }
    }
}
