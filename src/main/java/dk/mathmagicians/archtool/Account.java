package dk.mathmagicians.archtool;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermission;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/// What is a person's own and never committed: `.archie`, a name and a value per line, beside
/// `archie.yaml` and in the home folder. A variable of the environment wins over both files, and
/// the file of the folder over the one of the home folder.
public final class Account {

    static final String FILE = ".archie";

    private final Path folder;
    private final Path home;
    private final UnaryOperator<String> environment;

    private static final String TRACKED =
            "%1$s is tracked by git, so what it holds is in the repository: git rm --cached %1$s,"
                    + " a line %2$s in .gitignore, and new tokens";
    private static final String READ_BY_OTHERS =
            "%1$s can be read by others on this machine: chmod 600 %1$s";

    private final Predicate<Path> tracked;

    Account(Path folder, Path home, UnaryOperator<String> environment) {
        this(folder, home, environment, file -> false);
    }

    /// As above, with what says that git tracks a file.
    Account(Path folder, Path home, UnaryOperator<String> environment, Predicate<Path> tracked) {
        this.folder = folder;
        this.home = home;
        this.environment = environment;
        this.tracked = tracked;
    }

    /// The account of the person who runs the tool in the folder.
    public static Account of(Path folder) {
        return new Account(
                folder,
                Path.of(System.getProperty("user.home")),
                System::getenv,
                Account::trackedByGit);
    }

    /// Git lists the file as one it tracks. Without git, or outside a repository, no file is.
    private static boolean trackedByGit(Path file) {
        try {
            Path absolute = file.toAbsolutePath();
            Process git =
                    new ProcessBuilder(
                                    "git",
                                    "ls-files",
                                    "--error-unmatch",
                                    absolute.getFileName().toString())
                            .directory(absolute.getParent().toFile())
                            .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                            .redirectError(ProcessBuilder.Redirect.DISCARD)
                            .start();
            return git.waitFor() == 0;
        } catch (IOException e) {
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /// The value of a name, or the other value where no place gives it one.
    public String valueOr(String name, String other) {
        String variable = environment.apply(name);
        if (variable != null && !variable.isBlank()) {
            return variable.strip();
        }
        for (Path file : List.of(folder.resolve(FILE), home.resolve(FILE))) {
            String value = in(file, name);
            if (value != null) {
                return value;
            }
        }
        return other;
    }

    private String in(Path file, String name) {
        if (!Files.isRegularFile(file)) {
            return null;
        }
        refuseAFileOthersRead(file);
        if (tracked.test(file)) {
            throw new Refused(TRACKED, file, FILE);
        }
        try {
            for (String line : Files.readAllLines(file)) {
                int equals = line.indexOf('=');
                if (!line.startsWith("#")
                        && equals > 0
                        && line.substring(0, equals).strip().equals(name)) {
                    String value = line.substring(equals + 1).strip();
                    return value.isEmpty() ? null : value;
                }
            }
            return null;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// A machine without such permissions, Windows, has nothing to refuse here.
    private static void refuseAFileOthersRead(Path file) {
        PosixFileAttributeView view =
                Files.getFileAttributeView(file, PosixFileAttributeView.class);
        if (view == null) {
            return;
        }
        try {
            Set<PosixFilePermission> permissions = view.readAttributes().permissions();
            if (permissions.contains(PosixFilePermission.GROUP_READ)
                    || permissions.contains(PosixFilePermission.OTHERS_READ)) {
                throw new Refused(READ_BY_OTHERS, file);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
