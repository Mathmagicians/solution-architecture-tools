package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.CommandFixtures.line;
import static dk.mathmagicians.archie.CommandFixtures.lines;
import static dk.mathmagicians.archie.atlassian.FileFixtures.header;

import dk.mathmagicians.archie.atlassian.FileFixtures;
import java.util.List;

/// What the tests of `archie brief` ask and name: what is briefed, a program in place of claude
/// with what it answers, a prompt a repository names, and how a skill opens. All of it is invented.
final class BriefFixtures {

    /// what is briefed, as the words of the command and as the program is asked for it
    static final List<String> WORDS = List.of("the pages", "of Confluence");

    static final String WHAT_IS_BRIEFED = line(WORDS.toArray(String[]::new));

    /// A program in place of claude, one no machine has, and the code a program ends red with.
    static final String ANOTHER = "another";

    static final String NO_SUCH_PROGRAM = "archie-has-no-such-program";
    static final int ENDED_RED = 3;

    /// The version a program answers with: as the check prints it, alone on its line, and with a
    /// line after it.
    static final String A_VERSION = "2.1.0 (Claude Code)";

    // constants, since the annotation of a test takes them
    static final String ANSWERED = A_VERSION + FileFixtures.LINE_BREAK;
    static final String ANSWERED_WITH_MORE =
            ANSWERED + "and a second line" + FileFixtures.LINE_BREAK;

    /// the file a repository names as its prompt, and what it holds
    static final String A_PROMPT = "docs/brief.md";

    static final String THE_NAMED_BRIEF = lines("the named brief");

    /// A size that is none, and two details that are none.
    static final String NO_SIZE = "huge";

    static final String NO_DETAIL = "6";
    static final String NOR_THIS_DETAIL = "deep";

    /// what the prompt the tool brings names of no repository: the one we pair in, and its file
    static final List<String> OF_THIS_REPOSITORY = List.of("themathmagician", "CLAUDE.md");

    private BriefFixtures() {}

    /// How a skill opens: the first lines of its header, with its name, as claude reads it.
    static String opens(String name) {
        return lines(header("name", name).subList(0, 2).toArray(String[]::new));
    }
}
