package dk.mathmagicians.archtool;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermissions;

/// `archie init`: writes the file of settings into the folder of a repository, every setting under
/// a comment that says what it is and where its value is found. It writes no token and asks for
/// none; a person at a terminal is asked how their name is spelled in an approval.
final class Init {

    static final String SETTINGS = "archie.yaml";

    static final String HELP =
            """
            Write archie.yaml, the settings of your site, into this folder. A file that is there
            stays as it is.

            USAGE
              archie init [flags]

            FLAGS
              -h, --help   Show help for a command

            EXAMPLES
              $ archie init
            """;

    private static final String NEXT =
            """
            archie: wrote archie.yaml. Next:
              1. fill in its values, each comment says where a value is found, and commit the file
              2. put your account and its API tokens in .archie, beside it, a name and a value per line
              3. keep .archie yours: chmod 600 .archie, and a line .archie in .gitignore
            """;

    /// What a person at the terminal is asked, before the file is written.
    static final String ASK =
            "How is your name spelled in an approval, as @themathmagician is? Enter for your user"
                    + " of GitHub: ";

    private static final String WROTE_NAME = "wrote your name for an approval into %s";
    private static final String ADD_THE_LINE = Refused.IS_THERE + ": add the line %s";
    private static final String LINE = "%s=%s";

    /// the file is its owner's, to read and to write
    private static final String OWNERS = "rw-------";

    private Init() {}

    /// Prints the name of the file it wrote, and what comes next as a hint. Where the file is there
    /// it writes nothing and gives [ArchTool#REFUSED].
    static int run(Path folder, PrintStream out, PrintStream err) {
        return run(folder, out, err, null);
    }

    /// As above, and with `approver`, the name the person at the terminal gave for an approval, it
    /// writes the name into the person's own `.archie` of the folder, for its owner only. A
    /// `.archie` that is there stays as it is, and the hint names the line to add.
    static int run(Path folder, PrintStream out, PrintStream err, String approver) {
        Path settings = folder.resolve(SETTINGS);
        boolean wrote = true;
        try (InputStream template = ArchTool.resource(SETTINGS)) {
            Files.copy(template, settings);
            out.println(SETTINGS);
            err.print(NEXT);
        } catch (FileAlreadyExistsException e) {
            err.println(ArchTool.said(Refused.IS_THERE.formatted(SETTINGS)));
            wrote = false;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        // a colleague of a repository that has its settings still gets the file of their own
        if (approver != null
                && !approver.isBlank()
                && own(folder, LINE.formatted(Adr.APPROVER, approver.strip()), err)) {
            out.println(Account.FILE);
            wrote = true;
        }
        return wrote ? ArchTool.OK : ArchTool.REFUSED;
    }

    /// Says whether it wrote the file.
    private static boolean own(Path folder, String line, PrintStream err) {
        Path own = folder.resolve(Account.FILE);
        try {
            Files.writeString(
                    own, line + "\n", StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
            if (Files.getFileAttributeView(own, PosixFileAttributeView.class) != null) {
                Files.setPosixFilePermissions(own, PosixFilePermissions.fromString(OWNERS));
            }
            err.println(ArchTool.said(WROTE_NAME.formatted(Account.FILE)));
            return true;
        } catch (FileAlreadyExistsException e) {
            err.println(ArchTool.said(ADD_THE_LINE.formatted(Account.FILE, line)));
            return false;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
