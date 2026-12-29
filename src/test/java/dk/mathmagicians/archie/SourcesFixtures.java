package dk.mathmagicians.archie;

import dk.mathmagicians.archie.atlassian.FileFixtures;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/// The Java a test writes into the folder of the sources of a repository: a class that types what
/// it is given, and the file of the two facts of that folder. What a class says is invented.
final class SourcesFixtures {

    /// the folder of the sources, from the top of the repository
    static final String SOURCES = "src";

    /// two classes of the burrow
    static final String LADDER = "Ladder";

    static final String SHOVEL = "Shovel";

    /// what two classes say alike, and the two facts it is
    static final String THE_WAY_OUT = Burrow.WE_DIG_UPWARDS;

    static final String ITS_TWO_FACTS = "the sign over the tunnel, and the name of the ladder";

    /// A text of two characters, which is a mark, and a text that is a number.
    static final String A_MARK = "up";

    static final String A_NUMBER = "1011";

    /// a line of the two facts that says none
    static final String NO_FACTS = "";

    private static final String TYPED = "\"%s\"";
    private static final String CLASS = "class %s {";
    private static final String SAYS = "    String says = %s;";
    private static final String NAMED = "    @Sign(%s) String says;";
    private static final String CLOSES = "}";
    private static final String A_LINE = "%s  %s";

    private SourcesFixtures() {}

    /// A text as a class types it, between its quotes.
    static String typed(String says) {
        return TYPED.formatted(says);
    }

    /// A class that types each text in a line of its own, the first in its second line.
    static String typing(String name, String... texts) {
        return aClass(name, Stream.of(texts).map(text -> SAYS.formatted(typed(text))).toList());
    }

    /// A class that types the text as a block, over lines of its own.
    static String typingABlock(String name, String text) {
        String block = FileFixtures.text(Sources.BLOCK, text, Sources.BLOCK);
        return aClass(name, List.of(SAYS.formatted(block)));
    }

    /// A class that names the text in an annotation.
    static String naming(String name, String text) {
        return aClass(name, List.of(NAMED.formatted(typed(text))));
    }

    private static String aClass(String name, List<String> body) {
        return FileFixtures.file(CLASS.formatted(name), body, CLOSES);
    }

    /// The class written into the folder of the sources, and its file as a finding names it.
    static String written(Path top, String name, String java) throws IOException {
        return inTheSources(top, name + Sources.JAVA, java);
    }

    /// A line of the file of the two facts: the text as a class types it, and what the facts are.
    static String twoFacts(String text, String facts) {
        return A_LINE.formatted(typed(text), facts);
    }

    /// A remark of the file of the two facts.
    static String remark(String says) {
        return A_LINE.formatted(SettingsFixtures.COMMENT, says);
    }

    /// The file of the two facts of the sources, written: its file as a finding names it.
    static String theTwoFacts(Path top, String... lines) throws IOException {
        return inTheSources(top, Sources.TWO_FACTS, FileFixtures.file((Object[]) lines));
    }

    private static String inTheSources(Path top, String file, String text) throws IOException {
        Files.createDirectories(top.resolve(SOURCES));
        Files.writeString(top.resolve(SOURCES).resolve(file), text);
        return AdrFixtures.path(SOURCES, file);
    }
}
