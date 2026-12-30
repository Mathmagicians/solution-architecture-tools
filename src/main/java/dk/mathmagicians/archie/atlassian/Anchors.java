package dk.mathmagicians.archie.atlassian;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/// The anchors the pages of a folder place, and the links of those pages that lead to one.
public final class Anchors {

    /// what fails of a link whose anchor no file places
    public static final String NOT_PLACED = "leads to an anchor no file places";

    /// an anchor as a file places it: its name is the first group
    static final Pattern PLACED = Markdown.anchor(Markdown.ANCHOR);

    /// A link that leads to an anchor no file places: its file, its line, and where it leads, as it
    /// is typed.
    public record Astray(Path file, int line, String leadsTo) {}

    private Anchors() {}

    /// The links of the pages of the folder that lead to an anchor no file places, in the order of
    /// the files and their lines.
    public static List<Astray> astray(Path pages) {
        Map<Path, List<String>> text = new TreeMap<>();
        try (Stream<Path> files = Files.walk(pages)) {
            files.filter(Pages::isPage)
                    .forEach(file -> text.put(file, Markdown.text(Text.lines(file))));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Map<Path, Set<String>> placed = new HashMap<>();
        text.forEach((file, lines) -> placed.put(named(file, ""), placed(lines)));
        List<Astray> astray = new ArrayList<>();
        text.forEach(
                (file, lines) -> {
                    for (int number = 0; number < lines.size(); number++) {
                        Matcher link = Markdown.LINK.matcher(lines.get(number));
                        while (link.find()) {
                            String leadsTo = Markdown.leadsTo(link.group());
                            int at = leadsTo.indexOf(Markdown.AT_ANCHOR);
                            Path page = at < 0 ? null : named(file, leadsTo.substring(0, at));
                            Set<String> names = page == null ? null : placed.get(page);
                            if (names != null && !names.contains(leadsTo.substring(at + 1))) {
                                astray.add(new Astray(file, number + 1, leadsTo));
                            }
                        }
                    }
                });
        return astray;
    }

    private static Set<String> placed(List<String> lines) {
        Set<String> placed = new HashSet<>();
        for (String line : lines) {
            Matcher anchor = PLACED.matcher(line);
            while (anchor.find()) {
                placed.add(anchor.group(1));
            }
        }
        return placed;
    }

    /// The file a link of a file names, from the folder of that file, and the file itself where the
    /// link names none: null where what it names is no path.
    static Path named(Path file, String path) {
        Path own = file.toAbsolutePath().normalize();
        try {
            return path.isEmpty() ? own : own.resolveSibling(path).normalize();
        } catch (InvalidPathException e) {
            return null;
        }
    }
}
