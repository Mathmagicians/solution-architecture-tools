package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.Gnomes;
import dk.mathmagicians.archie.SettingsFixtures;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/// The invented team the tests of a site play on: its site, the ids of its pages, its files, its
/// images, and the words of its project. Its people are the ones of `Gnomes`. What the code names,
/// a path, a key of a header, a message, a test takes from the code.
final class Trench {

    static final String SITE = SettingsFixtures.A_HOST;
    static final String SPACE = "S1";
    static final String ROOT = SettingsFixtures.A_ROOT_PAGE;
    static final String LADDER = "200";
    static final String THE_LADDER = "Trench | The Ladder";

    /// the trench by its title, and the page beside the ladder that no file names
    static final String THE_TRENCH = "Trench";

    static final String ELSEWHERE = "300";
    static final String THE_ELSEWHERE = THE_TRENCH + " | Elsewhere";

    /// The example, from the folder the tests run in, the top of the repository.
    static final Path EXAMPLE = Path.of("example");

    /// the folders of the pages and the issues a test writes, the folder of the ladder in them, and
    /// the file of the trench
    static final String PAGES = SettingsFixtures.A_FOLDER;

    static final String ISSUES = SettingsFixtures.ISSUES;
    static final String A_LADDER = "ladder";
    static final String TRENCH = FileFixtures.md("trench");

    /// the status of a page whose file names none
    static final String DRAFT = "Draft";

    /// the message of a version a push of its pages wrote, and the key its site has for draw.io
    static final String MESSAGE = Plan.MIRRORED + PAGES;

    static final String DRAWIO_MACRO = "the-key-of-drawio";

    /// The version a push wrote, and the one of a colleague who edited the page in Confluence
    /// since.
    static final String THE_PUSHED_VERSION = "3";

    static final String A_LATER_VERSION = "4";

    /// What a push left on a page whose file changed since: by an edit, and by a pull.
    static final String THE_HASH_OF_ANOTHER_TEXT = "the hash of another text";

    static final String THE_HASH_BEFORE_THE_PULL = "the hash before the pull";

    /// The guild beside the burrow: the page it hangs under, the hall under it, the titles of the
    /// three, the folder of the hall, and a name no set has.
    static final String THE_GUILD = "500";

    static final String THE_HALL = "600";
    static final String OF_THE_BURROW = "Burrow";
    static final String OF_THE_GUILD = "Guild";

    /// the hall as a text names it, by the last part of its title
    static final String THE_HALL_IN_A_TEXT = "The Hall";

    static final String OF_THE_HALL = OF_THE_GUILD + " | " + THE_HALL_IN_A_TEXT;
    static final String A_HALL = "hall";
    static final String MOLES = "moles";

    /// The page of another the folder of the guild hangs on, by its title in Confluence.
    static final String OF_ANOTHER = "The guild of another";

    /// Greta as Jira shows her
    static final String GRETA_GNOME = "Greta Gnome";

    /// The image beside the pages: its alt text, its file, what the file holds, the path a file in
    /// a folder names it by, and one that is no file.
    static final String A_HAT = "A hat";

    static final String HAT = "hat.png";
    static final String PNG = "png";
    static final String IN_ITS_FOLDER = "drawings/" + HAT;
    static final String NO_HAT = "no-hat.png";

    /// The sizes of an image by their names, in the order of the names, the order a refusal lists
    /// them in.
    static final String SM = "sm";

    static final String LG = "lg";
    static final Map<String, Integer> SIZES = new TreeMap<>(Map.of(SM, 48, LG, 640));

    /// the language of a code block, and its command
    static final String BASH = "bash";

    static final String MAKE_CHECK = "make check";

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

    /// a block neither the push nor the page has
    static final String GAP = "Mind the gap.";

    /// What a round trip keeps of the ladder: the file a fence of it names, the image beside it, a
    /// paragraph the file breaks where a pull would not, and an alt text longer than a line.
    static final String RUNGS = "rungs.yaml";

    static final String DRAWN = "ladder.svg";
    static final List<String> BROKEN_IN_TWO =
            List.of("We dig upwards,", "because the way out is up.");
    static final String EVERY_RUNG = "rung ".repeat(30).strip();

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

    /// The lines of the file of the ladder: its title, and each block of its text after an empty
    /// line.
    static List<String> theLadder(Object... blocks) {
        List<Object> parts = new ArrayList<>(List.of(FileFixtures.title(THE_LADDER)));
        for (Object block : blocks) {
            parts.add("");
            parts.add(block);
        }
        return FileFixtures.lines(parts);
    }

    /// The file of the people with Greta in it.
    static String people() {
        return FileFixtures.people(Gnomes.GRETA, Gnomes.GRETAS_ACCOUNT);
    }
}
