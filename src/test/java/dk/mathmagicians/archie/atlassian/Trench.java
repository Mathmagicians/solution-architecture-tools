package dk.mathmagicians.archie.atlassian;

import java.util.List;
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

    /// Greta as Jira shows her
    static final String GRETA_GNOME = "Greta Gnome";

    static final Map<String, Integer> SIZES = Map.of("sm", 48);

    /// the issues of the trench by their summaries, and what is said of them
    static final String DIG = "Dig the trench";

    static final String PUMP = "Pump the water";
    static final String BUILD = "Build the ladder";
    static final String CUT = "Cut a rung";
    static final String DEEP = "Five meters deep.";
    static final String DEEPER = "Six meters deep.";
    static final String WARNING = "Mind the water.";

    /// what a page says of the way out, the command of a code block, and what stands after it
    static final String WE_DIG = "We dig upwards.";

    static final String DIG_UP = "dig up";
    static final String ABOVE_GROUND = "Above ground.";

    /// what the ladder says of its rungs: as it was pushed, as its file says since, and as a
    /// colleague says in Confluence
    static final String FIVE_RUNGS = "Five rungs.";

    static final String FOUR_RUNGS = "Four rungs.";
    static final String SIX_RUNGS = "Six rungs.";

    /// the words its project of Jira has: the types with their ids beside Task, two statuses, a
    /// priority, the labels
    static final String STORY = "Story";

    static final String STORY_ID = "10";
    static final String TASK_ID = "11";
    static final String EPIC = "Epic";
    static final String EPIC_ID = "12";
    static final String SUB_TASK = "Sub-task";
    static final String SUB_TASK_ID = "13";
    static final String TO_DO = "To Do";
    static final String IN_PROGRESS = "In Progress";
    static final String HIGH = "High";
    static final List<String> LABELS = List.of("trench", "deep");

    /// the labels as a header and a line of `show` name them
    static final String LABELLED = String.join(" ", LABELS);

    private Trench() {}

    /// The file of the people with Greta in it.
    static String people() {
        return FileFixtures.people(GRETA, GRETAS_ACCOUNT);
    }
}
