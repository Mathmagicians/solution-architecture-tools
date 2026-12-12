package dk.mathmagicians.archtool;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermission;
import java.util.List;
import java.util.Set;
import java.util.function.UnaryOperator;

/// What is a person's own and never committed: `.arch-tool`, a name and a value per line, beside
/// `arch-tool.yaml` and in the home folder. A variable of the environment wins over both files, and
/// the file of the folder over the one of the home folder.
public final class Account {

    static final String FILE = ".arch-tool";

    private final Path folder;
    private final Path home;
    private final UnaryOperator<String> environment;

    Account(Path folder, Path home, UnaryOperator<String> environment) {
        this.folder = folder;
        this.home = home;
        this.environment = environment;
    }

    /// The account of the person who runs the tool in the folder.
    public static Account of(Path folder) {
        return new Account(folder, Path.of(System.getProperty("user.home")), System::getenv);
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

    private static String in(Path file, String name) {
        if (!Files.isRegularFile(file)) {
            return null;
        }
        refuseAFileOthersRead(file);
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
                throw new Refused(
                        file + " can be read by others on this machine: chmod 600 " + file);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
