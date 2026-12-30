package dk.mathmagicians.archie;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/// What is a person's own and never committed: `.archie`, a name and a value per line, beside
/// `archie.yaml` and in the home folder. A variable of the environment wins over both files, and
/// the file of the folder over the one of the home folder.
public final class Account {

    static final String FILE = ".archie";

    static final String ENVIRONMENT = "the environment";

    static final String OF_THE_HOME_FOLDER = "~/" + FILE;

    /// the file is its owner's, to read and to write
    static final String OWNERS = "rw-------";

    /// A line of the file: a name and its value, with what stands between them, and what opens a
    /// line that is a comment.
    private static final String IS = "=";

    static final String LINE = "%s" + IS + "%s";
    private static final String COMMENT = "#";

    private final Path folder;
    private final Path home;
    private final UnaryOperator<String> environment;

    static final String TRACKED =
            "%1$s is tracked by git, so what it holds is in the repository: git rm --cached %1$s,"
                    + " a line %2$s in .gitignore, and new tokens";
    static final String READ_BY_OTHERS =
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
                                    Archie.GIT,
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

    private record Found(String value, String place) {}

    /// The value of a name, or the other value where no place gives it one.
    public String valueOr(String name, String other) {
        Found found = found(name);
        return found != null ? found.value() : other;
    }

    /// null where no place gives the name a value.
    public String placeOf(String name) {
        Found found = found(name);
        return found != null ? found.place() : null;
    }

    private Found found(String name) {
        String variable = environment.apply(name);
        if (variable != null && !variable.isBlank()) {
            return new Found(variable.strip(), ENVIRONMENT);
        }
        String ofTheFolder = in(folder.resolve(FILE), name);
        if (ofTheFolder != null) {
            return new Found(ofTheFolder, FILE);
        }
        String ofTheHomeFolder = in(home.resolve(FILE), name);
        return ofTheHomeFolder != null ? new Found(ofTheHomeFolder, OF_THE_HOME_FOLDER) : null;
    }

    private Path file(boolean ofTheHomeFolder) {
        return (ofTheHomeFolder ? home : folder).resolve(FILE);
    }

    /// Answers whether the file changed. A file that is not there is written for its owner only.
    boolean put(boolean ofTheHomeFolder, String name, String value) {
        Path file = file(ofTheHomeFolder);
        String line = LINE.formatted(name, value);
        try {
            if (!Files.isRegularFile(file)) {
                Files.createDirectories(file.toAbsolutePath().getParent());
                Files.writeString(file, line + "\n", StandardOpenOption.CREATE_NEW);
                if (Files.getFileAttributeView(file, PosixFileAttributeView.class) != null) {
                    Files.setPosixFilePermissions(file, PosixFilePermissions.fromString(OWNERS));
                }
                return true;
            }
            if (value.equals(in(file, name))) {
                return false;
            }
            List<String> lines = new ArrayList<>(Files.readAllLines(file));
            int at = 0;
            while (at < lines.size() && !names(lines.get(at), name)) {
                at++;
            }
            if (at < lines.size()) {
                lines.set(at, line);
            } else {
                lines.add(line);
            }
            Files.writeString(file, String.join("\n", lines) + "\n");
            return true;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// Answers whether the line was there. A file left without a line is deleted.
    boolean forget(boolean ofTheHomeFolder, String name) {
        Path file = file(ofTheHomeFolder);
        if (in(file, name) == null) {
            return false;
        }
        try {
            List<String> kept =
                    Files.readAllLines(file).stream().filter(line -> !names(line, name)).toList();
            if (kept.stream().allMatch(String::isBlank)) {
                Files.delete(file);
            } else {
                Files.writeString(file, String.join("\n", kept) + "\n");
            }
            return true;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static boolean names(String line, String name) {
        int equals = line.indexOf(IS);
        return !line.startsWith(COMMENT)
                && equals > 0
                && line.substring(0, equals).strip().equals(name);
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
                if (names(line, name)) {
                    String value = line.substring(line.indexOf(IS) + IS.length()).strip();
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
