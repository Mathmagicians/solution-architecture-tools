package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.Cache;
import dk.mathmagicians.archie.Refused;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/// The people a page mentions and an issue is assigned to: the section `people` of the cache, a
/// line per person, the name as a page writes it after its `@`, and the account id of Atlassian.
final class People {

    /// the file of the people, where no setting names another
    static final String FILE = Cache.FILE;

    /// the section of the cache the people are, and the sign a page writes before a name
    static final String SECTION = "people";

    static final String AT = "@";

    /// the file the people were, a line per person with a tab, and what is said of one
    static final String BEFORE = "people.tsv";

    static final String NOT_READ =
            "%s is not read: the people are the section %s of a YAML file, a line `First.Last:"
                    + " <account id>` each, in %s, or in the file %s names";

    private People() {}

    /// The account id of each person by name, `@First.Last`, in the order of the file; none where
    /// no file is.
    static Map<String, String> of(Path file) {
        if (file.getFileName().toString().equals(BEFORE)) {
            throw notRead(file);
        }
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

    /// A file of names and tabs is said, and never passed by: a page would lose its mentions.
    static Refused notRead(Path file) {
        return new Refused(NOT_READ, file, SECTION, Cache.FILE, Confluence.PEOPLE);
    }
}
