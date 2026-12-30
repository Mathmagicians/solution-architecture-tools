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
import java.util.stream.Stream;

/// The anchors the pages of a folder place, and the links of those pages that lead to one.
public final class Anchors {

    /// what fails of a link whose anchor no file places
    public static final String NOT_PLACED = "leads to an anchor no file places";

    /// A link that leads to an anchor no file places: its file, its line, and where it leads, as it
    /// is typed.
    public record Astray(Path file, int line, String leadsTo) {}

    private Anchors() {}

    /// The links of the pages of the folder that lead to an anchor no file places, in the order of
    /// the files and their lines. A link is read as a push reads it, over the lines of its block,
    /// and stands at the line it opens on.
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
                    int number = 0;
                    while (number < lines.size()) {
                        int from = number;
                        StringBuilder block = new StringBuilder();
                        List<Integer> ends = new ArrayList<>();
                        while (number < lines.size() && !lines.get(number).isBlank()) {
                            block.append(lines.get(number++)).append(' ');
                            ends.add(block.length());
                        }
                        Matcher link = Markdown.LINK.matcher(block);
                        while (link.find()) {
                            String leadsTo = Markdown.leadsTo(link.group());
                            String names = Markdown.namedIn(leadsTo);
                            Path page = names == null ? null : named(file, names);
                            Set<String> anchors = page == null ? null : placed.get(page);
                            if (anchors != null && !anchors.contains(Markdown.anchorIn(leadsTo))) {
                                int opens = link.start();
                                int line = (int) ends.stream().filter(end -> end <= opens).count();
                                astray.add(new Astray(file, from + line + 1, leadsTo));
                            }
                        }
                        number++;
                    }
                });
        return astray;
    }

    private static Set<String> placed(List<String> lines) {
        Set<String> placed = new HashSet<>();
        for (String line : lines) {
            Matcher anchor = Markdown.PLACED.matcher(line);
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
