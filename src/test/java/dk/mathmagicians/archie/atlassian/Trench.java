package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.Burrow;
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

    /// A page of the team: its id in Confluence, its title by its parts, the name of its file, and
    /// the id of the page it hangs under, empty at the top.
    record Page(String id, String title, String folder, String parent) {

        /// The last part of its title: what a text names it by.
        String name() {
            return title.substring(title.lastIndexOf(BETWEEN_PARTS) + 1).strip();
        }

        /// Its file, a file of its name.
        String file() {
            return FileFixtures.md(folder);
        }

        /// Its file as a page with children has it: in a folder of its name.
        String inItsFolder() {
            return FileFixtures.md(folder, folder);
        }

        /// The file of a page under it, in its folder.
        String over(Page child) {
            return FileFixtures.md(folder, child.folder());
        }

        /// A file beside its own, in its folder: an image, a drawing.
        String beside(String file) {
            return FileFixtures.path(folder, file);
        }

        /// The page as Confluence has it alone: under no page.
        Page atTheTop() {
            return new Page(id, title, folder, "");
        }

        /// The page under another id: the one a setting names.
        Page numbered(String another) {
            return new Page(another, title, folder, parent);
        }
    }

    /// Builds a page part by part: a case names what its page differs in.
    static final class PageBuilder {
        private String id;
        private String name;
        private String folder;
        private Page parent;

        private PageBuilder() {}

        PageBuilder numbered(String id) {
            this.id = id;
            return this;
        }

        /// The last part of its title: the parts before it are the title of the page it hangs
        /// under.
        PageBuilder named(String name) {
            this.name = name;
            return this;
        }

        PageBuilder inFolder(String folder) {
            this.folder = folder;
            return this;
        }

        PageBuilder under(Page parent) {
            this.parent = parent;
            return this;
        }

        Page build() {
            return parent == null
                    ? new Page(id, name, folder, "")
                    : new Page(id, titled(parent.title(), name), folder, parent.id());
        }
    }

    static PageBuilder aPage() {
        return new PageBuilder();
    }

    private static final char BETWEEN_PARTS = '|';

    /// The title of a page by its parts: a text names the page by the last one.
    static String titled(String... parts) {
        return String.join(" " + BETWEEN_PARTS + " ", parts);
    }

    /// The pages of the trench: the trench at the top, the ladder under it, a rung under the
    /// ladder, and the page beside the ladder that no file names.
    static final Page TRENCH = aPage().numbered(ROOT).named("Trench").inFolder("trench").build();

    static final Page LADDER =
            aPage().numbered("200").named("The Ladder").inFolder("ladder").under(TRENCH).build();
    static final Page RUNG =
            aPage().numbered("400").named("A Rung").inFolder("rung").under(LADDER).build();
    static final Page ELSEWHERE = aPage().numbered("300").named("Elsewhere").under(TRENCH).build();

    /// The stairs, the title Confluence has where a file says another, what a file of the stairs
    /// says, and an id Confluence has no page for.
    static final Page STAIRS = aPage().named("The Stairs").under(TRENCH).build();

    static final String FOUR_STEPS = "Four steps.";
    static final String NO_SUCH_PAGE = "999";

    /// a page no file names, whose title holds what a link ends at, splits at, and reads as a path
    static final Page HALFWAY = aPage().named("Halfway (50% up/down) #2").under(TRENCH).build();

    /// the key of a space of Confluence that is not the one of the pages
    static final String ANOTHER_SPACE = "GUILD";

    /// what the file of a drawing holds: one of draw.io, and an SVG
    static final String OF_DRAWIO = "<mxfile/>";

    static final String OF_AN_SVG = "<svg/>";

    /// A drawing beside a page: its file, the checksum of the file, and how wide and how high it is
    /// drawn.
    record Drawing(String file, String checksum, String width, String height) {

        /// The name draw.io shows it by: its file without the ending.
        String name() {
            return file.substring(0, file.lastIndexOf('.'));
        }
    }

    /// The drawing beside the ladder, the checksum of another file of it, and a drawing a colleague
    /// drew on the page, which no file is beside.
    static final Drawing FLOW = new Drawing("flow.drawio", "4711", "202", "102");

    /// the Mermaid the drawing is drawn from
    static final List<String> OF_MERMAID = List.of("graph TD", "  A --> B");

    static final String ANOTHER_CHECKSUM = "1234";
    static final String THEIR_DRAWING = "The ladder-17.drawio";

    /// The example, from the folder the tests run in, the top of the repository.
    static final Path EXAMPLE = Path.of("example");

    /// the folders of the pages and the issues a test writes
    static final String PAGES = SettingsFixtures.A_FOLDER;

    static final String ISSUES = SettingsFixtures.ISSUES;

    /// The row of a file that says the status of its page, the status of a page whose file names
    /// none, two more the tool knows, and a word it does not.
    static final String STATUS_ROW = "Status";

    static final String DRAFT = Plan.DRAFT;
    static final String IN_REVIEW = Plan.IN_REVIEW;
    static final String DECIDED = Plan.DECIDED;
    static final String PARKED = "Parked";

    /// the message of a version a push of its pages wrote, and the key its site has for draw.io
    static final String MESSAGE = Plan.MIRRORED + PAGES;

    static final String DRAWIO_MACRO = "the-key-of-drawio";

    /// The version a page is created at, the one a push wrote, the one of a colleague who edited
    /// the page in Confluence since, and the message that colleague left.
    static final String THE_FIRST_VERSION = "1";

    static final String THE_PUSHED_VERSION = "3";
    static final String A_LATER_VERSION = "4";
    static final String A_TYPO = "a typo";

    /// The version a push writes over the one it found: the next.
    static int after(String version) {
        return Integer.parseInt(version) + 1;
    }

    /// What a push left on a page whose file changed since: by an edit, by a pull, and by a push of
    /// an older file.
    static final String THE_HASH_OF_ANOTHER_TEXT = "the hash of another text";

    static final String THE_HASH_BEFORE_THE_PULL = "the hash before the pull";
    static final String THE_HASH_OF_AN_OLDER_FILE = "the hash of an older file";

    /// what a push leaves on a page it wrote: the hash of its file
    static final String THE_HASH_OF_THE_FILE = "the hash of the file";

    /// a property of a page: its id, its key, the value it has, and the value it is kept at
    static final String A_PROPERTY = "p1";

    static final String ITS_KEY = "the-key";
    static final String ITS_VALUE = "old";
    static final String KEPT_AT = "new";

    /// the narrow width of a page, as a header names it
    static final String NARROW = "fixed";

    /// The two sets by the pages they hang under, the burrow and the guild beside it, the hall
    /// under the guild, and a name no set has.
    static final Page THE_BURROW =
            aPage().numbered(ROOT).named("Burrow").inFolder(Gnomes.BURROW).build();

    static final Page THE_GUILD =
            aPage().numbered("500").named("Guild").inFolder(Gnomes.GUILD).build();
    static final Page HALL =
            aPage().numbered("600").named("The Hall").inFolder("hall").under(THE_GUILD).build();
    static final String MOLES = "moles";

    /// The rules of the guild, a page a push creates under it, and the cellar, a page of the guild
    /// no file names.
    static final Page RULES =
            aPage().numbered("501").named("The Rules").inFolder("rules").under(THE_GUILD).build();

    static final Page CELLAR = aPage().numbered("700").named("The Cellar").under(THE_GUILD).build();

    /// The page of another the folder of the guild hangs on, as Confluence has it, and a page of
    /// that other under it.
    static final Page OF_ANOTHER =
            aPage().numbered(THE_GUILD.id()).named("The guild of another").build();

    static final Page TRACKER =
            aPage().numbered("502").named("A Tracker").under(OF_ANOTHER).build();

    /// The image beside the pages: its alt text, its file, what the file holds, the path a file in
    /// a folder names it by, and one that is no file.
    static final String A_HAT = "A hat";

    static final String HAT = "hat.png";
    static final String PNG = "png";

    /// the type the hat is attached with
    static final String AS_A_PNG = Push.PNG;

    /// what the file of the hat holds after a change, and what it held before one
    static final String ANOTHER_PNG = "another png";

    static final String AN_OLDER_PNG = "an older png";
    static final String IN_ITS_FOLDER = FileFixtures.path("drawings", HAT);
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

    /// a description that says a word twice, with a place for the word, and the word as two spell
    /// it
    static final String DEEP_AND_WIDE = "Five %1$s deep, five %1$s wide.";

    static final String METERS = "meters";
    static final String METRES = "metres";

    /// what a page says of the way out, the command of a code block, and what stands after it
    static final String WE_DIG = "We dig upwards.";

    static final String DIG_UP = "dig up";
    static final String ABOVE_GROUND = "Above ground.";

    /// Two that a line names, with the word between them.
    static String both(String one, String other) {
        return "%s and %s".formatted(one, other);
    }

    /// The sentence that names a page.
    static String see(String page) {
        return "See %s.".formatted(page);
    }

    /// The sentence of a set that names a page of its own.
    static String weMeetIn(String page) {
        return "We meet in %s.".formatted(page);
    }

    /// What a page says a person does, and what its file says since.
    static String digs(String who) {
        return who + " digs.";
    }

    static String digsDeeper(String who) {
        return who + " digs deeper.";
    }

    /// What the page of the way out says: its heading, as it is and with other words, the two ways,
    /// the word of each that is bold or that a colleague put a comment on, and the lines that
    /// follow the digging.
    static final String WHY = "Why";

    static final String WHY_UPWARDS = "Why upwards";

    static final String UP = "up";
    static final String DOWN = "down";
    static final String THEN_WE_CLIMB = "Then we climb.";
    static final String THEN_WE_REST = "Then we rest.";

    /// Words of a link that hold square brackets, as a note is numbered.
    static final String THE_FIRST_NOTE = "the ladder [1]";

    /// Lines of the way out with a place for the way, as the word or as the word marked: which way
    /// we dig, the same with what follows, and the way where it stands twice in its line.
    static final String WE_DIG_A_WAY = "We dig %s.";

    static final String AND_THEN_WE_REST = "We dig %s, and then we rest.";
    static final String UP_WE_GO = "Up we dig, %s we go.";
    static final String UP_AND_UP_WE_GO = "Up we dig, %s and up we go.";

    /// the table of the signs on the way: its two headers, and what the sign up means
    static final String SIGN = "Sign";

    static final String MEANS = "Means";
    static final String THE_WAY_OUT = "the way out";

    /// the name of an anchor, the place of a page a link leads to
    static final String THE_RUNG = "the-rung";

    /// the name of a macro Confluence has and no file holds: the contents of a page
    static final String CONTENTS = "toc";

    /// the element a colleague marks words italic with: no pull reads it
    static final String ITALIC = "em";

    /// the lines of a page in columns by where they stand, and a heading no code block follows
    static final String BEFORE = "Before.";

    static final String AFTER = "After.";
    static final String NO_CODE = "No code";

    /// A comment of a file by its lines, the language of a fence that holds an example, and the
    /// sentence that shows a marker as code.
    static final String A_NOTE = "a note";

    static final String OF_TWO_LINES = "of two lines";
    static final String MARKDOWN = Burrow.MARKDOWN;
    static final String THE_MARKER_IS = "The marker is %s.";

    /// texts with a sign the storage format escapes: an ampersand, and an angle
    static final String DIG_AND_CLIMB = "Dig & climb";

    /// the title of a page that holds a quote, and the name of its file
    static final String THE_DEEP_END = "The \"Deep\" End";

    static final String DEEP_END = "deep-end";

    static final String LESS = "a < b";

    /// A language Confluence has a name for beside Bash, what a fence of it holds, and a language
    /// it has no name for.
    static final String JSON = "json";

    static final String AN_OBJECT = "{}";
    static final String HTML = "html";

    /// An address outside the site, the label of a link to it, a status label by its word and its
    /// colour, and where a browser shows an issue of the project.
    static final String AN_ADDRESS = "https://example.org";

    static final String THERE = "there";
    static final String DONE = "Done";
    static final String GREEN = "Green";
    static final String IN_A_BROWSER = Issues.LINK.formatted(SITE, Gnomes.AN_ISSUE);

    /// a link whose target is still to be filled in
    static final String STILL_TO_FILL_IN =
            FileFixtures.link("how a rung is asked for", "<URL of the request>");

    /// what the ladder says of its rungs: as it was pushed, as its file says since, and as a
    /// colleague says in Confluence
    static final String FIVE_RUNGS = "Five rungs.";

    static final String FOUR_RUNGS = "Four rungs.";
    static final String SIX_RUNGS = "Six rungs.";

    /// a block neither the push nor the page has
    static final String GAP = "Mind the gap.";

    /// What the ladder says of how its rungs hold: a line that stays, the line Confluence holds
    /// under it, the line the file has there since, and a line a colleague wrote in Confluence.
    static final String FOUR_HOLD = "Four hold.";

    static final String ONE_IS_LOOSE = "One is loose.";
    static final String ALL_HOLD = "All hold.";
    static final String A_COLLEAGUE_WAS_HERE = "A colleague was here.";

    /// What a round trip keeps of the ladder: the file a fence of it names, the image beside it, a
    /// paragraph the file breaks where a pull would not, and an alt text longer than a line.
    static final String RUNGS = "rungs.yaml";

    /// the language of that file, and what it holds
    static final String YAML = "yaml";

    static final String OF_THE_RUNGS = "rungs: 5";

    static final String DRAWN = "ladder.svg";
    static final List<String> BROKEN_IN_TWO =
            List.of("We dig upwards,", "because the way out is up.");
    static final String EVERY_RUNG = rungs(30);

    /// Words that fill a line up to where the next ones start: as many rungs.
    static String rungs(int count) {
        return "rung ".repeat(count).strip();
    }

    /// The words its project of Jira has: the types with their ids beside Task, a type it has not,
    /// the levels of the types, two statuses, a priority, the labels.
    static final String STORY = "Story";

    static final String STORY_ID = "10";
    static final String TASK_ID = "11";
    static final String EPIC = "Epic";
    static final String EPIC_ID = "12";
    static final String SUB_TASK = "Sub-task";
    static final String SUB_TASK_ID = "13";
    static final String SAGA = "Saga";
    static final int ABOVE = 1;
    static final int LEVEL = 0;
    static final int BELOW = -1;
    static final String TO_DO = "To Do";
    static final String IN_PROGRESS = "In Progress";
    static final String HIGH = "High";
    static final List<String> LABELS = List.of("trench", "deep");

    /// the labels as a header and a line of `show` name them
    static final String LABELLED = String.join(" ", LABELS);

    /// the components of its project, one of them a name of two words, and as a header names them
    static final List<String> COMPONENTS = List.of("Shoring", "Water Works");

    static final String OF_COMPONENTS = String.join(Issues.AND + " ", COMPONENTS);

    private Trench() {}

    /// The lines of the file of the ladder: its title, and each block of its text after an empty
    /// line.
    static List<String> theLadder(Object... blocks) {
        List<Object> parts = new ArrayList<>(List.of(FileFixtures.title(LADDER.title())));
        for (Object block : blocks) {
            parts.add("");
            parts.add(block);
        }
        return FileFixtures.lines(parts);
    }

    /// The file of the people with Greta in it.
    static String people() {
        return FileFixtures.people(Gnomes.GRETA.name(), Gnomes.GRETA.account());
    }
}
