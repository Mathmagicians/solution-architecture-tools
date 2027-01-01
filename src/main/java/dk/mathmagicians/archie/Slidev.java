package dk.mathmagicians.archie;

import dk.mathmagicians.archie.atlassian.Pages;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/// `archie slidev`: a deck is a `.md` file of the folder the setting `slidev.decks` names, played
/// by Slidev in Docker, from the image of the Dockerfile the setting `slidev.dockerfile` names.
/// Slidev gets the deck with its nuggets in place, written under `build/slides/decks`.
final class Slidev {

    static final String HELP =
            """
            Present, export, and publish a talk written as Markdown, for those approval meetings
            with IT boards. A deck is a .md file of the folder docs/slides, or of the folder the
            setting slidev.decks of archie.yaml names.

            For slides to work you need Docker installed. Archie takes it from there: she builds the
            Dockerfile the setting slidev.dockerfile names, and plays your deck in it with Slidev.
            A line of the deck that names a nugget, <!-- nugget: <file>#<nugget> -->, is replaced
            by that nugget before Slidev sees the deck; your deck stays as it is.

            USAGE
              archie slidev <subcommand> [flags] [--] [<deck>...]

            SUBCOMMANDS
              list:               The decks of the folder, a line each: its name and its title
              up <deck>:          Present the deck in the browser, with live reload and presenter
                                  notes; again, after a change, to show the change. One deck
                                  plays at a time: the deck that plays is stopped first
              up:                 Present the deck that was changed last
              check:              The decks that are up, a line each with its address, or that none is
              down:               Stop the decks that are up
              export [<deck>...]: A deck as a PDF and a PowerPoint with editable text; without a
                                  deck, every deck
              build [<deck>...]:  A deck as a static site, a folder of its own, to publish under a
                                  path, as GitHub Pages serves it; without a deck, every deck

            FLAGS
                  --base <path>   The path the site of build is served under, /<repository>/ on
                                  GitHub Pages. Without it, the setting slidev.base, else /
              -h, --help          Show help for a command

            EXAMPLES
              $ archie slidev list
              $ archie slidev up archies-journey
              $ archie slidev check
              $ archie slidev down
              $ archie slidev export
              $ archie slidev build --base /solution-architecture-tools/
            """;

    /// Docker, as the tool calls it: a command line, and what it answered.
    interface Docker {
        Answer run(List<String> command);

        /// The code a command ended with, and what it printed.
        record Answer(int code, String printed) {}

        /// Whom a folder of the machine belongs to, a user and a group by their numbers, as `chown`
        /// names them; nobody on a machine whose folders carry no such numbers.
        default Optional<String> owner(Path folder) {
            try {
                return Optional.of(
                        Files.getAttribute(folder, "unix:uid")
                                + ":"
                                + Files.getAttribute(folder, "unix:gid"));
            } catch (UnsupportedOperationException e) {
                return Optional.empty();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        /// What Docker is asked for the containers that are up, those whose name opens as the name.
        static List<String> up(String name) {
            return List.of(DOCKER, PS, FILTER, NAMED + name, FORMAT, NAMES);
        }

        /// What Docker is asked to stop the containers.
        static List<String> stop(List<String> containers) {
            List<String> stop = new ArrayList<>(List.of(DOCKER, STOP));
            stop.addAll(containers);
            return stop;
        }
    }

    static final String IMAGE = "archie-slidev";
    private static final String CONTAINER = IMAGE + "-";
    private static final Path GENERATED = Path.of("build", "slides", "decks");

    /// the setting of the one port a deck plays on
    static final String PORT = "slidev.port";

    private static final int LAST_PORT = 65535;
    static final String NO_PORT = "%s: %s: %s is no port, a number from 1 to " + LAST_PORT;

    private static final String USAGE =
            "archie slidev list | up [<deck>] | check | down | export [<deck>...] | build"
                    + " [--base <path>] [<deck>...]";

    static final String SECTION = "slidev";

    /// its subcommands, as they are typed; `export` and `build` are the commands of Slidev too
    static final String LIST = Archie.LIST;

    static final String EXPORT = "export";
    static final String BUILD = "build";

    /// The settings, as `archie.yaml` names them.
    static final String DECKS = "slidev.decks";

    static final String DOCKERFILE = "slidev.dockerfile";
    static final String SITE = "slidev.site";
    static final String BASE = "slidev.base";
    static final String EXPORTS = "slidev.exports";

    /// the line of the header of a deck where Slidev reads its title
    private static final Pattern TITLED = Pattern.compile("^title:\\s*[\"']?(.*?)[\"']?\\s*$");

    static final String PDF = ".pdf";
    static final String POWERPOINT = ".pptx";

    /// The folders of the image: the decks, the site it builds, and what it exports.
    private static final String IN_IMAGE_DECKS = "/slides";

    /// between the parts of a path of the image, and of the address of a site
    private static final String SLASH = "/";

    /// The setting of what a deck gets beside its decks: a place in the folder of the decks, and
    /// the folder of the repository it gets there.
    static final String MOUNTS = "slidev.mounts";

    /// the setting of the folder of the drawings, and the place a deck gets them at where the
    /// setting above names no folder: Slidev serves them from there
    private static final String DRAWINGS = Diagrams.DRAWINGS;

    static final String DRAWN_AT = "public/diagrams";

    /// the packages of Slidev: the image brings its own, and the machine's stay out of it
    static final String PACKAGES = "node_modules";

    private static final String IN_IMAGE_SITE = "/site";
    private static final String IN_IMAGE_EXPORTS = "/pdf";

    private static final String DOCKER = Archie.DOCKER;

    /// what Docker is asked for the containers that are up
    static final String PS = "ps";

    /// a person's own line: the mirror a machine that may not ask Microsoft's registry asks instead
    static final String MIRROR = "MCR";

    /// what the image is built with to play as the owner of the folders Slidev writes into
    static final String OWNER = "OWNER";

    static final String RUN = "run";
    static final String ONCE = "--rm";
    static final String NAME = "--name";
    static final String STOP = "stop";
    static final String FILTER = "--filter";

    /// the filter of the containers whose name opens so, and the format that prints their names
    static final String NAMED = "name=";

    static final String NAMES = "{{.Names}}";
    private static final String MOUNT = "-v";
    private static final String MOUNTED = "%s:%s";

    /// at the end of a mount the image only reads
    private static final String READ_ONLY = ":ro";

    static final String FORMAT = "--format";

    static final String ADDRESS = "http://localhost:%d";
    static final String LISTED = "%s\t%s";
    static final String NONE_UP = "no deck is up: archie slidev up <deck>";
    static final String NO_DECK = "no deck %s in %s%s";
    static final String NO_DECKS = "no deck in %s: a .md file is one";
    private static final String NO_IMAGE =
            "the image of Slidev this tool publishes is not there yet: name your own Dockerfile"
                    + " with the setting %s of %s";

    private static String file(String deck) {
        return deck + Pages.MD;
    }

    /// A folder or a file of the machine, as Docker mounts it in the image.
    private static List<String> mount(Object ofTheMachine, String inImage) {
        return List.of(MOUNT, MOUNTED.formatted(ofTheMachine, inImage));
    }

    private final Path folder;
    private final PrintStream out;
    private final Docker docker;
    private final Settings settings;
    private final Path decks;

    /// the one port a deck plays on
    private final int port;

    private final Account account;

    private Slidev(Path folder, Account account, PrintStream out, Docker docker) {
        this.folder = folder.toAbsolutePath();
        this.account = account;
        this.out = out;
        this.docker = docker;
        this.settings = Settings.ofOrDefaults(folder);
        this.decks = this.folder.resolve(settings.value(DECKS));
        this.port = port(settings);
    }

    /// Runs the subcommand the words name. `base` is the flag `--base`, or nothing.
    static void run(
            Path folder,
            Account account,
            PrintStream out,
            Docker docker,
            String base,
            List<String> words) {
        String subcommand = words.isEmpty() ? "" : words.get(0);
        List<String> named = words.subList(Math.min(1, words.size()), words.size());
        Slidev slidev = new Slidev(folder, account, out, docker);
        if (subcommand.equals(LIST) && named.isEmpty()) {
            slidev.list();
        } else if (subcommand.equals(Archie.UP) && named.size() <= 1) {
            slidev.up(named);
        } else if (subcommand.equals(Archie.CHECK) && named.isEmpty()) {
            slidev.check();
        } else if (subcommand.equals(Archie.DOWN) && named.isEmpty()) {
            slidev.down();
        } else if (subcommand.equals(EXPORT)) {
            slidev.export(named);
        } else if (subcommand.equals(BUILD)) {
            slidev.build(named, base);
        } else {
            throw Refused.usage(USAGE);
        }
    }

    /// The decks of the folder, a line each, its name and its title; Docker is not asked.
    private void list() {
        List<String> all = all();
        if (all.isEmpty()) {
            out.println(NO_DECKS.formatted(settings.value(DECKS)));
        }
        all.forEach(deck -> out.println(LISTED.formatted(deck, title(deck))));
    }

    /// The title of a deck: the `title` of its first lines, between the two `---`, or else its
    /// first `# ` line, or nothing.
    private String title(String deck) {
        List<String> lines;
        try {
            lines = Files.readAllLines(decks.resolve(file(deck)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        int from = 0;
        if (!lines.isEmpty() && lines.get(0).strip().equals(Pages.HEADER)) {
            for (from = 1;
                    from < lines.size() && !lines.get(from).strip().equals(Pages.HEADER);
                    from++) {
                Matcher titled = TITLED.matcher(lines.get(from));
                if (titled.matches()) {
                    return titled.group(1);
                }
            }
        }
        return lines.stream()
                .skip(from)
                .filter(line -> line.startsWith(Pages.TITLE))
                .map(line -> line.substring(Pages.TITLE.length()).strip())
                .findFirst()
                .orElse("");
    }

    /// Plays the deck that is named, or the one that was changed last where none is. One deck plays
    /// at a time, on the one port: a deck that plays is stopped before another starts.
    private void up(List<String> named) {
        Optional<String> played =
                named.isEmpty() ? changedLast() : Optional.of(decks(named).get(0));
        if (played.isEmpty()) {
            out.println(NO_DECKS.formatted(settings.value(DECKS)));
            return;
        }
        String deck = played.get();
        List<String> mounts = prepared(deck);
        List<String> up = up();
        stop(up.stream().filter(other -> !other.equals(deck)).toList());
        if (!up.contains(deck)) {
            List<String> command =
                    new ArrayList<>(List.of(DOCKER, RUN, "-d", ONCE, NAME, CONTAINER + deck));
            command.addAll(List.of("-p", "127.0.0.1:%1$d:%1$d".formatted(port)));
            command.addAll(mounts);
            command.addAll(List.of(IMAGE, file(deck), "--remote", "--port=" + port));
            docker(command);
        }
        out.println(listed(deck));
    }

    /// The deck whose file was changed last, the first by name where two were changed at once, or
    /// none where the folder has no deck.
    private Optional<String> changedLast() {
        String last = null;
        FileTime at = null;
        for (String deck : all()) {
            FileTime changed;
            try {
                changed = Files.getLastModifiedTime(decks.resolve(file(deck)));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            if (at == null || changed.compareTo(at) > 0) {
                last = deck;
                at = changed;
            }
        }
        return Optional.ofNullable(last);
    }

    private void stop(List<String> decks) {
        if (!decks.isEmpty()) {
            docker(Docker.stop(decks.stream().map(deck -> CONTAINER + deck).toList()));
        }
    }

    private void check() {
        List<String> up = up();
        if (up.isEmpty()) {
            out.println(NONE_UP);
        }
        up.forEach(deck -> out.println(listed(deck)));
    }

    private void down() {
        List<String> up = up();
        stop(up);
        up.forEach(out::println);
    }

    private void export(List<String> named) {
        Path exports = Path.of(settings.value(EXPORTS));
        for (String deck : decks(named)) {
            List<String> run = played(deck, exports, IN_IMAGE_EXPORTS, EXPORT);
            List<String> waits = List.of("--wait", "3000", "--timeout", "120000", "--output");
            List<String> pdf = new ArrayList<>(run);
            pdf.addAll(waits);
            pdf.add(IN_IMAGE_EXPORTS + SLASH + deck + PDF);
            docker(pdf);
            List<String> powerPoint = new ArrayList<>(run);
            powerPoint.addAll(List.of(FORMAT, "pptx-editable"));
            powerPoint.addAll(waits);
            powerPoint.add(IN_IMAGE_EXPORTS + SLASH + deck + POWERPOINT);
            docker(powerPoint);
            out.println(exports.resolve(deck + PDF));
            out.println(exports.resolve(deck + POWERPOINT));
        }
    }

    private void build(List<String> named, String base) {
        Path site = Path.of(settings.value(SITE));
        String under = slashed(base != null ? base : settings.value(BASE));
        for (String deck : decks(named)) {
            List<String> command = played(deck, site, IN_IMAGE_SITE, BUILD);
            command.addAll(
                    List.of("--base", under + deck + SLASH, "--out", IN_IMAGE_SITE + SLASH + deck));
            docker(command);
            out.println(site.resolve(deck));
        }
    }

    /// The command that plays a deck once, with a folder of the repository mounted for what Slidev
    /// writes: `docker run`, the mounts, the image, and what Slidev does with the deck.
    private List<String> played(String deck, Path written, String inImage, String does) {
        List<String> command = new ArrayList<>(List.of(DOCKER, RUN, ONCE));
        command.addAll(prepared(deck));
        command.addAll(mount(made(folder.resolve(written)), inImage));
        command.addAll(List.of(IMAGE, does, file(deck)));
        return command;
    }

    private String listed(String deck) {
        return LISTED.formatted(deck, ADDRESS.formatted(port));
    }

    /// A path with a slash at both ends, as a site is served under it.
    private static String slashed(String base) {
        String inner = base.replaceAll("^/+|/+$", "");
        return inner.isEmpty() ? SLASH : SLASH + inner + SLASH;
    }

    /// The image is built, and the deck written with its nuggets in place: the mounts that give
    /// Slidev the folder of the written decks as its folder, the packages of the image, and what
    /// the folder of the decks holds beside its decks. A folder is mounted and never the one file
    /// of the deck: Docker drops the mount of a file when an editor replaces the file.
    private List<String> prepared(String deck) {
        image();
        Path written = folder.resolve(GENERATED).resolve(file(deck));
        try {
            Files.createDirectories(written.getParent());
            List<String> lines = Files.readAllLines(decks.resolve(file(deck)));
            Files.writeString(
                    written,
                    String.join("\n", Nugget.embedded(folder, lines)) + "\n",
                    StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        List<String> mounts = new ArrayList<>(mount(written.getParent(), IN_IMAGE_DECKS));
        mounts.addAll(List.of(MOUNT, IN_IMAGE_DECKS + SLASH + PACKAGES));
        made(written.resolveSibling(PACKAGES));
        beside(folder, settings)
                .forEach(
                        (place, given) -> {
                            landsAt(written.resolveSibling(place), given);
                            mounts.addAll(mount(given, IN_IMAGE_DECKS + SLASH + place + READ_ONLY));
                        });
        return mounts;
    }

    /// What a deck gets beside its decks, each at its place in the folder of the decks: the folders
    /// the setting names, or the drawings archie diagrams generated where it names none, and what
    /// the folder of the decks holds. A folder that is not there is not given. A slide shows a
    /// drawing as /diagrams/<name>.svg.
    static Map<String, Path> beside(Path folder, Settings settings) {
        Map<String, Path> named =
                settings.names(MOUNTS)
                        ? settings.named(MOUNTS)
                        : Map.of(DRAWN_AT, folder.resolve(settings.value(DRAWINGS)));
        Map<String, Path> beside = new TreeMap<>();
        named.forEach(
                (place, given) -> {
                    if (Files.isDirectory(given)) {
                        beside.put(place, given.toAbsolutePath());
                    }
                });
        Set<String> mounted = Set.copyOf(beside.keySet());
        for (Path entry : besideTheDecks(folder.resolve(settings.value(DECKS)))) {
            give(beside, mounted, entry, entry.getFileName().toString());
        }
        return beside;
    }

    /// An entry of the folder of the decks, at its place: whole, or by what it holds where a mount
    /// lands in it, since Docker makes no folder in one it only reads. An entry at the place of a
    /// mount gives way to it.
    private static void give(
            Map<String, Path> beside, Set<String> mounted, Path entry, String place) {
        if (mounted.contains(place)) {
            return;
        }
        String in = place + SLASH;
        if (!Files.isDirectory(entry) || mounted.stream().noneMatch(at -> at.startsWith(in))) {
            beside.put(place, entry);
            return;
        }
        try (Stream<Path> held = Files.list(entry)) {
            held.forEach(inner -> give(beside, mounted, inner, in + inner.getFileName()));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// What the folder of the decks holds beside its decks and the packages of the machine: the
    /// pictures, the components, and the package file a deck is played with.
    private static List<Path> besideTheDecks(Path decks) {
        try (Stream<Path> files = Files.list(decks)) {
            return files.filter(
                            file -> {
                                String name = file.getFileName().toString();
                                return !name.endsWith(Pages.MD) && !name.equals(PACKAGES);
                            })
                    .sorted()
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// A value the image is built with, by the name its Dockerfile takes it as.
    private static List<String> taken(String name, String value) {
        return List.of("--build-arg", name + "=" + value);
    }

    /// A folder Docker writes into or mounts at, made by the tool: one Docker makes is root's.
    private static Path made(Path folder) {
        try {
            return Files.createDirectories(folder);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// The place a mount lands at in the folder of the written decks, made as what is mounted there
    /// is, a folder or a file: a place Docker makes is root's.
    private static void landsAt(Path place, Path given) {
        if (Files.isDirectory(given)) {
            made(place);
        } else if (Files.notExists(place)) {
            made(place.getParent());
            try {
                Files.createFile(place);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }

    private boolean built;

    private void image() {
        if (built) {
            return;
        }
        String named = settings.valueOr(DOCKERFILE, null);
        if (named == null) {
            throw new Refused(NO_IMAGE, DOCKERFILE, Init.SETTINGS);
        }
        Path dockerfile = folder.resolve(named);
        List<String> build = new ArrayList<>(List.of(DOCKER, "build", "-q", "-t", IMAGE));
        String mirror = account.valueOr(MIRROR, null);
        if (mirror != null) {
            build.addAll(taken(MIRROR, mirror));
        }
        docker.owner(made(folder.resolve(GENERATED)))
                .ifPresent(owner -> build.addAll(taken(OWNER, owner)));
        build.addAll(List.of("-f", dockerfile.toString(), dockerfile.getParent().toString()));
        docker(build);
        built = true;
    }

    /// The decks that are up, by the containers Docker lists.
    private List<String> up() {
        String listed = docker(Docker.up(CONTAINER));
        return listed.lines()
                .map(String::strip)
                .filter(name -> name.startsWith(CONTAINER))
                .map(name -> name.substring(CONTAINER.length()))
                .sorted()
                .toList();
    }

    /// The port the setting names, or the refusal of a value that is no port.
    private static int port(Settings settings) {
        String named = settings.value(PORT);
        try {
            int port = Integer.parseInt(named);
            if (port >= 1 && port <= LAST_PORT) {
                return port;
            }
        } catch (NumberFormatException e) {
            // refused below, as a number out of range is
        }
        throw new Refused(NO_PORT, Init.SETTINGS, PORT, named);
    }

    /// The decks that are named, or every deck where none is; a name the folder has not is refused.
    private List<String> decks(List<String> named) {
        List<String> all = all();
        for (String deck : named) {
            if (!all.contains(deck)) {
                throw new Refused(NO_DECK, deck, settings.value(DECKS), Refused.itHas(all));
            }
        }
        return named.isEmpty() ? all : named;
    }

    /// Every deck of the folder, by name: a `.md` file is a deck.
    private List<String> all() {
        if (!Files.isDirectory(decks)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(decks)) {
            return files.map(file -> file.getFileName().toString())
                    .filter(name -> name.endsWith(Pages.MD))
                    .map(name -> name.substring(0, name.length() - Pages.MD.length()))
                    .sorted()
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// What Docker printed; a command that ends red is refused with what was run.
    private String docker(List<String> command) {
        Docker.Answer answer = docker.run(command);
        if (answer.code() != 0) {
            throw Refused.endedWith(String.join(" ", command), answer.code());
        }
        return answer.printed();
    }
}
