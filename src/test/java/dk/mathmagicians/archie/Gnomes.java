package dk.mathmagicians.archie;

/// The invented people the tests name, each once, and the two teams they are of: a person as a text
/// names one, `@First.Last`, and the account a site has for one.
public final class Gnomes {

    public static final String DIAGNOME = "Diagnome";
    public static final String ARCHIE = "@Archie." + DIAGNOME;
    public static final String GRETA = "@Greta.Gnome";
    public static final String DIGBY = "@Digby.Spade";
    public static final String OLAV = "@Olav.Underhill";

    /// Olav as the letters of `Olav O'Hill` name him
    public static final String OLAV_OHILL = "@Olav.OHill";

    /// the account a site has for each
    public static final String ARCHIES_ACCOUNT = "42:abc-def";

    public static final String GRETAS_ACCOUNT = "77:greta";
    public static final String OLAVS_ACCOUNT = "88:olav";

    /// the teams, as a set of records and a set of pages are named after them
    public static final String BURROW = "burrow";

    public static final String GUILD = "guild";

    /// the project of Jira the burrow has, and an issue of it
    public static final String PROJECT = "TRENCH";

    public static final String AN_ISSUE = PROJECT + "-1";

    private Gnomes() {}

    /// A person as the cache names one: without the sign of a mention.
    public static String named(String person) {
        return person.substring(1);
    }
}
