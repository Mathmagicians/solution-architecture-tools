package dk.mathmagicians.archie.atlassian;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashMap;
import java.util.Map;

/// The people a page mentions and an issue is assigned to: a file with a line per person, the name
/// as `@First.Last`, a tab, and the account id of Atlassian.
final class People {

    /// the file of the people in the folder of the pages, where no setting names another
    static final String FILE = "people.tsv";

    static final String LINE = "%s\t%s\n";
    private static final String BETWEEN = "\t";

    private People() {}

    /// The account id of each person by name, in the order of the file; none where no file is.
    static Map<String, String> of(Path file) {
        Map<String, String> people = new LinkedHashMap<>();
        for (String line : Text.linesOrNone(file)) {
            String[] fields = line.split(BETWEEN, -1);
            if (fields.length == 2) {
                people.put(fields[0], fields[1]);
            }
        }
        return people;
    }

    /// The file has a line more, of the person with the account id.
    static void add(Path file, String name, String account) {
        try {
            Files.writeString(
                    file,
                    LINE.formatted(name, account),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
