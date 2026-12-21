package dk.mathmagicians.archie.atlassian;

import static dk.mathmagicians.archie.atlassian.Trench.GRETA;
import static dk.mathmagicians.archie.atlassian.Trench.GRETAS_ACCOUNT;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/// The people of the cache, as a page names them.
class PeopleTest {

    @TempDir Path folder;

    @Test
    void aPersonOfTheCacheIsNamedAsAPageWritesTheName() throws IOException {
        Path people = Files.writeString(folder.resolve(People.FILE), Trench.people());

        assertEquals(Map.of(GRETA, GRETAS_ACCOUNT), People.of(people));
    }
}
