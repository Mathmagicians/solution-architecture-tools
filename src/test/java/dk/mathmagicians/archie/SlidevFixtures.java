package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.AdrFixtures.ofTheTool;
import static dk.mathmagicians.archie.AdrFixtures.path;
import static dk.mathmagicians.archie.CommandFixtures.lines;
import static dk.mathmagicians.archie.NuggetFixtures.nugget;
import static dk.mathmagicians.archie.NuggetFixtures.takes;
import static dk.mathmagicians.archie.atlassian.FileFixtures.file;
import static dk.mathmagicians.archie.atlassian.FileFixtures.header;
import static dk.mathmagicians.archie.atlassian.FileFixtures.title;

import dk.mathmagicians.archie.atlassian.Pages;
import java.util.List;
import java.util.stream.Stream;

/// The decks the tests of `archie slidev` play on, in the folders the tool brings: two decks, the
/// Dockerfile of the repository, and what Docker is asked and answers. A line of the tool is built
/// from the words `Slidev` prints it by; what Docker gets is typed here, once, with the folder of
/// the repository as `~`. The decks are invented, and the record a deck takes its nugget of is the
/// burrow's.
final class SlidevFixtures {

    /// The folders of the decks, of a site, and of what is exported, and the port a deck plays on,
    /// as the tool brings them.
    static final String DECKS = ofTheTool(Slidev.DECKS);

    static final String SITE = ofTheTool(Slidev.SITE);
    static final String EXPORTS = ofTheTool(Slidev.EXPORTS);
    static final int PORT = Integer.parseInt(ofTheTool(Slidev.PORT));

    /// the port a repository names in place of it
    static final int ANOTHER_PORT = Integer.parseInt(SettingsFixtures.A_PORT);

    /// The two decks: the first with the line that takes the nugget, the other with its title only.
    static final Burrow.Deck DECK =
            Burrow.aDeck("journey", "The journey", "", takes(Burrow.THE_DECISION));

    static final Burrow.Deck GUIDE = Burrow.aDeck("guide", "The guide");

    /// the title the first lines of a deck give it
    static final String THE_USER_GUIDE = "archie, the user guide";

    /// the first deck as Slidev gets it, with the nugget in place
    static final String WITH_ITS_NUGGET = file(title(DECK.title()), "", Burrow.WE_DIG_UPWARDS);

    /// the record the nugget is in
    static final String THE_RECORD = file(nugget(Burrow.DECISION, Burrow.WE_DIG_UPWARDS));

    /// a deck that names its title in its first lines, in quotes, as Slidev reads them
    static final String TITLED_IN_ITS_FIRST_LINES =
            file(
                    header("theme", "default", "title", '"' + THE_USER_GUIDE + '"'),
                    "",
                    title(Archie.NAME));

    /// what a written deck held before it is written again
    static final String STALE = lines("stale");

    /// What a repository names that is no port: a word, the numbers beside the first and the last
    /// port, a number under zero, and a fraction.
    static final List<String> NO_PORTS = List.of("hat", "0", "65536", "-1", "3030.5");

    /// the Dockerfile of the repository, beside its decks, and what it holds
    static final String DOCKERFILE = path(DECKS, "Dockerfile");

    /// the line a Dockerfile opens with, its base, which no test pulls
    static final String ITS_BASE = Dockerfile.FROM + " scratch";

    static final String FROM_SCRATCH = dockerfile();

    /// A user a Dockerfile names that is not root, one the build names, and root as a Dockerfile
    /// names it: by its name and by its number, alone and before a group.
    static final String A_USER = "digger";

    static final String NAMED_BY_THE_BUILD = "${" + Slidev.OWNER + "}";
    static final List<String> AS_ROOT =
            List.of(
                    Dockerfile.ROOT,
                    Dockerfile.ROOT_BY_NUMBER,
                    Dockerfile.ROOT + ":" + Dockerfile.ROOT,
                    Dockerfile.ROOT_BY_NUMBER + ":" + Dockerfile.ROOT_BY_NUMBER);

    /// What a deck gets beside its decks: where it gets the drawings, the folder of the decks that
    /// place is in, the pictures the decks keep there, and one of them.
    static final String DRAWN_AT = Slidev.DRAWN_AT;

    static final String LANDS_IN = DRAWN_AT.substring(0, DRAWN_AT.lastIndexOf('/'));
    static final String PICTURES = path(LANDS_IN, "images");
    static final String A_PICTURE = path(PICTURES, "glasses.svg");

    /// a place a repository names for a folder of its own, and what its setting says to name none
    static final String ANOTHER_PLACE = path(LANDS_IN, SettingsFixtures.THE_TRENCH);

    static final String NO_FOLDER = "{}";

    /// where the tool writes a deck with its nuggets in place, and the first deck there
    private static final String WRITTEN_IN = "build/slides/decks";

    static final String WRITTEN = path(WRITTEN_IN, DECK.file());

    /// A base a site is built under: the root of a host, which the tool brings, a base as it is
    /// typed without its slashes, and as a site is served under it.
    static final String ROOT = ofTheTool(Slidev.BASE);

    static final String TOOL = "tool";
    static final String BASE = ROOT + TOOL + ROOT;

    /// the mirror a person names for the registry of Microsoft
    static final String A_MIRROR = "mirror.example/microsoft/";

    /// the folder of the repository in a command Docker is given
    static final String THE_REPOSITORY = "~";

    private static final String IN_THE_REPOSITORY = " " + THE_REPOSITORY + "/";
    private static final String IMAGE = Slidev.IMAGE;
    private static final String CONTAINER = IMAGE + "-";

    /// How a command that builds the image opens, and one that runs a container.
    static final String BUILDS = "docker build ";

    static final String RUNS = "docker run";

    private static final String TAGGED = BUILDS + "-q -t " + IMAGE;
    private static final String FROM_THE_DOCKERFILE =
            " -f" + IN_THE_REPOSITORY + DOCKERFILE + IN_THE_REPOSITORY + DECKS;

    /// whom the folders of the machine belong to, a user and a group by their numbers
    static final String THE_OWNER = "501:20";

    /// how a build argument of the image opens, and the one that names who plays the decks
    private static final String TAKES = " --build-arg ";

    private static final String FOR_THE_OWNER = TAKES + Slidev.OWNER + "=" + THE_OWNER;

    /// The commands Docker is given: the image built, for the owner and on a machine whose folders
    /// have none, and the decks that are up asked for.
    static final String IMAGE_BUILT = TAGGED + FOR_THE_OWNER + FROM_THE_DOCKERFILE;

    static final String IMAGE_BUILT_FOR_NOBODY = TAGGED + FROM_THE_DOCKERFILE;

    static final String DECKS_UP = String.join(" ", Slidev.Docker.up(CONTAINER));

    /// how a mount opens in a command, after what stands before it
    private static final String A_MOUNT = " -v";

    private static final String MOUNTS =
            A_MOUNT
                    + IN_THE_REPOSITORY
                    + WRITTEN_IN
                    + ":/slides -v /slides/node_modules -v"
                    + IN_THE_REPOSITORY
                    + DOCKERFILE
                    + ":/slides/Dockerfile:ro";
    private static final String PLAYED_ONCE = RUNS + " --rm" + MOUNTS;

    private SlidevFixtures() {}

    /// The file of a deck by its name, in the folder of the decks.
    static String deck(String name) {
        return path(DECKS, name + Pages.MD);
    }

    /// A file or a folder of the decks, by its place in their folder.
    static String ofTheDecks(String place) {
        return path(DECKS, place);
    }

    /// The place of a file of the decks in their folder: what stands after the folder.
    static String placeOf(String file) {
        return file.substring(DECKS.length() + 1);
    }

    /// A Dockerfile: its base, and the lines after it.
    static String dockerfile(String... afterItsBase) {
        return lines(
                Stream.concat(Stream.of(ITS_BASE), Stream.of(afterItsBase)).toArray(String[]::new));
    }

    /// The line of a Dockerfile that names the user its container plays as.
    static String user(String named) {
        return Dockerfile.USER + " " + named;
    }

    /// The image built with its base from the mirror.
    static String imageBuiltFrom(String mirror) {
        return TAGGED + TAKES + Slidev.MIRROR + "=" + mirror + FOR_THE_OWNER + FROM_THE_DOCKERFILE;
    }

    /// The place a mount lands at, in the folder of the written decks.
    static String landsAt(String place) {
        return path(WRITTEN_IN, place);
    }

    /// What Docker answers for the decks that are up: a container each.
    static String containers(String... decks) {
        return lines(Stream.of(decks).map(deck -> CONTAINER + deck).toArray(String[]::new));
    }

    /// What Docker is asked to play a deck on a port.
    static String played(String deck, int port) {
        return RUNS
                + " -d --rm --name "
                + CONTAINER
                + deck
                + " -p 127.0.0.1:"
                + port
                + ":"
                + port
                + MOUNTS
                + " "
                + IMAGE
                + " "
                + deck
                + Pages.MD
                + " --remote --port="
                + port;
    }

    /// What Docker is asked to stop a deck.
    static String stops(String deck) {
        return String.join(" ", Slidev.Docker.stop(List.of(CONTAINER + deck)));
    }

    /// The end of the command that builds a deck as a site: the base it is served under, with its
    /// name, and where the image writes it.
    static String servedUnder(String base, String deck) {
        return "--base " + base + deck + "/ --out /site/" + deck;
    }

    /// What Docker is asked to build a deck as a site under a base.
    static String siteBuilt(String base, String deck) {
        return PLAYED_ONCE
                + A_MOUNT
                + IN_THE_REPOSITORY
                + SITE
                + ":/site "
                + IMAGE
                + " build "
                + deck
                + Pages.MD
                + " "
                + servedUnder(base, deck);
    }

    /// What Docker is asked to export a deck as a PDF.
    static String exportedAsPdf(String deck) {
        return exported(deck, "", Slidev.PDF);
    }

    /// What Docker is asked to export a deck as a PowerPoint with editable text.
    static String exportedAsPowerPoint(String deck) {
        return exported(deck, " --format pptx-editable", Slidev.POWERPOINT);
    }

    private static String exported(String deck, String format, String end) {
        return PLAYED_ONCE
                + A_MOUNT
                + IN_THE_REPOSITORY
                + EXPORTS
                + ":/pdf "
                + IMAGE
                + " export "
                + deck
                + Pages.MD
                + format
                + " --wait 3000 --timeout 120000 --output /pdf/"
                + deck
                + end;
    }

    /// The site of a deck, as `build` prints it.
    static String site(String deck) {
        return path(SITE, deck);
    }

    /// The PDF of a deck, as `export` prints it.
    static String pdf(String deck) {
        return path(EXPORTS, deck + Slidev.PDF);
    }

    /// The PowerPoint of a deck, as `export` prints it.
    static String powerPoint(String deck) {
        return path(EXPORTS, deck + Slidev.POWERPOINT);
    }

    /// The line of a deck that is up: its name, and its address on the port.
    static String address(String deck, int port) {
        return Slidev.LISTED.formatted(deck, Slidev.ADDRESS.formatted(port));
    }

    /// The line of `list` for a deck: its name, and its title.
    static String listed(String deck, String title) {
        return Slidev.LISTED.formatted(deck, title);
    }
}
