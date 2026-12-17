package dk.mathmagicians.archie;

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

/// The linter of `archie.yaml`: a line per finding, every finding in one run. It reads no token and
/// calls no site. The settings the tool knows are those its template and its defaults name.
final class Lint {

    static final String HELP =
            """
            Lint archie.yaml, the settings of your site: a setting archie does not know, and a
            folder or a file a setting names that is not there. It prints a line per finding to
            standard error, archie.yaml:<line>: <setting>: <what fails>, every finding in one run,
            and nothing when the settings hold. It reads no token and calls no site.

            USAGE
              archie lint

            FLAGS
              -h, --help   Show help for a command

            EXAMPLES
              $ archie lint
              $ archie lint && archie confluence status
            """;

    private static final String FINDING = "%s:%d: %s: %s";
    private static final String UNKNOWN = "is no setting of " + Archie.NAME;
    private static final String NOT_THERE = "%s is not there";

    /// between a section and a setting of it, in the name of a setting
    private static final String OF = ".";

    /// A setting the template leaves out as a comment, `# decks:`: a line of prose holds a word
    /// that is no name of a setting before its colon, or none.
    private static final Pattern LEFT_OUT = Pattern.compile("(?m)^(\\s*)# ([a-z][a-z-]*:.*)$");

    /// the settings that name a folder or a file the tool reads, which is there before a command
    /// runs
    private static final Set<String> NAMES_WHAT_IS_THERE =
            Set.of(
                    Confluence.PAGES,
                    Confluence.PEOPLE,
                    Confluence.MIRRORED_FILES,
                    Jira.ISSUES,
                    Adr.OWN_TEMPLATE,
                    Slidev.DOCKERFILE,
                    Brief.AI_PROMPT);

    /// the settings under which stand the names a repository gives, its own: the folders of its
    /// records, the sets of its pages, the sizes of its images
    private static final Set<String> NAMES_ITS_OWN =
            Set.of(Adr.RECORDS, Confluence.PAGES, Confluence.SIZES);

    private Lint() {}

    /// Lints `archie.yaml` of the folder, and gives the code the command ends with.
    static int run(Path folder, PrintStream err) {
        // the refusals of a file that is not there, or is no YAML
        Settings.of(folder);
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
