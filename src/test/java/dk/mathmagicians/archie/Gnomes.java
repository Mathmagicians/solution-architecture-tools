package dk.mathmagicians.archie;

/// The invented people the tests name, each once, and the two teams they are of.
public final class Gnomes {

    /// A person: the name a text has for one, `@First.Last`, the name a site shows, and the account
    /// a site has for one.
    public record Gnome(String name, String shown, String account) {}

    /// Builds a person from what a test knows of one: a part that is left out is null.
    public static final class GnomeBuilder {
        private String name;
        private String shown;
        private String account;

        private GnomeBuilder() {}

        public GnomeBuilder named(String name) {
            this.name = name;
            return this;
        }

        public GnomeBuilder shownAs(String shown) {
            this.shown = shown;
            return this;
        }

        public GnomeBuilder withAccount(String account) {
            this.account = account;
            return this;
        }

        public Gnome build() {
            return new Gnome(name, shown, account);
        }
    }

    public static GnomeBuilder aGnome() {
        return new GnomeBuilder();
    }

    public static final String DIAGNOME = "Diagnome";
    public static final Gnome ARCHIE =
            aGnome().named("@Archie." + DIAGNOME).withAccount("42:abc-def").build();
    public static final Gnome GRETA =
            aGnome().named("@Greta.Gnome").shownAs("Greta Gnome").withAccount("77:greta").build();
    public static final Gnome DIGBY = aGnome().named("@Digby.Spade").build();
    public static final Gnome OLAV =
            aGnome().named("@Olav.Underhill")
                    .shownAs("Olav Underhill")
                    .withAccount("88:olav")
                    .build();

    /// one no cache names
    public static final String NOBODY = "@Nobody.Here";

    /// Olav as the letters of `Olav O'Hill` name him
    public static final String OLAV_OHILL = "@Olav.OHill";

    /// the account of another, which a cache has under the name of Olav
    public static final String ANOTHER_ACCOUNT = "99:other";

    /// the teams, as a set of records and a set of pages are named after them
    public static final String BURROW = "burrow";

    public static final String GUILD = "guild";

    /// the project of Jira the burrow has, and an issue of it
    public static final String PROJECT = "TRENCH";

    private static final String BEFORE_THE_NUMBER = "-";
    public static final String AN_ISSUE = PROJECT + BEFORE_THE_NUMBER + 1;

    private Gnomes() {}

    /// The key of an issue of the project, by its number.
    public static String issue(int number) {
        return PROJECT + BEFORE_THE_NUMBER + number;
    }

    /// A person as the cache names one: without the sign of a mention.
    public static String named(String person) {
        return person.substring(1);
    }
}
