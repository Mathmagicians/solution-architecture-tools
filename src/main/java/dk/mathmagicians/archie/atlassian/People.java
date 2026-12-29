package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.Cache;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/// The people a page mentions and an issue is assigned to: the section `people` of the cache, a
/// line per person, the name as a page writes it after its `@`, and the account id of Atlassian.
public final class People {

    /// the file of the people
    static final String FILE = Cache.FILE;

    /// the section of the cache the people are, and the sign a page writes before a name
    public static final String SECTION = "people";

    static final String AT = "@";

    private People() {}

    /// The account id of each person by name, `@First.Last`, in the order of the file; none where
    /// no file is.
    static Map<String, String> of(Path file) {
        Map<String, String> people = new LinkedHashMap<>();
        Cache.of(file, SECTION)
                .forEach(
                        (name, account) ->
                                people.put(name.startsWith(AT) ? name : AT + name, account));
        return people;
    }

    /// The file has a line more, of the person with the account id.
    static void add(Path file, String name, String account) {
        Cache.add(file, SECTION, name.substring(AT.length()), account);
    }
}
