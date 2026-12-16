package dk.mathmagicians.archie.atlassian;

import java.util.Map;

/// The invented team the tests of a site play on: its site, the ids of its pages, its project, and
/// Greta. What the code names, a path, a key of a header, a message, a test takes from the code.
final class Trench {

    static final String SITE = "https://your-site.atlassian.net";
    static final String SPACE = "S1";
    static final String ROOT = "100";
    static final String LADDER = "200";
    static final String THE_LADDER = "Trench | The Ladder";
    static final String PROJECT = "TRENCH";

    /// the status of a page whose file names none
    static final String DRAFT = "Draft";

    /// the message of a version a push of its pages wrote, and the key its site has for draw.io
    static final String MESSAGE = Plan.MIRRORED + "pages";

    static final String DRAWIO_MACRO = "the-key-of-drawio";
    static final String GRETA = "@Greta.Gnome";
    static final String GRETAS_ACCOUNT = "77:greta";

    /// one the file of the people does not name
    static final String OLAV = "@Olav.Underhill";

    static final String OLAVS_ACCOUNT = "88:olav";
    static final Map<String, Integer> SIZES = Map.of("sm", 48);

    private Trench() {}

    /// The file of the people with Greta in it.
    static String people() {
        return FileFixtures.person(GRETA, GRETAS_ACCOUNT);
    }
}
