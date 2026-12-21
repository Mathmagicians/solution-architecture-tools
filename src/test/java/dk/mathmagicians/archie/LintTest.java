package dk.mathmagicians.archie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dk.mathmagicians.archie.atlassian.Confluence;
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
    private static final String NO_PEOPLE = "pages/people.yaml";

    @TempDir Path folder;

    private final Printed out = new Printed();
    private final Printed err = new Printed();

    private int lint(String settings) throws IOException {
        Files.writeString(folder.resolve(SETTINGS), settings);
        return tool().run("lint");
    }

    private Archie tool() {
        return new Archie(out.stream(), err.stream(), false, folder, AccountTest.of(folder));
    }

    @Test
    void theSettingsAsInitWritesThemHaveNoFinding() {
        Archie tool = tool();
        tool.run("init");
        out.reset();
        err.reset();

        assertEquals(OK, tool.run("lint"), err.text());
        assertEquals("", out.text() + err.text());
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "atlassian-host: https://trench.example\n",
                "confluence:\n  enabled: true\n  root-page: 1\n  default-status: Draft\n"
                        + "  jira-server: a\n  drawio-macro: b\n  mirrored-files: .\n",
                "adr:\n  records: docs/adr\n  draft: Sketch\n  in-review: Asked\n  decided: Done\n",
                "slidev:\n  enabled: true\n  decks: docs/slides\n  port: 4000\n  site: build/site\n"
                        + "  base: /\n  exports: out\n",
                "diagrams:\n  enabled: true\n  sources: docs/diagrams\n  drawings: out\n"
                        + "  port: 4747\n  image: kroki\n  mermaid-image: mermaid\n",
                "jira:\n  enabled: false\n  project: TRENCH\n",
                "brief:\n  enabled: true\n  program: claude\n  size: m\n  detail: 3\n"
            })
    void aSettingTheTemplateOrTheDefaultsNameIsKnown(String settings) throws IOException {
        assertEquals(OK, lint(settings), err.text());
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "confluence.pages",
                "confluence.people",
                "confluence.mirrored-files",
                "jira.issues",
                "adr.template",
                "slidev.dockerfile",
                "brief.ai-prompt"
            })
    void eachSettingThatNamesAFolderOrAFileIsAFindingWhereItIsNotThere(String setting)
            throws IOException {
        String[] named = setting.split("\\.");

        assertEquals(REFUSED, lint(named[0] + ":\n  " + named[1] + ": nowhere\n"));

        assertEquals("archie.yaml:2: " + setting + ": nowhere is not there\n", err.portable());
    }

    @Test
    void theNamesOfTheFoldersOfTheRecordsAreTheRepositorysOwnAndNoFinding() throws IOException {
        assertEquals(
                OK,
                lint("adr:\n  records:\n    burrow: docs/adr\n    guild: guild/adr\n"),
                err.text());
    }

    @Test
    void theNamesOfTheSetsOfPagesAreTheRepositorysOwnAndNoFinding() throws IOException {
        String guild = "guild";
        SettingsFixtures sets =
                SettingsFixtures.settings()
                        .section(Confluence.COMMAND)
                        .set(
                                Confluence.PAGES,
                                guild,
                                Settings.FOLDER,
                                guild,
                                Confluence.ROOT_PAGE,
                                "500");

        assertEquals(OK, lint(sets.text()), err.text());
    }

    @Test
    void theNamesOfTheSizesOfAnImageAreTheRepositorysOwnAndNoFinding() throws IOException {
        assertEquals(OK, lint("confluence:\n  sizes:\n    sm: 32\n    thumb: 24\n"), err.text());
    }

    @Test
    void theRecordsHaveNoLineThatTurnsThemOff() throws IOException {
        assertEquals(REFUSED, lint("adr:\n  enabled: false\n"));

        assertEquals("archie.yaml:2: adr.enabled: is no setting of archie\n", err.portable());
    }

    @Test
    void aSettingTheToolDoesNotKnowIsAFindingWithItsLine() throws IOException {
        assertEquals(
                REFUSED,
                lint("atlassian-host: https://trench.example\nconfluence:\n  pagez: pages\n"));

        assertEquals("archie.yaml:3: confluence.pagez: is no setting of archie\n", err.portable());
    }

    @Test
    void aFolderOrAFileASettingNamesThatIsNotThereIsAFinding() throws IOException {
        Files.createDirectories(folder.resolve("pages"));

        assertEquals(
                REFUSED,
                lint(
                        "confluence:\n  pages: pages\n  people: %s\njira:\n  issues: issues\n"
                                .formatted(NO_PEOPLE)));

        assertEquals(
                "archie.yaml:3: confluence.people: %s is not there\n".formatted(NO_PEOPLE)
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
        int code = tool().run("lint");

        assertEquals(REFUSED, code);
        assertTrue(err.text().contains(SETTINGS), err.text());
    }
}
