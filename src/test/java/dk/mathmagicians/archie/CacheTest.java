package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.SettingsFixtures.settings;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/// The cache of the tool: a section is read by its name, and an entry is added to it.
class CacheTest {

    /// two sections of a cache, and what each holds: an id with a colon in it, as an account has
    private static final String PEOPLE = "people";

    private static final String BURROWS = "burrows";
    private static final String GRETA = "Greta.Gnome";
    private static final String GRETAS = "77:greta";
    private static final String OLAV = "Olav.Underhill";
    private static final String OLAVS = "88:olav";
    private static final String THE_TRENCH = "trench";
    private static final String DEEP = "deep";

    @TempDir Path folder;

    private Path cache;

    @BeforeEach
    void theCache() {
        cache = folder.resolve(Cache.FILE);
    }

    @Test
    void aSectionIsReadEachValueUnderItsNameInTheOrderOfTheFile() throws IOException {
        Files.writeString(
                cache,
                settings()
                        .section(BURROWS, THE_TRENCH, DEEP)
                        .section(PEOPLE, OLAV, OLAVS, GRETA, GRETAS)
                        .text());

        Map<String, String> people = Cache.of(cache, PEOPLE);

        assertEquals(Map.of(OLAV, OLAVS, GRETA, GRETAS), people);
        assertEquals(List.of(OLAV, GRETA), List.copyOf(people.keySet()));
    }

    @Test
    void aFileThatIsNotThereAndASectionItDoesNotHoldAreNothing() throws IOException {
        assertEquals(Map.of(), Cache.of(cache, PEOPLE));

        Files.writeString(cache, settings().section(BURROWS, THE_TRENCH, DEEP).text());

        assertEquals(Map.of(), Cache.of(cache, PEOPLE));
    }

    @Test
    void theFirstEntryWritesTheFileWithItsSection() throws IOException {
        Cache.add(cache, PEOPLE, GRETA, GRETAS);

        assertEquals(settings().section(PEOPLE, GRETA, GRETAS).text(), Files.readString(cache));
    }

    @Test
    void anEntryIsAddedToItsSectionAndWhatElseTheFileHoldsStays() throws IOException {
        Files.writeString(
                cache,
                settings()
                        .section(BURROWS, THE_TRENCH, DEEP)
                        .section(PEOPLE, GRETA, GRETAS)
                        .text());

        Cache.add(cache, PEOPLE, OLAV, OLAVS);

        assertEquals(
                settings()
                        .section(BURROWS, THE_TRENCH, DEEP)
                        .section(PEOPLE, GRETA, GRETAS, OLAV, OLAVS)
                        .text(),
                Files.readString(cache));
    }

    @Test
    void aFileThatIsNoYamlIsRefusedByItsName() throws IOException {
        Files.writeString(cache, "@" + GRETA);

        Refused refused = assertThrows(Refused.class, () -> Cache.of(cache, PEOPLE));

        String noYaml = Settings.NO_YAML.formatted(cache, "");
        assertTrue(refused.getMessage().startsWith(noYaml), refused.getMessage());
    }
}
