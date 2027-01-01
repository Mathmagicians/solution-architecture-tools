package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.atlassian.Storage.Name;

/// The storage format of a page as a test expects it, and as Confluence holds it, built from its
/// parts: a macro with its parameters and its body, a list, a table, a link, and an image. The XML
/// is typed here, so the page a test expects is no copy of the format the code writes; a name is
/// the one [Storage.Name] has.
final class StorageFixtures {

    /// A page a test renders: the id its site has for Jira, the file of the page, and its title
    /// with the empty line under it.
    static final String JIRA_SERVER = "jira-1";

    static final String PAGE = FileFixtures.md("page");
    private static final String GNOMES = "Gnomes | ";
    static final String TITLE = FileFixtures.file(FileFixtures.title(GNOMES + "Page"), "");

    /// the page a text names: by the last part of its title, and by the whole of it
    static final String BURROW = "The Burrow Platform";

    static final String THE_BURROW = GNOMES + BURROW;

    /// The drawing beside the pages, what its file draws, one shape, 100 wide and 50 high, and the
    /// size the drawing has with a margin of one.
    static final String DRAWING = "burrow.drawio";

    static final String SHAPE =
            onItsLine(
                    "<mxGeometry x=\"10\" y=\"20\" width=\"100\" height=\"50\" as=\"geometry\"/>");
    static final String ITS_WIDTH = "102";
    static final String ITS_HEIGHT = "52";

    /// a width of an image that is no whole number, as Confluence holds one
    static final String HALF_THE_PAGE = "50%";

    /// the heading that lists the children of its page, which the code spells where it reads one
    static final String OF_THE_CHILDREN = "Pages";

    /// the row under the head of a table of two columns
    static final String UNDER_THE_HEAD = FileFixtures.separator(2);

    /// A page in columns: its header, a fence of one line, and the code macro the fence becomes.
    static final String IN_COLUMNS =
            FileFixtures.file(FileFixtures.header(Pages.COLUMNS, Storage.CODE_RIGHT));

    static final String FENCE =
            FileFixtures.file(FileFixtures.fence(Trench.BASH, Trench.MAKE_CHECK));
    static final String CODE = codeOf(Trench.BASH, Trench.MAKE_CHECK);

    private StorageFixtures() {}

    /// The code macro a fence of one line becomes, on a line of the page. Text as code, within a
    /// line.
    static String inlineCode(String text) {
        return "<code>%s</code>".formatted(text);
    }

    /// A macro as a push writes it: on a line of its own.
    static String onItsLine(String macro) {
        return macro + FileFixtures.LINE_BREAK;
    }

    /// A text as the storage format holds it: its ampersand and its angles as entities.
    static String escaped(String text) {
        return text.replace("&", Storage.AMP).replace("<", Storage.LT).replace(">", Storage.GT);
    }

    /// A text as an attribute of the storage format holds it: its quote as an entity too.
    static String inAnAttribute(String text) {
        return escaped(text).replace("\"", Storage.QUOT);
    }

    static String codeOf(String language, String line) {
        return onItsLine(code(language, FileFixtures.file(line)));
    }

    /// How a macro opens: with its name.
    static String opens(String name) {
        return "<ac:structured-macro %s=\"%s\">".formatted(Name.AC_NAME, name);
    }

    /// A macro: its name, and what it holds, its parameters before its body.
    static String macro(String name, String... holds) {
        return "%s%s</ac:structured-macro>".formatted(opens(name), String.join("", holds));
    }

    static String parameter(String name, String value) {
        return "<ac:parameter %s=\"%s\">%s</ac:parameter>".formatted(Name.AC_NAME, name, value);
    }

    /// The body of a macro that holds elements of a page.
    static String richText(String... elements) {
        return "<ac:rich-text-body>%s</ac:rich-text-body>".formatted(String.join("", elements));
    }

    /// The body of a code macro: its text, as it stands.
    static String plainText(String text) {
        return "<ac:plain-text-body><![CDATA[%s]]></ac:plain-text-body>".formatted(text);
    }

    /// The code macro of a fence: its language, and the text it holds.
    static String code(String language, String text) {
        return macro(Name.CODE, parameter(Name.LANGUAGE, language), plainText(text));
    }

    /// what Confluence writes on an element and no file does: the version of a macro, the layout a
    /// colleague gave it, the id of the macro, and the id of an element
    static final String ITS_VERSION = " ac:schema-version=\"1\"";

    static final String WIDE_LAYOUT = " data-layout=\"wide\"";
    static final String ITS_MACRO_ID = " ac:macro-id=\"held\"";
    static final String ITS_ID = " local-id=\"held\"";

    /// The macro as Confluence holds one a colleague made wide, with attributes no file writes.
    static String madeWide(String macro) {
        return macro.replaceFirst(">", ITS_VERSION + WIDE_LAYOUT + ">");
    }

    /// The macro of an anchor as a push writes it: its name is its one parameter, which has no name
    /// of its own.
    static String anchor(String name) {
        return macro(Name.ANCHOR, parameter("", name));
    }

    /// The macro as Confluence holds one its editor wrote, with the ids no file writes.
    static String ofTheEditor(String macro) {
        return macro.replaceFirst(">", ITS_VERSION + " ac:local-id=\"held\"" + ITS_MACRO_ID + ">");
    }

    /// A link to an anchor of the page it stands on, as a push writes it: the anchor, and the words
    /// of the link.
    static String anchorLink(String anchor, String words) {
        return "<ac:link ac:anchor=\"%s\"><ac:link-body>%s</ac:link-body></ac:link>"
                .formatted(anchor, words);
    }

    /// A link to an anchor of another page: the anchor, the whole title of that page, and the words
    /// of the link.
    static String anchorLink(String anchor, String title, String words) {
        return anchorLink(anchor, words)
                .replaceFirst(">", "><ri:page ri:content-title=\"%s\"/>".formatted(title));
    }

    /// The link as Confluence holds one to a page of another space, with the key no file writes.
    static String ofTheSpace(String link, String key) {
        String title = " " + Name.CONTENT_TITLE;
        return link.replaceFirst(title, " ri:space-key=\"%s\"".formatted(key) + title);
    }

    /// The link as Confluence holds one its editor wrote, with the version no file writes.
    static String savedAtAVersion(String link) {
        return link.replaceFirst("\"/>", "\" ri:version-at-save=\"17\" />");
    }

    /// The parameter Confluence gives such a macro: how wide the colleague made it.
    static String itsWidth() {
        return parameter("breakoutWidth", "1011");
    }

    /// A list: its tag, and its items.
    static String list(String tag, String... items) {
        return onItsLine(Storage.TAG.formatted(tag))
                + String.join(onItsLine(Storage.LI_END), items)
                + onItsLine("</li></%s>".formatted(tag));
    }

    /// An item of a list, as it opens: its text on a line, and the lists under it.
    static String item(String text, String... under) {
        return onItsLine(Storage.LI + text) + String.join("", under);
    }

    /// A table: its rows.
    static String table(String... rows) {
        return onItsLine(Plan.TABLE) + String.join("", rows) + onItsLine(Plan.TABLE_END);
    }

    /// A row of a table: its cells.
    static String rowOf(String... cells) {
        return onItsLine("<tr>%s</tr>".formatted(String.join("", cells)));
    }

    /// A cell of a row: its tag, a header or none, and what it holds.
    static String cell(String tag, String holds) {
        return "<%s>%s</%s>".formatted(tag, holds, tag);
    }

    /// A link to a page of the mirror: its whole title, and the name the text links it by.
    static String pageLink(String title, String name) {
        return ("<ac:link><ri:page ri:content-title=\"%s\"/><ac:plain-text-link-body>"
                        + "<![CDATA[%s]]></ac:plain-text-link-body></ac:link>")
                .formatted(title, name);
    }

    /// A link: where it leads, and what it shows.
    static String link(String address, String shows) {
        return "<a href=\"%s\">%s</a>".formatted(address, shows);
    }

    /// A smart link: Confluence shows what the address leads to.
    static String smartLink(String address) {
        return "<a href=\"%1$s\" data-card-appearance=\"inline\">%1$s</a>".formatted(address);
    }

    /// An image shown from its address.
    static String imageAt(String alt, String address) {
        return "<ac:image ac:alt=\"%s\"><ri:url ri:value=\"%s\"/></ac:image>"
                .formatted(alt, address);
    }

    /// The image as wide as the width, which its first tag says.
    static String sized(String image, Object width) {
        return image.replaceFirst(">", " ac:width=\"%s\">".formatted(width));
    }

    /// The path of an image in a file of Markdown, with the title that names its size.
    static String ofSize(String path, String size) {
        return "%s \"%s\"".formatted(path, size);
    }
}
