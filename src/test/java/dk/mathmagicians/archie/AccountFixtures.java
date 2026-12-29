package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.AdrFixtures.line;

import dk.mathmagicians.archie.atlassian.Confluence;
import dk.mathmagicians.archie.atlassian.Jira;
import java.util.Map;

/// What a person names in a file of their own, for the tests that read `.archie`: the names a place
/// gives, the lines of the file, a comment of it, its permissions, and the home folder. The person
/// is invented. A line of the file is built by `AdrFixtures.line`.
final class AccountFixtures {

    /// the home folder of the person, under the folder of a test
    static final String HOME = "home";

    /// the user of Jira the person names
    static final String A_USER = "greta";

    /// The name for an approval as each place has it: the file of the folder, the one of the home
    /// folder, and the environment of a pipeline.
    static final String NAMED_IN_THE_FOLDER = "@Folder";

    static final String NAMED_AT_HOME = "@Home";
    static final String NAMED_BY_A_PIPELINE = "@Pipeline";

    /// the value a name has where no place gives it one
    static final String OTHER = "other";

    /// what a comment of the file says
    static final String MINE = "mine";

    /// The permissions of the file: its owner's alone, as the tool writes it, and read by others.
    static final String FOR_ITS_OWNER = Account.OWNERS;

    static final String READ_BY_OTHERS = "rw-r--r--";

    /// The name of the line that turns the issues on or off for the person, and what it says.
    static final String TURNS_THE_ISSUES = Settings.line(Jira.COMMAND);

    static final String ON = String.valueOf(true);
    static final String OFF = String.valueOf(false);

    /// The lines of a person's file: one that is no line of `archie init`, Greta's name for an
    /// approval, the issues turned off, and the pages turned on.
    static final String A_LINE_OF_THE_PERSON = line(Jira.USER, A_USER);

    static final String GRETAS_NAME = line(Adr.APPROVER, Gnomes.GRETA.name());
    static final String JIRA_OFF = line(TURNS_THE_ISSUES, OFF);
    static final String CONFLUENCE_ON = line(Settings.line(Confluence.COMMAND), ON);

    /// the person turns the decks off, by a variable of the environment
    static final Map<String, String> THE_DECKS_OFF = Map.of(Settings.line(Slidev.SECTION), OFF);

    /// the account of a site a person has in the environment: no site is asked with it
    static final Map<String, String> AN_ACCOUNT =
            Map.of(Confluence.USER, "greta@example.org", Jira.TOKEN, "no-token");

    private AccountFixtures() {}

    /// A comment of the file: `Account` reads past a line by its first character, which it spells
    /// inline.
    static String comment(String says) {
        return SettingsFixtures.COMMENT + " " + says;
    }
}
