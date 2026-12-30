package dk.mathmagicians.archie;

import dk.mathmagicians.archie.atlassian.Markdown;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/// `archie nugget`: a nugget is a named part of a file, the lines between two comments of the file,
/// `<!-- nugget: <name> -->` and `<!-- /nugget -->` in Markdown, small enough for a slide. Its
/// address is `<file>#<name>`.
public final class Nugget {

    /// the spaces a line may hold around its comment, as a pattern
    private static final String SPACES = "\\s*";

    /// A comment that marks a nugget: what opens it, what closes it, and the technologies whose
    /// files write a comment so.
    record Comment(String opens, String closes, String in) {

        /// The comment as a file writes it, holding the words.
        String written(String holds) {
            return closes.isEmpty() ? opens + " " + holds : opens + " " + holds + " " + closes;
        }

        /// A line that is this comment and nothing else, holding what the pattern says.
        private Pattern lineOf(String holds) {
            String closed = closes.isEmpty() ? "" : Pattern.quote(closes) + SPACES;
            return Pattern.compile(
                    "^" + SPACES + Pattern.quote(opens) + SPACES + holds + SPACES + closed + "$");
        }
    }

    /// The comments a nugget is marked with, the one Markdown hides first. The README lists them
    /// too, in its section on slideware.
    static final List<Comment> COMMENTS =
            List.of(
                    new Comment(
                            Markdown.COMMENT_OPENS,
                            Markdown.COMMENT_CLOSES,
                            "Markdown, HTML, SVG, XML"),
                    new Comment("#", "", "a Makefile, YAML, a shell script, a Dockerfile"),
                    new Comment("//", "", "Java, Gradle, JavaScript, TypeScript"),
                    new Comment("/*", "*/", "CSS"),
                    new Comment("'", "", "PlantUML"),
                    new Comment("%%", "", "Mermaid"),
                    new Comment("--", "", "SQL"));

    static final String NAMED = "<name>";
    static final String OPENING = "nugget: " + NAMED;
    static final String CLOSING = "/nugget";

    static final String HELP =
            """
            Dig a nugget out of a file: a named part of it, small enough for a slide, which a page
            and a slide share. In the file, a nugget is the lines between two comments, each a
            line of its own:

              <!-- nugget: the-decision -->
              We dig upwards, because the way out is up.
              <!-- /nugget -->

            The comment is the one of the file, so a nugget lives in any file that writes one of
            these, and closes as it opens, # /nugget for # nugget:

              %s

            A deck takes a nugget with a line of its own, the file from the folder archie runs in:

              <!-- nugget: <file>#<nugget> -->

            archie slidev puts the nugget in place of that line, for up, export, and build, and
            no other command does yet. A nugget of code comes as its lines: the deck writes the
            fence around the line that takes it.

            USAGE
              archie nugget <file>[#<nugget>]

            With a file, the names of its nuggets, a line each. With <file>#<nugget>, that nugget.

            FLAGS
              -h, --help   Show help for a command

            EXAMPLES
              $ archie nugget docs/adr/adr001-the-tool-and-its-stack.md
              $ archie nugget docs/adr/adr001-the-tool-and-its-stack.md#the-decision
              $ archie nugget Makefile#the-check
            """
                    .formatted(
                            COMMENTS.stream()
                                    .map(c -> "%-26s%s".formatted(c.written(OPENING), c.in()))
                                    .collect(Collectors.joining(Archie.A_LINE_EACH)));

    static final String USAGE = "archie nugget <file>[#<nugget>]";

    /// between a file and the name of its nugget, in an address
    static final char OF = '#';

    private static final String NAME = "([^\\s" + OF + "]+)";

    /// A comment with the two lines it marks a nugget with.
    private record Marker(Comment comment, Pattern opens, Pattern closes) {
        Marker(Comment comment) {
            this(comment, comment.lineOf("nugget:\\s*" + NAME), comment.lineOf(CLOSING));
        }
    }

    private static final List<Marker> MARKERS = COMMENTS.stream().map(Marker::new).toList();

    /// the comment Markdown hides: a deck, and the README, are Markdown
    private static final Marker HIDDEN = MARKERS.get(0);

    private static final Pattern EMBEDS = HIDDEN.comment().lineOf("nugget:\\s*(\\S+)" + OF + NAME);

    static final String NOT_THERE = "%s is not there";
    static final String NO_NUGGET = "%s has no nugget %s%s";
    static final String NOT_CLOSED = "%s, line %d: the nugget %s is not closed with %s";

    private Nugget() {}

    /// The lines of a text of Markdown as its reader sees them: without the comments that mark a
    /// nugget, which Markdown hides. In a fence a marker is an example, and stays.
    static List<String> asRead(List<String> lines) {
        List<String> read = new ArrayList<>();
        boolean fenced = false;
        for (String line : lines) {
            if (line.strip().startsWith(Markdown.FENCE)) {
                fenced = !fenced;
            }
            boolean marks =
                    HIDDEN.opens().matcher(line).matches()
                            || HIDDEN.closes().matcher(line).matches();
            if (fenced || !marks) {
                read.add(line);
            }
        }
        return read;
    }

    /// Prints the names of the nuggets of the file the word names, or the nugget the word
    /// addresses.
    static void run(Path folder, PrintStream out, List<String> words) {
        if (words.size() != 1) {
            throw Refused.usage(USAGE);
        }
        String word = words.get(0);
        int hash = word.lastIndexOf(OF);
        if (hash < 0) {
            in(folder, word).keySet().forEach(out::println);
        } else {
            of(folder, word.substring(0, hash), word.substring(hash + 1)).forEach(out::println);
        }
    }

    /// The lines of a nugget of a file, without its markers.
    public static List<String> of(Path folder, String file, String name) {
        Map<String, List<String>> nuggets = in(folder, file);
        List<String> lines = nuggets.get(name);
        if (lines == null) {
            throw new Refused(NO_NUGGET, file, name, Refused.itHas(nuggets.keySet()));
        }
        return lines;
    }

    /// The lines of a text, a deck or a page, with each line that names a nugget of a file, `<!--
    /// nugget: <file>#<name> -->`, replaced by that nugget. The file is taken from the folder.
    public static List<String> embedded(Path folder, List<String> lines) {
        List<String> embedded = new ArrayList<>();
        for (String line : lines) {
            Matcher embeds = EMBEDS.matcher(line);
            if (embeds.matches()) {
                embedded.addAll(of(folder, embeds.group(1), embeds.group(2)));
            } else {
                embedded.add(line);
            }
        }
        return embedded;
    }

    /// The nuggets of a file by name, in the order of the file.
    private static Map<String, List<String>> in(Path folder, String file) {
        List<String> lines;
        try {
            lines = Files.readAllLines(folder.resolve(file));
        } catch (NoSuchFileException e) {
            throw new Refused(NOT_THERE, file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Map<String, List<String>> nuggets = new LinkedHashMap<>();
        String open = null;
        Comment opened = null;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            String named = null;
            for (Marker marker : MARKERS) {
                Matcher opens = marker.opens().matcher(line);
                if (opens.matches()) {
                    refuseOpen(file, i + 1, open, opened);
                    named = opens.group(1);
                    opened = marker.comment();
                    break;
                }
            }
            if (named != null) {
                open = named;
                nuggets.put(open, new ArrayList<>());
            } else if (MARKERS.stream().anyMatch(m -> m.closes().matcher(line).matches())) {
                open = null;
            } else if (open != null) {
                nuggets.get(open).add(line);
            }
        }
        refuseOpen(file, lines.size(), open, opened);
        return nuggets;
    }

    private static void refuseOpen(String file, int line, String open, Comment opened) {
        if (open != null) {
            throw new Refused(NOT_CLOSED, file, line, open, opened.written(CLOSING));
        }
    }
}
