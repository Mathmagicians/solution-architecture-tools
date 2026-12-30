package dk.mathmagicians.archie;

import com.sun.source.tree.VariableTree;
import com.sun.source.util.TreeScanner;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import javax.lang.model.element.Modifier;
import javax.tools.ToolProvider;

/// The test classes of the repository, read as `Sources` reads a folder: every constant one holds,
/// and the markup one types. A test names what the code and the fixtures hold.
final class TestClasses {

    /// the top of the repository, where the build runs a test, and the folder of its tests
    static final Path TOP = Path.of(SettingsFixtures.HERE);

    private static final Path TESTS = TOP.resolve("src/test/java");

    private static final String TEST = "Test" + Sources.JAVA;

    private static final Pattern MARKUP =
            Pattern.compile("<[a-zA-Z/!]|\\\\\"|```|\\{status|\\[\\[");

    static final String AT = "%s %s";

    private TestClasses() {}

    /// The constants the test classes hold, a place each.
    static List<String> constants() {
        List<String> constants = new ArrayList<>();
        Sources.each(
                TESTS,
                ToolProvider.getSystemJavaCompiler(),
                (unit, positions) -> {
                    String file = Sources.file(TOP, unit);
                    if (!file.endsWith(TEST)) {
                        return;
                    }
                    new TreeScanner<Void, Void>() {
                        @Override
                        public Void visitVariable(VariableTree variable, Void none) {
                            Set<Modifier> flags = variable.getModifiers().getFlags();
                            if (flags.contains(Modifier.STATIC) && flags.contains(Modifier.FINAL)) {
                                long at = positions.getStartPosition(unit, variable);
                                long line = unit.getLineMap().getLineNumber(at);
                                constants.add(
                                        AT.formatted(
                                                Sources.PLACE.formatted(file, line),
                                                variable.getName()));
                            }
                            return super.visitVariable(variable, none);
                        }
                    }.scan(unit, null);
                });
        return constants;
    }

    /// The markup the test classes type, a place each.
    static List<String> markup() {
        return Sources.texts(TOP, TESTS).stream()
                .filter(text -> text.file().endsWith(TEST) && MARKUP.matcher(text.typed()).find())
                .map(text -> AT.formatted(text.place(), text.typed()))
                .toList();
    }
}
