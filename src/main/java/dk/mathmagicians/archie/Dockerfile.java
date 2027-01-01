package dk.mathmagicians.archie;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/// A Dockerfile, read for the user a container of its image plays as: the last `USER` after its
/// last `FROM`. A container that plays as root writes root's files into a folder it is given.
final class Dockerfile {

    static final String FROM = "FROM";
    static final String USER = "USER";

    /// root as a Dockerfile names it, by its name and by its number
    static final String ROOT = "root";

    static final String ROOT_BY_NUMBER = "0";

    static final String NO_USER =
            "is followed by no " + USER + ": a container writes as the user of its base";
    static final String AS_ROOT =
            "plays as " + ROOT + ": what a container writes is " + ROOT + "'s";

    /// A line that opens a stage or names a user, in capitals or in small letters as Docker reads
    /// both, with what it names.
    private static final Pattern NAMES =
            Pattern.compile("(?i)^(" + FROM + "|" + USER + ")\\s+(\\S+)");

    /// root alone, or before a group
    private static final Pattern IS_ROOT =
            Pattern.compile("(?:" + ROOT + "|" + ROOT_BY_NUMBER + ")(?::.*)?");

    private Dockerfile() {}

    /// A line of the file as it is typed, with its number.
    private record Line(int number, String typed) {}

    /// What a container of the Dockerfile writes as, a finding where that is root or not said: a
    /// last stage no `USER` follows, at its `FROM`, and a last `USER` that is root, at its line. A
    /// user the build names, `USER ${OWNER}`, is no finding.
    static List<String> findings(Path top, Path file) {
        Line stage = null;
        Line user = null;
        String named = null;
        List<String> lines = read(file);
        for (int number = 1; number <= lines.size(); number++) {
            String typed = lines.get(number - 1).strip();
            Matcher names = NAMES.matcher(typed);
            if (!names.find()) {
                continue;
            }
            if (names.group(1).equalsIgnoreCase(FROM)) {
                stage = new Line(number, typed);
                user = null;
            } else {
                user = new Line(number, typed);
                named = names.group(2);
            }
        }
        String path = Archie.path(top, file);
        if (stage == null) {
            return List.of();
        }
        if (user == null) {
            return List.of(Lint.FINDING.formatted(path, stage.number(), FROM, NO_USER));
        }
        return IS_ROOT.matcher(named).matches()
                ? List.of(Lint.FINDING.formatted(path, user.number(), user.typed(), AS_ROOT))
                : List.of();
    }

    private static List<String> read(Path file) {
        try {
            return Files.readAllLines(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
