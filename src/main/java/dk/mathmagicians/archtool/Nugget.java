package dk.mathmagicians.archtool;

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

/// `archie nugget`: a nugget is a named part of a file, the lines between `<!-- nugget: <name> -->`
/// and `<!-- /nugget -->`, small enough for a slide. Its address is `<file>#<name>`.
public final class Nugget {

    static final String HELP =
            """
            Dig a nugget out of a file: a named part of it, small enough for a slide, which a page
            and a slide share. In the file, a nugget is the lines between two comments:

              <!-- nugget: the-decision -->
              We dig upwards, because the way out is up.
              <!-- /nugget -->

            USAGE
              archie nugget <file>[#<nugget>]

            With a file, the names of its nuggets, a line each. With <file>#<nugget>, that nugget.

            FLAGS
              -h, --help   Show help for a command

            EXAMPLES
              $ archie nugget docs/adr/adr001-the-tool-and-its-stack.md
              $ archie nugget docs/adr/adr001-the-tool-and-its-stack.md#the-decision
            """;

    private static final String USAGE = "archie nugget <file>[#<nugget>]";

    /// between a file and the name of its nugget, in an address
    private static final char OF = '#';

    /// A line that is a comment and nothing else, by what the comment holds.
    private static final String COMMENT = "^\\s*<!--\\s*%s\\s*-->\\s*$";

    private static final String NAME = "([^\\s" + OF + "]+)";
    private static final Pattern OPENS = comment("nugget:\\s*" + NAME);
    private static final Pattern EMBEDS = comment("nugget:\\s*(\\S+)" + OF + NAME);
    private static final Pattern CLOSES = comment("/nugget");

    private static final String NOT_THERE = "%s is not there";
    private static final String NO_NUGGET = "%s has no nugget %s%s";
    private static final String NOT_CLOSED =
            "%s, line %d: the nugget %s is not closed with <!-- /nugget -->";

    private static Pattern comment(String holds) {
        return Pattern.compile(COMMENT.formatted(holds));
    }

    private Nugget() {}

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
        for (int i = 0; i < lines.size(); i++) {
            Matcher opens = OPENS.matcher(lines.get(i));
            if (opens.matches()) {
                refuseOpen(file, i + 1, open);
                open = opens.group(1);
                nuggets.put(open, new ArrayList<>());
            } else if (CLOSES.matcher(lines.get(i)).matches()) {
                open = null;
            } else if (open != null) {
                nuggets.get(open).add(lines.get(i));
            }
        }
        refuseOpen(file, lines.size(), open);
        return nuggets;
    }

    private static void refuseOpen(String file, int line, String open) {
        if (open != null) {
            throw new Refused(NOT_CLOSED, file, line, open);
        }
    }
}
