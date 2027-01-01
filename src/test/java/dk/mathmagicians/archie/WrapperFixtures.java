package dk.mathmagicians.archie;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFileAttributeView;

/// The wrapper on a machine behind a proxy: a folder stands in for GitHub, and the script of a
/// shell is played up to the jar it starts.
final class WrapperFixtures {

    /// The release of a version as a mirror serves it, under its base address: the path GitHub
    /// serves it under. Typed here, it is what a mirror has to answer.
    static final String RELEASES = "Mathmagicians/solution-architecture-tools/releases/download/v";

    /// The variable of a machine that names its Java, which the two scripts read.
    static final String JAVA = "JAVA_HOME";

    static final byte[] THE_JAR = "the jar of a release".getBytes(StandardCharsets.UTF_8);

    /// The properties as `archie wrapper` writes them, with no line of a repository.
    static final String NOTHING_ADDED = "";

    private static final String VERSION = "0.0.0-mirrored";
    private static final String JAR = "archie-" + VERSION + ".jar";

    /// A Java that runs nothing: the script is played up to the jar it starts.
    private static final String NO_JAVA =
            """
            #!/bin/sh
            exit 0
            """;

    /// What the script said and ended with, and the jar it keeps.
    record Played(int exit, String said, Path jar) {}

    private WrapperFixtures() {}

    private static Path mirror(Path folder) throws IOException {
        return Files.createDirectories(folder.resolve("mirror"));
    }

    /// Puts the jar on the mirror, where the release of its version is.
    static void mirrored(Path folder) throws IOException {
        Path jar = mirror(folder).resolve(RELEASES + VERSION + "/" + JAR);
        Files.createDirectories(jar.getParent());
        Files.write(jar, THE_JAR);
    }

    /// Puts the jar at an address of its own, and gives the line of the properties that names it.
    static String elsewhere(Path folder) throws IOException {
        return "url=" + Files.write(folder.resolve("the.jar"), THE_JAR).toUri() + "\n";
    }

    /// Writes the wrapper into the folder, and its properties for the jar, with the lines a
    /// repository added.
    static void pinned(Path folder, String added) throws IOException {
        Wrapper.run(folder, new PrintStream(OutputStream.nullOutputStream()));
        Files.writeString(
                folder.resolve(Wrapper.PROPERTIES),
                Wrapper.VERSIONED.formatted(VERSION, Sha256.of(THE_JAR)) + added);
    }

    /// Plays the script of a shell on a machine that names the folder `mirror` as its mirror of
    /// GitHub. A machine without a shell has none to play, and runs the script for Windows.
    static Played played(Path folder) throws IOException, InterruptedException {
        Path script = folder.resolve(Wrapper.SCRIPT);
        assumeTrue(Files.getFileAttributeView(script, PosixFileAttributeView.class) != null);
        Path home = folder.resolve("a-java");
        Path java = Files.createDirectories(home.resolve("bin")).resolve("java");
        Files.writeString(java, NO_JAVA);
        Files.setPosixFilePermissions(java, Files.getPosixFilePermissions(script));
        Path jars = folder.resolve("jars");

        ProcessBuilder shell = new ProcessBuilder(script.toString()).redirectErrorStream(true);
        shell.environment().put(Wrapper.MIRROR, mirror(folder).toUri().toString());
        shell.environment().put(Wrapper.JARS, jars.toString());
        shell.environment().put(JAVA, home.toString());
        Process process = shell.start();
        String said = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

        return new Played(process.waitFor(), said, jars.resolve(JAR));
    }
}
