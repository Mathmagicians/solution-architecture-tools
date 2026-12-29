package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.NuggetFixtures.nugget;
import static dk.mathmagicians.archie.NuggetFixtures.opens;
import static dk.mathmagicians.archie.atlassian.FileFixtures.fence;
import static dk.mathmagicians.archie.atlassian.FileFixtures.file;
import static dk.mathmagicians.archie.atlassian.FileFixtures.heading;
import static dk.mathmagicians.archie.atlassian.FileFixtures.title;

import dk.mathmagicians.archie.atlassian.Markdown;
import dk.mathmagicians.archie.atlassian.Pages;
import java.util.List;

/// The invented team the tests of a nugget play on: the record a deck takes a nugget of, a file
/// that leaves one open, and a Makefile. What the code names, a marker, a message, a test takes
/// from the code.
public final class Burrow {

    /// The record: its file, the name and the address of its nugget, and the text of the nugget.
    static final String RECORD = "record.md";

    public static final String DECISION = "the-decision";
    static final String THE_DECISION = RECORD + Nugget.OF + DECISION;
    static final String WE_DIG_UPWARDS = "We dig upwards, because the way out is up.";

    /// the heading of the record its first nugget stands under
    static final String ITS_HEADING = heading("Decision");

    /// its second nugget, a drawing of several lines
    public static final String LADDER = "the-ladder";

    static final String THE_LADDER = RECORD + Nugget.OF + LADDER;
    static final List<String> A_DRAWING =
            fence(Markdown.MERMAID, "flowchart TB", "  trench --> ladder --> daylight");

    /// a nugget the record has not
    static final String SHOVEL = "the-shovel";

    static final String THE_SHOVEL = RECORD + Nugget.OF + SHOVEL;

    /// a file no test writes
    static final String NO_FILE = SettingsFixtures.NOWHERE + Pages.MD;

    /// a file whose first nugget is not closed, and its two nuggets
    static final String OPEN = "open.md";

    static final String ONE = "one";
    static final String TWO = "two";

    /// A Makefile with a nugget: its file, the name and the address of the nugget, the lines of the
    /// nugget, and the language of the fence a deck takes them in.
    static final String MAKEFILE = "Makefile";

    static final String DIG = "the-dig";
    static final String THE_DIG = MAKEFILE + Nugget.OF + DIG;
    static final String ITS_RECIPE = "\t@echo up";
    static final List<String> A_TARGET = List.of("dig:", ITS_RECIPE);
    static final String MAKE = "make";

    /// the language of a fence that holds an example of Markdown
    public static final String MARKDOWN = "markdown";

    /// The two markers of a Makefile, typed here: the form of a comment is what a test proves.
    static final String IN_A_MAKEFILE = "# nugget: " + DIG;

    static final String CLOSED_IN_A_MAKEFILE = "# /nugget";

    /// A deck: its name, its title, the text of its file, and the file.
    record Deck(String name, String title, String text) {
        String file() {
            return name + Pages.MD;
        }
    }

    /// a deck that takes the drawing of the record, the line of its title, and a last line of one
    static final Deck A_DECK = aDeck("deck", "Why we dig", NuggetFixtures.takes(THE_LADDER));

    static final String WHY_WE_DIG = title(A_DECK.title());
    static final String QUESTIONS = "Questions?";

    private Burrow() {}

    /// A deck of a name and a title, as its file holds it: the line of its title, and what stands
    /// under it.
    static Deck aDeck(String name, String title, Object... under) {
        return new Deck(name, title, file(title(title), List.of(under)));
    }

    /// The record as its file holds it: its two nuggets, and the text between them.
    static String record() {
        return file(
                title("ADR001: We dig upwards"),
                "",
                ITS_HEADING,
                "",
                nugget(DECISION, WE_DIG_UPWARDS),
                "",
                "The options left behind are long.",
                "",
                nugget(LADDER, A_DRAWING.toArray(String[]::new)));
    }

    /// The file that opens a nugget and never closes it, before a nugget that is closed.
    static String open() {
        return file(opens(ONE), "text", nugget(TWO, "more"));
    }
}
