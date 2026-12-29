package dk.mathmagicians.archie;

import com.sun.source.tree.AnnotationTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.LiteralTree;
import com.sun.source.tree.Tree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.SourcePositions;
import com.sun.source.util.TreeScanner;
import com.sun.source.util.Trees;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.tools.JavaCompiler;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

/// The Java sources of a folder, read as the compiler of the JDK reads them, and held to one home
/// per fact: a text a class types stands in one place, or the file of the two facts of the folder
/// says which facts spell it alike. A text in an annotation is a name or the data of a case, and is
/// left out.
final class Sources {

    /// The file of a folder of sources that names the texts two facts spell alike, a line each: the
    /// text as it is typed, and what the facts are. A line that opens with no quote is a remark.
    static final String TWO_FACTS = "two-facts.txt";

    static final String AGAIN = "is spelled again in %s";
    static final String ONCE = "stands in no two places";
    static final String NO_FACTS = "says no two facts";
    static final String NO_COMPILER =
            "this Java brings no compiler, and "
                    + Archie.NAME
                    + " "
                    + Archie.LINT
                    + " reads the sources with it: a JDK brings one";

    static final String PLACE = "%s:%d";
    static final String JAVA = ".java";
    static final String BLOCK = "\"\"\"";

    /// a text of fewer than three characters is a mark, as a comma, and no fact by itself
    private static final int A_WORD = 3;

    private static final Pattern A_LINE = Pattern.compile("^(\"(?:[^\"\\\\]|\\\\.)*\")\\s*(.*)$");

    private Sources() {}

    /// A text as a class types it, with its quotes, what it says, and where it stands: its file
    /// from the top of the repository, and its line.
    record Text(String typed, String says, String file, long line) {

        String place() {
            return PLACE.formatted(file, line);
        }

        /// A text that says a fact: a word or more, in one line of its class. A number is no word:
        /// two classes that count to the same number say two things.
        boolean saysAFact() {
            return says.length() >= A_WORD
                    && !says.chars().allMatch(Character::isDigit)
                    && !typed.startsWith(BLOCK);
        }
    }

    /// What reads a source: the tree of its class, and where a part of the tree stands.
    interface Reader {
        void read(CompilationUnitTree unit, SourcePositions positions) throws IOException;
    }

    /// What breaks the rule of one home in the sources of the folder, a finding each: a text in
    /// more than one place that the file of the two facts does not name, and a line of that file
    /// whose text stands once, or that says no facts.
    static List<String> findings(Path top, Path folder) {
        return findings(top, folder, ToolProvider.getSystemJavaCompiler());
    }

    static List<String> findings(Path top, Path folder, JavaCompiler compiler) {
        Map<String, List<Text>> places = new LinkedHashMap<>();
        for (Text text : texts(top, folder, compiler)) {
            if (text.saysAFact()) {
                places.computeIfAbsent(text.typed(), typed -> new ArrayList<>()).add(text);
            }
        }
        places.values().removeIf(of -> of.size() < 2);
        Path file = folder.resolve(TWO_FACTS);
        List<Line> twoFacts = twoFacts(file);
        Set<String> named = twoFacts.stream().map(Line::typed).collect(Collectors.toSet());
        List<String> findings = new ArrayList<>();
        places.forEach(
                (typed, of) -> {
                    if (!named.contains(typed)) {
                        Text first = of.getFirst();
                        List<String> again = of.stream().skip(1).map(Text::place).toList();
                        findings.add(
                                Lint.FINDING.formatted(
                                        first.file(),
                                        first.line(),
                                        typed,
                                        AGAIN.formatted(Refused.listed(again))));
                    }
                });
        for (Line line : twoFacts) {
            String fails =
                    !places.containsKey(line.typed())
                            ? ONCE
                            : line.facts().isBlank() ? NO_FACTS : null;
            if (fails != null) {
                findings.add(
                        Lint.FINDING.formatted(
                                Archie.path(top, file), line.number(), line.typed(), fails));
            }
        }
        return findings;
    }

    /// A line of the file of the two facts: its number, the text as it is typed, and the facts.
    private record Line(int number, String typed, String facts) {}

    /// The lines of the file that name a text, or none where the folder has no such file.
    private static List<Line> twoFacts(Path file) {
        if (!Files.isRegularFile(file)) {
            return List.of();
        }
        try {
            List<String> lines = Files.readAllLines(file);
            List<Line> named = new ArrayList<>();
            for (int at = 0; at < lines.size(); at++) {
                Matcher line = A_LINE.matcher(lines.get(at));
                if (line.matches()) {
                    named.add(new Line(at + 1, line.group(1), line.group(2)));
                }
            }
            return named;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// Every text the classes of the folder type, in the order of their files.
    static List<Text> texts(Path top, Path folder) {
        return texts(top, folder, ToolProvider.getSystemJavaCompiler());
    }

    private static List<Text> texts(Path top, Path folder, JavaCompiler compiler) {
        List<Text> texts = new ArrayList<>();
        each(
                folder,
                compiler,
                (unit, positions) -> {
                    String file = file(top, unit);
                    CharSequence source = unit.getSourceFile().getCharContent(true);
                    new TreeScanner<Void, Void>() {
                        @Override
                        public Void visitAnnotation(AnnotationTree annotation, Void none) {
                            return null;
                        }

                        @Override
                        public Void visitLiteral(LiteralTree literal, Void none) {
                            if (literal.getKind() == Tree.Kind.STRING_LITERAL) {
                                int from = (int) positions.getStartPosition(unit, literal);
                                int to = (int) positions.getEndPosition(unit, literal);
                                String typed = source.subSequence(from, to).toString();
                                String says = String.valueOf(literal.getValue());
                                long line = unit.getLineMap().getLineNumber(from);
                                texts.add(new Text(typed, says, file, line));
                            }
                            return null;
                        }
                    }.scan(unit, null);
                });
        return texts;
    }

    /// The file of a source, from the top of the repository.
    static String file(Path top, CompilationUnitTree unit) {
        return Archie.path(top, Path.of(unit.getSourceFile().getName()));
    }

    /// Every source of the folder, parsed and given to the reader, in the order of the files.
    static void each(Path folder, JavaCompiler compiler, Reader reader) {
        if (compiler == null) {
            throw new Refused(NO_COMPILER);
        }
        try (StandardJavaFileManager files =
                compiler.getStandardFileManager(null, null, StandardCharsets.UTF_8)) {
            List<Path> sources = sources(folder);
            if (sources.isEmpty()) {
                return;
            }
            // a source the compiler cannot read is the build's to say, and is read as far as it
            // goes
            JavacTask task =
                    (JavacTask)
                            compiler.getTask(
                                    null,
                                    files,
                                    unread -> {},
                                    null,
                                    null,
                                    files.getJavaFileObjectsFromPaths(sources));
            SourcePositions positions = Trees.instance(task).getSourcePositions();
            for (CompilationUnitTree unit : task.parse()) {
                reader.read(unit, positions);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static List<Path> sources(Path folder) throws IOException {
        try (Stream<Path> files = Files.walk(folder)) {
            return files.filter(file -> file.toString().endsWith(JAVA)).sorted().toList();
        }
    }
}
