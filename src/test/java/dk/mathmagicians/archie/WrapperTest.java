package dk.mathmagicians.archie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class WrapperTest {

    @TempDir Path folder;

    private final Printed out = new Printed();

    private String written(String file) throws IOException {
        Wrapper.run(folder, out.stream());
        return Files.readString(folder.resolve(file));
    }

    @Test
    void theWrapperWritesTheScriptItsTwinForWindowsAndTheProperties() {
        Wrapper.run(folder, out.stream());

        assertEquals(
                List.of(Wrapper.SCRIPT, Wrapper.FOR_WINDOWS, Wrapper.PROPERTIES),
                out.text().lines().toList());
        for (String file : List.of(Wrapper.SCRIPT, Wrapper.FOR_WINDOWS, Wrapper.PROPERTIES)) {
            assertTrue(Files.isRegularFile(folder.resolve(file)), file);
        }
    }

    @Test
    void theTwinForWindowsEndsEveryLineAsCmdReadsIt() throws IOException {
        String twin = written(Wrapper.FOR_WINDOWS);

        assertTrue(twin.contains("\r\n"), "no line ends with a carriage return and a line feed");
        assertFalse(twin.replace("\r\n", "").contains("\n"), "a line ends with a line feed only");
    }

    @Test
    void theScriptOfAShellEndsNoLineWithACarriageReturn() throws IOException {
        assertFalse(written(Wrapper.SCRIPT).contains("\r"));
    }

    // the twin is a copy in another language: what the two share is proven here, to see a drift
    @ParameterizedTest
    @ValueSource(
            strings = {
                "https://github.com/Mathmagicians/solution-architecture-tools/releases/download/v",
                "is missing: archie wrapper writes it",
                "names no version",
                "no download of",
                "names no SHA-256, and archie",
                "is not run without: its jar has sha256=",
                "has the SHA-256",
                "ARCHIEW_HOME",
                "JAVA_HOME"
            })
    void theScriptAndItsTwinShareWhatTheyReadAndWhatTheySay(String shared) throws IOException {
        assertTrue(written(Wrapper.SCRIPT).contains(shared), Wrapper.SCRIPT + " has no: " + shared);
        assertTrue(
                written(Wrapper.FOR_WINDOWS).contains(shared),
                Wrapper.FOR_WINDOWS + " has no: " + shared);
    }

    @Test
    void theScriptAndItsTwinKeepTheJarInTheSameFolderOfThePerson() throws IOException {
        assertTrue(written(Wrapper.SCRIPT).contains("$HOME/.cache/archiew"));
        assertTrue(written(Wrapper.FOR_WINDOWS).contains("%USERPROFILE%\\.cache\\archiew"));
    }
}
