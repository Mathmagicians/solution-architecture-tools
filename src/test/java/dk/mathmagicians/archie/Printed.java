package dk.mathmagicians.archie;

import dk.mathmagicians.archie.atlassian.FileFixtures;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/// What a command printed, for a test to read: the stream the command prints to, and its text.
public final class Printed {

    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    private final PrintStream stream = new PrintStream(bytes, true, StandardCharsets.UTF_8);

    public PrintStream stream() {
        return stream;
    }

    /// The text with a line ending as a line feed, so a test reads the same on every machine.
    public String text() {
        return bytes.toString(StandardCharsets.UTF_8)
                .replace("\r" + FileFixtures.LINE_BREAK, FileFixtures.LINE_BREAK);
    }

    /// The text with the separators of a path as a slash too.
    public String portable() {
        return text().replace('\\', '/');
    }

    /// Forgets what was printed so far.
    public void reset() {
        bytes.reset();
    }
}
