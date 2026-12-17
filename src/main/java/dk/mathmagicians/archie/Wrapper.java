package dk.mathmagicians.archie;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.yaml.snakeyaml.Yaml;

/// `archie wrapper`: the tool in a repository, without an install. It writes `archiew`, a script
/// that downloads the jar of one version of the tool once and runs it, `archiew.bat`, its twin for
/// Windows, and `archiew.properties`, which names that version. The three are committed, so a
/// checkout runs the tool with `./archiew`.
final class Wrapper {

    static final String HELP =
            """
            Write archiew, archiew.bat, and archiew.properties into this folder, to commit.
            ./archiew runs archie at the version the properties name: it downloads the jar of that
            version once, from the release, checks it against the SHA-256 the properties name, and
            runs it on the Java 25 of the machine. On Windows, archiew.bat does the same in cmd and
            PowerShell. A colleague and a pipeline need no install of archie.

            USAGE
              archie wrapper

            FLAGS
              -h, --help   Show help for a command

            EXAMPLES
              $ archie wrapper
              $ ./archiew confluence status
              > archiew.bat confluence status
            """;

    private static final String SCRIPT = "archiew";
    private static final String FOR_WINDOWS = "archiew.bat";
    private static final String PROPERTIES = "archiew.properties";
    private static final String RUNS = "rwxr-xr-x";
    private static final String VERSIONED =
            """
            # The version of archie ./archiew runs, and the SHA-256 of its jar on the release. Without the SHA-256,
            # ./archiew runs nothing, and says the one of the jar it downloaded. archie wrapper writes this file.
            version=%s
            sha256=%s
            """;

    private Wrapper() {}

    /// Writes the script, its twin for Windows, and their properties into the folder, and prints
    /// the three files.
    static void run(Path folder, PrintStream out) {
        Path script = folder.resolve(SCRIPT);
        try (InputStream brought = Archie.resource(SCRIPT);
                InputStream twin = Archie.resource(FOR_WINDOWS)) {
            Files.write(script, brought.readAllBytes());
            try {
                Files.setPosixFilePermissions(script, PosixFilePermissions.fromString(RUNS));
            } catch (UnsupportedOperationException e) {
                // Windows knows no such right, and runs the twin
            }
            // cmd reads a script whose lines end with a carriage return and a line feed
            Files.writeString(
                    folder.resolve(FOR_WINDOWS),
                    new String(twin.readAllBytes(), StandardCharsets.UTF_8)
                            .replace("\r\n", "\n")
                            .replace("\n", "\r\n"));
            Files.writeString(
                    folder.resolve(PROPERTIES),
                    VERSIONED.formatted(Archie.version(), sha256OfTheJar()));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        out.println(SCRIPT);
        out.println(FOR_WINDOWS);
        out.println(PROPERTIES);
    }

    /// The SHA-256 of the jar the tool runs from, where that is the jar of the release: the one
    /// file that holds the tool and what it stands on. Empty for an install of several jars, whose
    /// jar is not the one `./archiew` downloads.
    private static String sha256OfTheJar() {
        try {
            Path jar = whereIs(Wrapper.class);
            if (!Files.isRegularFile(jar) || !jar.equals(whereIs(Yaml.class))) {
                return "";
            }
            return HexFormat.of()
                    .formatHex(
                            MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(jar)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (URISyntaxException | NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Path whereIs(Class<?> loaded) throws URISyntaxException {
        return Path.of(loaded.getProtectionDomain().getCodeSource().getLocation().toURI());
    }
}
