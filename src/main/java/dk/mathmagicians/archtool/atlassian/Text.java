package dk.mathmagicians.archtool.atlassian;

import dk.mathmagicians.archtool.Refused;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/// The lines of a text file, as a page and an issue are read: a line ends at a line feed, and a
/// carriage return before it is not part of the line.
final class Text {

    private Text() {}

    /// The lines of the file, or the refusal that names a file that is not there.
    static List<String> lines(Path file) {
        try {
            return lines(Files.readString(file, StandardCharsets.UTF_8));
        } catch (NoSuchFileException e) {
            throw new Refused(file + " is no file");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// The lines of the file, none where the file is not there.
    static List<String> linesOrNone(Path file) {
        return Files.isRegularFile(file) ? lines(file) : List.of();
    }

    static List<String> lines(String text) {
        List<String> lines = new ArrayList<>(Arrays.asList(text.split("\n", -1)));
        if (lines.get(lines.size() - 1).isEmpty()) {
            lines.remove(lines.size() - 1);
        }
        lines.replaceAll(line -> line.endsWith("\r") ? line.substring(0, line.length() - 1) : line);
        return lines;
    }
}
