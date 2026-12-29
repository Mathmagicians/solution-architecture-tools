package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.Gnomes.GRETA;
import static dk.mathmagicians.archie.Gnomes.GRETAS_ACCOUNT;
import static dk.mathmagicians.archie.Gnomes.OLAV;
import static dk.mathmagicians.archie.Gnomes.OLAVS_ACCOUNT;
import static dk.mathmagicians.archie.Gnomes.named;
import static dk.mathmagicians.archie.SettingsFixtures.BURROWS;
import static dk.mathmagicians.archie.SettingsFixtures.DEEP;
import static dk.mathmagicians.archie.SettingsFixtures.PEOPLE;
import static dk.mathmagicians.archie.SettingsFixtures.THE_TRENCH;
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

    /// the two people as a cache names them: an account has a colon in it
    private final String greta = named(GRETA);

    private final String olav = named(OLAV);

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
                        .section(PEOPLE, olav, OLAVS_ACCOUNT, greta, GRETAS_ACCOUNT)
                        .text());

        Map<String, String> people = Cache.of(cache, PEOPLE);

        assertEquals(Map.of(olav, OLAVS_ACCOUNT, greta, GRETAS_ACCOUNT), people);
        assertEquals(List.of(olav, greta), List.copyOf(people.keySet()));
    }

    @Test
    void aFileThatIsNotThereAndASectionItDoesNotHoldAreNothing() throws IOException {
        assertEquals(Map.of(), Cache.of(cache, PEOPLE));

        Files.writeString(cache, settings().section(BURROWS, THE_TRENCH, DEEP).text());

        assertEquals(Map.of(), Cache.of(cache, PEOPLE));
    }

    @Test
    void theFirstEntryWritesTheFileWithItsSection() throws IOException {
        Cache.add(cache, PEOPLE, greta, GRETAS_ACCOUNT);

        assertEquals(
                settings().section(PEOPLE, greta, GRETAS_ACCOUNT).text(), Files.readString(cache));
    }

    @Test
    void anEntryIsAddedToItsSectionAndWhatElseTheFileHoldsStays() throws IOException {
        Files.writeString(
                cache,
                settings()
                        .section(BURROWS, THE_TRENCH, DEEP)
                        .section(PEOPLE, greta, GRETAS_ACCOUNT)
                        .text());

        Cache.add(cache, PEOPLE, olav, OLAVS_ACCOUNT);

        assertEquals(
                settings()
                        .section(BURROWS, THE_TRENCH, DEEP)
                        .section(PEOPLE, greta, GRETAS_ACCOUNT, olav, OLAVS_ACCOUNT)
                        .text(),
                Files.readString(cache));
    }

    @Test
    void aFileThatIsNoYamlIsRefusedByItsName() throws IOException {
        Files.writeString(cache, GRETA);

        Refused refused = assertThrows(Refused.class, () -> Cache.of(cache, PEOPLE));

        String noYaml = Settings.NO_YAML.formatted(cache, "");
        assertTrue(refused.getMessage().startsWith(noYaml), refused.getMessage());
    }
}
