package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.AdrFixtures.ofTheTool;
import static dk.mathmagicians.archie.AdrFixtures.path;
import static dk.mathmagicians.archie.CommandFixtures.lines;

/// The diagrams the tests of `archie diagrams` play on, in the folders the tool brings: a source of
/// Mermaid and one of PlantUML, the style of the repository, what Kroki answers, the mark a drawing
/// carries, and what Docker is asked and answers. A line of the tool is built from the words
/// `Diagrams` prints it by; what Docker gets is typed here, once. The diagrams are invented.
final class DiagramsFixtures {

    /// The folders of the sources and of the drawings, and the port of Kroki, as the tool brings
    /// them.
    static final String SOURCES = ofTheTool(Diagrams.SOURCES);

    static final String DRAWINGS = ofTheTool(Diagrams.DRAWINGS);
    static final String PORT = ofTheTool(Diagrams.PORT);

    private static final String FLOW_NAMED = "flow";
    private static final String GNOME_NAMED = "gnome";

    /// A source of Mermaid, its drawing, and the drawing as a line of the tool names it. The end of
    /// the name of a source is the one `Diagrams` draws by, which it spells inline.
    static final String A_SOURCE = FLOW_NAMED + ".mmd";

    static final String ITS_DRAWING = FLOW_NAMED + Diagrams.SVG;
    static final String DRAWN = path(DRAWINGS, ITS_DRAWING);

    /// what the source holds, and a line more of it
    static final String FLOW = lines("graph TD;", "  hat --> glasses;");

    static final String STAR = lines("  glasses --> star;");

    /// A source of PlantUML, what it holds, and its drawing as a line of the tool names it.
    static final String ANOTHER_SOURCE = GNOME_NAMED + ".puml";

    static final String GNOME = lines("@startuml", "@enduml");
    static final String NOT_DRAWN = path(DRAWINGS, GNOME_NAMED + Diagrams.SVG);

    /// the style of the repository, and a rule more of it
    static final String PAPER = lines("svg:root { background: #ffffff; }");

    static final String SERIF = lines("text { font-family: serif; }");

    /// what Kroki answers a diagram with, with room for the style a drawing takes
    private static final String AN_SVG = "<svg>drawn%s</svg>";

    static final String SVG = AN_SVG.formatted("");

    private static final String SHA256 = "sha256:[0-9a-f]{64}";
    private static final String MARKED =
            "^<!-- \\[0\\]-\\[0\\] kept by archie diagrams: " + SHA256 + " \\S+ \\S+%s -->$";

    /// the last line of a drawing of Mermaid: the SHA-256 of its source, and the two images
    static final String MARK = MARKED.formatted("");

    /// the mark of a drawing that took a style: the SHA-256 of the style after the images
    static final String MARK_WITH_A_STYLE = MARKED.formatted(" style:" + SHA256);

    /// an image as a setting names it: by its tag and the digest of that tag
    static final String PINNED = "[a-z0-9./-]+:[\\w.-]+@" + SHA256;

    /// a Kroki that is not the one the tool brings
    static final String ANOTHER_KROKI = "yuzutech/kroki:9.9.9@sha256:" + "0".repeat(64);

    /// The containers of Kroki, whose network has the name of the first, and what Docker is asked
    /// of them, as it is typed.
    static final String KROKI = "archie-kroki";

    static final String MERMAID = KROKI + "-mermaid";
    static final String UP = "docker ps --filter name=" + KROKI + " --format {{.Names}}";
    static final String NETWORKS =
            "docker network ls --filter name=" + KROKI + " --format {{.Name}}";
    static final String STOPPED = "docker stop " + KROKI + " " + MERMAID;
    static final String NETWORK_REMOVED = "docker network rm " + KROKI;

    /// the word of Docker that starts a container
    static final String RUN = "run";

    private DiagramsFixtures() {}

    /// The drawing of Kroki with the style as its last element.
    static String styled(String css) {
        return AN_SVG.formatted("<style><![CDATA[" + css + "]]></style>");
    }

    /// The line of `status` for a drawing that is behind its source or its style.
    static String changed(String drawing) {
        return Diagrams.LINE.formatted(Diagrams.CHANGED, drawing);
    }

    /// The line of `status` for a drawing that is not drawn.
    static String notDrawnYet(String drawing) {
        return Diagrams.LINE.formatted(Diagrams.NOT_DRAWN_YET, drawing);
    }
}
