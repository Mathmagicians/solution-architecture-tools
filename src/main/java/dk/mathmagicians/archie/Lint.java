package dk.mathmagicians.archie;

import dk.mathmagicians.archie.atlassian.Anchors;
import dk.mathmagicians.archie.atlassian.Confluence;
import dk.mathmagicians.archie.atlassian.Jira;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.nodes.Tag;

/// The linter of a repository, its `archie.yaml` and the pages, the sources, and the Dockerfile
/// that file names: a line per finding, every finding in one run. It reads no token and calls no
/// site. The settings the tool knows are those its template and its defaults name.
final class Lint {

    static final String HELP =
            """
            Lint archie.yaml, the settings of your site: a setting archie does not know, and a
            folder or a file a setting names that is not there. It prints a line per finding to
            standard error, <file>:<line>: <what it is about>: <what fails>, every finding in one
            run, and nothing when all holds. It reads no token and calls no site.

            With the setting confluence.pages, it reads the pages of that folder too, or of each
            set: a link to an anchor, [the ladder](the-way-out.md#the-ladder), is a finding where
            the page it names places no such anchor, <a name="the-ladder"></a>.

            With the setting lint.sources, it reads the Java sources of that folder too, as the
            compiler of a JDK reads them, and holds them to one home per fact: a text a class
            types that stands in two places is a finding, with both places. A mark of one or two
            characters, a number, a text block, and what an annotation names are no finding. A
            text two facts spell alike has a line in the file two-facts.txt of that folder: the
            text as it is typed, and what the facts are. A line whose text stands in one place
            again is a finding too.

            With the setting slidev.dockerfile, it reads that Dockerfile too, for the user a
            container of it writes as: a last stage that names no USER is a finding at its FROM,
            and a last USER that is root, by its name or its number, a finding at its line. A
            user the build names, USER ${OWNER}, is none.

            USAGE
              archie lint

            FLAGS
              -h, --help   Show help for a command

            EXAMPLES
              $ archie lint
              $ archie lint && archie confluence status
            """;

    static final String FINDING = "%s:%d: %s: %s";
    static final String UNKNOWN = "is no setting of " + Archie.NAME;
    static final String NOT_THERE = Nugget.NOT_THERE;

    /// the setting that names the folder of the Java sources, which are read where it is named
    static final String SOURCES = "lint.sources";

    private static final String OF = Settings.OF;

    /// A setting the template leaves out as a comment, `# decks:`: a line of prose holds a word
    /// that is no name of a setting before its colon, or none.
    private static final Pattern LEFT_OUT = Pattern.compile("(?m)^(\\s*)# ([a-z][a-z-]*:.*)$");

    /// the settings that name a folder or a file the tool reads, which is there before a command
    /// runs
    private static final Set<String> NAMES_WHAT_IS_THERE =
            Set.of(
                    Confluence.PAGES,
                    Confluence.MIRRORED_FILES,
                    Jira.ISSUES,
                    Adr.OWN_TEMPLATE,
                    Slidev.DOCKERFILE,
                    Brief.AI_PROMPT,
                    SOURCES);

    /// the settings under which stand the names a repository gives, its own: the folders of its
    /// records, the sets of its pages, the sizes of its images, the places a deck gets a folder at
    private static final Set<String> NAMES_ITS_OWN =
            Set.of(Adr.RECORDS, Confluence.PAGES, Confluence.SIZES, Slidev.MOUNTS);

    private Lint() {}

    /// Lints `archie.yaml` of the folder, and gives the code the command ends with.
    static int run(Path folder, PrintStream err) {
        // the refusals of a file that is not there, or is no YAML
        Settings settings = Settings.of(folder);
        Set<String> known = Known.SETTINGS;
        List<String> findings = new ArrayList<>();
        each(
                read(folder.resolve(Init.SETTINGS)),
                "",
                setting -> known.contains(setting) && !NAMES_ITS_OWN.contains(setting),
                (setting, node) -> {
                    int line = node.key().getStartMark().getLine() + 1;
                    if (!known.contains(setting)) {
                        findings.add(finding(line, setting, UNKNOWN));
                    } else if (NAMES_WHAT_IS_THERE.contains(setting)
                            && node.value() instanceof ScalarNode named
                            && !named.getTag().equals(Tag.NULL)
                            && !Files.exists(folder.resolve(named.getValue()))) {
                        findings.add(finding(line, setting, NOT_THERE.formatted(named.getValue())));
                    }
                });
        for (Path pages : Confluence.folders(settings)) {
            if (!Files.isDirectory(pages)) {
                continue;
            }
            for (Anchors.Astray link : Anchors.astray(pages)) {
                findings.add(
                        FINDING.formatted(
                                Archie.path(folder, link.file()),
                                link.line(),
                                link.leadsTo(),
                                Anchors.NOT_PLACED));
            }
        }
        Path sources = settings.pathOr(SOURCES, null);
        if (sources != null && Files.isDirectory(sources)) {
            findings.addAll(Sources.findings(folder, sources));
        }
        Path dockerfile = settings.pathOr(Slidev.DOCKERFILE, null);
        if (dockerfile != null && Files.isRegularFile(dockerfile)) {
            findings.addAll(Dockerfile.findings(folder, dockerfile));
        }
        findings.forEach(err::println);
        return findings.isEmpty() ? Archie.OK : Archie.REFUSED;
    }

    private static String finding(int line, String setting, String fails) {
        return FINDING.formatted(Init.SETTINGS, line, setting, fails);
    }

    /// A setting of a file, with where it stands.
    private record Named(Node key, Node value) {}

    /// Every setting of the YAML, sections first, each under its name, `confluence.pages`. A
    /// section that is not to be entered is given, and its settings are not.
    private static void each(
            Node node, String section, Predicate<String> entered, BiConsumer<String, Named> seen) {
        if (!(node instanceof MappingNode settings)) {
            return;
        }
        for (NodeTuple tuple : settings.getValue()) {
            if (tuple.getKeyNode() instanceof ScalarNode key) {
                String setting = section + key.getValue();
                seen.accept(setting, new Named(key, tuple.getValueNode()));
                if (entered.test(setting)) {
                    each(tuple.getValueNode(), setting + OF, entered, seen);
                }
            }
        }
    }

    private static Node read(Path file) {
        try {
            return compose(Files.readString(file));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Node compose(String yaml) {
        return new Yaml(new SafeConstructor(new LoaderOptions())).compose(new StringReader(yaml));
    }

    /// The settings the tool knows, read once: those of the template `archie init` writes, the ones
    /// it leaves out as a comment too, and those of the defaults.
    private static final class Known {
        static final Set<String> SETTINGS = read();

        private static Set<String> read() {
            Set<String> known = new HashSet<>();
            String template = LEFT_OUT.matcher(text(Init.SETTINGS)).replaceAll("$1$2");
            for (String yaml : List.of(template, text(Settings.DEFAULTS))) {
                each(compose(yaml), "", setting -> true, (setting, node) -> known.add(setting));
            }
            return known;
        }

        private static String text(String resource) {
            try (InputStream brought = Archie.resource(resource)) {
                return new String(brought.readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }
}
