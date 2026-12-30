package dk.mathmagicians.archie;

import java.util.ArrayList;
import java.util.List;

/// A nugget as a file of Markdown marks it, built from the comment and the words `Nugget` reads.
public final class NuggetFixtures {

    private NuggetFixtures() {}

    private static Nugget.Comment ofMarkdown() {
        return Nugget.COMMENTS.get(0);
    }

    /// The line that opens the nugget of the name.
    public static String opens(String name) {
        return ofMarkdown().written(Nugget.OPENING.replace(Nugget.NAMED, name));
    }

    /// The line of a deck that takes the nugget of an address, `<file>#<nugget>`.
    public static String takes(String address) {
        return opens(address);
    }

    /// The line that closes a nugget.
    public static String closes() {
        return ofMarkdown().written(Nugget.CLOSING);
    }

    /// A line of an example in the manual: three spaces in, under the item of a list.
    public static String underAnItem(String line) {
        return "   " + line;
    }

    /// The lines of the nugget between its two markers.
    public static List<String> nugget(String name, String... lines) {
        List<String> marked = new ArrayList<>(List.of(opens(name)));
        marked.addAll(List.of(lines));
        marked.add(closes());
        return marked;
    }
}
