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

/// `arch-tool init`: writes the file of settings into the folder of a repository, every setting
/// under a comment that says what it is and where its value is found. It writes no token and asks
/// for none; a person at a terminal is asked how their name is spelled in an approval.
final class Init {

    static final String SETTINGS = "arch-tool.yaml";

    static final String HELP =
            """
            Write arch-tool.yaml, the settings of your site, into this folder. A file that is there
            stays as it is.

            USAGE
              arch-tool init [flags]

            FLAGS
              -h, --help   Show help for a command

            EXAMPLES
              $ arch-tool init
            """;

    private static final String NEXT =
            """
            arch-tool: wrote arch-tool.yaml. Next:
              1. fill in its values, each comment says where a value is found, and commit the file
              2. put your account and its API tokens in .arch-tool, beside it, a name and a value per line
              3. keep .arch-tool yours: chmod 600 .arch-tool, and a line .arch-tool in .gitignore
            """;

    /// What a person at the terminal is asked, before the file is written.
    static final String ASK =
            "How is your name spelled in an approval, as @themathmagician is? Enter for your user"
                    + " of GitHub: ";

    private Init() {}

    /// Prints the name of the file it wrote, and what comes next as a hint. Where the file is there
    /// it writes nothing and gives [ArchTool#REFUSED].
    static int run(Path folder, PrintStream out, PrintStream err) {
        return run(folder, out, err, null);
    }

    /// As above, and with `approver`, the name the person at the terminal gave for an approval, it
    /// writes the name into the person's own `.arch-tool` of the folder, for its owner only. A
    /// `.arch-tool` that is there stays as it is, and the hint names the line to add.
    static int run(Path folder, PrintStream out, PrintStream err, String approver) {
        Path settings = folder.resolve(SETTINGS);
        try (InputStream template = ArchTool.resource(SETTINGS)) {
            Files.copy(template, settings);
        } catch (FileAlreadyExistsException e) {
            err.println(ArchTool.NAME + ": " + SETTINGS + " is there, and stays as it is");
            return ArchTool.REFUSED;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        out.println(SETTINGS);
        err.print(NEXT);
        if (approver != null && !approver.isBlank()) {
            own(folder, Adr.APPROVER + "=" + approver.strip(), err);
        }
        return ArchTool.OK;
    }

    private static void own(Path folder, String line, PrintStream err) {
        Path own = folder.resolve(Account.FILE);
        try {
            Files.writeString(
                    own, line + "\n", StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
            if (Files.getFileAttributeView(own, PosixFileAttributeView.class) != null) {
                Files.setPosixFilePermissions(own, PosixFilePermissions.fromString("rw-------"));
            }
            err.println(ArchTool.NAME + ": wrote your name for an approval into " + Account.FILE);
        } catch (FileAlreadyExistsException e) {
            err.println(
                    ArchTool.NAME
                            + ": "
                            + Account.FILE
                            + " is there, and stays as it is: add the line "
                            + line);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
