package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.Refused;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import tools.jackson.databind.JsonNode;

/// What a pull reads: a page of Confluence as the Markdown its file holds, and the difference of
/// the two as git shows one.
final class Pull {

    private static final String PAGE = Plan.STORAGE_OF;
    private static final String USERS = "/wiki/api/v2/users-bulk";
    private static final Pattern ACCOUNT = Pattern.compile("ri:account-id=\"([^\"]*)\"");
    private static final Pattern DRAWING_FENCE = Pattern.compile("^```mermaid ([^ ]+\\.drawio)$");

    /// how the fence of a drawing opens where the file has its Mermaid
    private static final String OF_MERMAID = Markdown.FENCE + "mermaid ";

    private static final String NOT_LETTERS = "[^A-Za-z]";

    /// the two sides of a difference, as the lines of git name them
    private static final String THEIRS = "confluence";

    private static final String OURS = "files";
    private static final String NO_GIT = "git shows the difference, and did not run: %s";

    private final Site site;
    private final Path people;
    private final String host;
    private final Map<String, Integer> sizes;

    /// The file of the people gets a line per person a pulled page mentions and it does not know;
    /// the host is where an issue is linked; the sizes are the width of an image by its name.
    Pull(Site site, Path people, String host, Map<String, Integer> sizes) {
        this.site = site;
        this.people = people;
        this.host = host.replaceAll("/+$", "");
        this.sizes = sizes;
    }

    /// The page as Markdown, its title the first line, its images by the paths the file names them
    /// by. A fence that names a drawing holds the text the file has in its fence of that name:
    /// Confluence holds the drawing only. A drawing the file has no Mermaid of is a fence of
    /// draw.io, and no Mermaid is made of it.
    String markdown(String id, Path file) {
        JsonNode page = site.get(PAGE.formatted(id));
        String storage = Site.text(page.path("body").path("storage").path("value"));
        learn(storage);
        List<String> lines = Text.lines(file);
        Map<String, StringBuilder> fences = new HashMap<>();
        String name = "";
        for (String line : lines) {
            Matcher fence = DRAWING_FENCE.matcher(line);
            if (!name.isEmpty() && line.startsWith(Markdown.FENCE)) {
                name = "";
            } else if (!name.isEmpty()) {
                fences.get(name).append(line).append('\n');
            } else if (fence.matches()) {
                name = fence.group(1);
                fences.put(name, new StringBuilder());
            }
        }
        StringBuilder markdown = new StringBuilder("# " + Site.text(page.path("title")) + "\n\n");
        String pulled =
                FromStorage.of(
                        storage,
                        who(),
                        List.copyOf(new TreeSet<>(Storage.namedImages(lines))),
                        host,
                        sizes);
        for (String line : pulled.lines().toList()) {
            if (line.startsWith(FromStorage.DRAWIO)
                    && fences.containsKey(line.substring(FromStorage.DRAWIO.length()))) {
                markdown.append(OF_MERMAID)
                        .append(line.substring(FromStorage.DRAWIO.length()))
                        .append('\n');
            } else if (line.startsWith(FromStorage.DRAWN)) {
                markdown.append(
                        fences.getOrDefault(
                                line.substring(FromStorage.DRAWN.length()), new StringBuilder()));
            } else {
                markdown.append(line).append('\n');
            }
        }
        return markdown.toString();
    }

    /// The file holds the page: its header as it is, and the Markdown of the page after it.
    void write(String id, Path file) {
        String markdown = markdown(id, file);
        List<String> lines = Text.lines(file);
        StringBuilder text = new StringBuilder();
        for (String line : lines.subList(0, Pages.body(lines))) {
            text.append(line).append('\n');
        }
        try {
            Files.writeString(file, text + markdown);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// The page and its file side by side under the folder, by the name of the file, for git to
    /// show the difference of.
    void sideBySide(String id, Path file, Path name, Path folder) {
        List<String> lines = Text.lines(file);
        String ours = String.join("\n", lines.subList(Pages.body(lines), lines.size())) + "\n";
        try {
            Path theirs = folder.resolve(THEIRS).resolve(name.toString());
            Path our = folder.resolve(OURS).resolve(name.toString());
            Files.createDirectories(theirs.getParent());
            Files.createDirectories(our.getParent());
            Files.writeString(theirs, markdown(id, file));
            Files.writeString(our, ours);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// What a push changes, as git shows a difference: a line of Confluence that goes, `-`, and a
    /// line of the file that comes, `+`.
    static void difference(Path folder, PrintStream out) {
        if (!Files.isDirectory(folder.resolve(THEIRS))) {
            return;
        }
        try {
            Process git =
                    new ProcessBuilder("git", "diff", "--no-index", "--", THEIRS, OURS)
                            .directory(folder.toFile())
                            .redirectErrorStream(true)
                            .start();
            out.print(new String(git.getInputStream().readAllBytes(), StandardCharsets.UTF_8));
            git.waitFor();
        } catch (IOException e) {
            throw new Refused(NO_GIT, e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new Refused(NO_GIT, "interrupted");
        }
    }

    /// The people by their account id, as the file of the people names them.
    private Map<String, String> who() {
        Map<String, String> who = new HashMap<>();
        for (String line : Text.linesOrNone(people)) {
            String[] fields = line.split("\t");
            if (fields.length == 2) {
                who.put(fields[1], fields[0]);
            }
        }
        return who;
    }

    /// A person a page mentions and the file of the people does not know gets a line there, as
    /// `@First.Last`, where the site says the name.
    private void learn(String storage) {
        Map<String, String> who = who();
        Matcher account = ACCOUNT.matcher(storage);
        while (account.find()) {
            String id = account.group(1);
            if (who.containsKey(id)) {
                continue;
            }
            String name;
            try {
                name =
                        Site.text(
                                site.send("POST", USERS, Map.of("accountIds", List.of(id)))
                                        .path("results")
                                        .path(0)
                                        .path("displayName"));
            } catch (Refused e) {
                // a token that may not read the people leaves the mention as its account id
                continue;
            }
            String[] words = name.strip().split("\\s+");
            String first = words[0].replaceAll(NOT_LETTERS, "");
            String last = words[words.length - 1].replaceAll(NOT_LETTERS, "");
            if (words.length < 2 || first.isEmpty() || last.isEmpty()) {
                continue;
            }
            String handle = "@" + first + "." + last;
            if (who.containsValue(handle)) {
                continue;
            }
            who.put(id, handle);
            try {
                Files.writeString(
                        people,
                        handle + "\t" + id + "\n",
                        StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }
}
