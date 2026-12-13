package dk.mathmagicians.archtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LintTest {

    private static final String SETTINGS = "archie.yaml";
    private static final int OK = 0;
    private static final int REFUSED = 1;

    @TempDir Path folder;

    private final Printed out = new Printed();
    private final Printed err = new Printed();

    private int lint(String settings) throws IOException {
        Files.writeString(folder.resolve(SETTINGS), settings);
        return new ArchTool(out.stream(), err.stream(), false, folder).run("lint");
    }

    @Test
    void theSettingsAsInitWritesThemHaveNoFinding() {
        ArchTool tool = new ArchTool(out.stream(), err.stream(), false, folder);
        tool.run("init");
        out.reset();
        err.reset();

        assertEquals(OK, tool.run("lint"), err.text());
        assertEquals("", out.text() + err.text());
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "confluence:\n  mirrored-files: .\n",
                "adr:\n  records: docs/adr\n  draft: Sketch\n",
                "slidev:\n  port: 4000\n  site: build/site\n  base: /\n  exports: out\n",
                "jira:\n  project: TRENCH\n"
            })
    void aSettingTheTemplateOrTheDefaultsNameIsKnown(String settings) throws IOException {
        assertEquals(OK, lint(settings), err.text());
    }

    @Test
    void aSettingTheToolDoesNotKnowIsAFindingWithItsLine() throws IOException {
        assertEquals(REFUSED, lint("host: https://trench.example\nconfluence:\n  pagez: pages\n"));

        assertEquals("archie.yaml:3: confluence.pagez: is no setting of archie\n", err.portable());
    }

    @Test
    void aFolderOrAFileASettingNamesThatIsNotThereIsAFinding() throws IOException {
        Files.createDirectories(folder.resolve("pages"));

        assertEquals(
                REFUSED,
                lint(
                        "confluence:\n  pages: pages\n  people: pages/people.tsv\njira:\n  issues: issues\n"));

        assertEquals(
                "archie.yaml:3: confluence.people: pages/people.tsv is not there\n"
                        + "archie.yaml:5: jira.issues: issues is not there\n",
                err.portable());
    }

    @Test
    void everyFindingIsPrintedInOneRun() throws IOException {
        assertEquals(
                REFUSED, lint("hots: x\nslidev:\n  dockerfile: nowhere/Dockerfile\n  prot: 1\n"));

        assertEquals(3, err.text().lines().count(), err.text());
    }

    @Test
    void withoutTheFileOfSettingsTheRefusalNamesIt() {
        int code = new ArchTool(out.stream(), err.stream(), false, folder).run("lint");

        assertEquals(REFUSED, code);
        assertTrue(err.text().contains(SETTINGS), err.text());
    }
}
