package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.DiagramsFixtures.DRAWINGS;
import static dk.mathmagicians.archie.DiagramsFixtures.DRAWN;
import static dk.mathmagicians.archie.DiagramsFixtures.SVG;
import static dk.mathmagicians.archie.SettingsFixtures.A_FOLDER;
import static dk.mathmagicians.archie.SettingsFixtures.NOWHERE;
import static dk.mathmagicians.archie.SettingsFixtures.settings;
import static dk.mathmagicians.archie.SlidevFixtures.ANOTHER_PLACE;
import static dk.mathmagicians.archie.SlidevFixtures.A_PICTURE;
import static dk.mathmagicians.archie.SlidevFixtures.DECK;
import static dk.mathmagicians.archie.SlidevFixtures.DOCKERFILE;
import static dk.mathmagicians.archie.SlidevFixtures.DRAWN_AT;
import static dk.mathmagicians.archie.SlidevFixtures.FROM_SCRATCH;
import static dk.mathmagicians.archie.SlidevFixtures.NO_FOLDER;
import static dk.mathmagicians.archie.SlidevFixtures.PICTURES;
import static dk.mathmagicians.archie.SlidevFixtures.deck;
import static dk.mathmagicians.archie.SlidevFixtures.ofTheDecks;
import static dk.mathmagicians.archie.SlidevFixtures.placeOf;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/// `archie slidev`, what a deck gets beside its decks: the folders, each at its place in the folder
/// of the decks, read from the settings and from that folder. Docker is not asked.
class SlidevMountsTest {

    @TempDir Path folder;

    @BeforeEach
    void aRepositoryWithADeckItsDockerfileAndThePackagesOfTheMachine() throws IOException {
        Files.createDirectories(folder.resolve(ofTheDecks(Slidev.PACKAGES)));
        Files.writeString(folder.resolve(deck(DECK.name())), DECK.text());
        Files.writeString(folder.resolve(DOCKERFILE), FROM_SCRATCH);
    }

    private void aDrawingIsDrawn() throws IOException {
        Files.createDirectories(folder.resolve(DRAWINGS));
        Files.writeString(folder.resolve(DRAWN), SVG);
    }

    /// What a deck gets where the settings are the tool's.
    private Map<String, Path> beside() {
        return Slidev.beside(folder, Settings.ofOrDefaults(folder));
    }

    /// What a deck gets where the setting names the folder at the place.
    private Map<String, Path> besideWith(String place, String named) throws IOException {
        return Slidev.beside(
                folder,
                settings().section(Slidev.SECTION).entries(Slidev.MOUNTS, place, named).in(folder));
    }

    /// The Dockerfile, which every deck here gets whole, and a folder of the repository at a place.
    private Map<String, Path> theDockerfileAnd(String place, String given) {
        Map<String, Path> gets = new HashMap<>(theDockerfile());
        gets.put(place, folder.resolve(given));
        return gets;
    }

    private Map<String, Path> theDockerfile() {
        return Map.of(placeOf(DOCKERFILE), folder.resolve(DOCKERFILE));
    }

    @Test
    void withoutTheSettingADeckGetsWhatIsBesideItsDecksAndTheDrawings() throws IOException {
        aDrawingIsDrawn();

        assertEquals(theDockerfileAnd(DRAWN_AT, DRAWINGS), beside());
    }

    @Test
    void aFolderOfTheDecksAMountLandsInIsGivenByWhatItHolds() throws IOException {
        aDrawingIsDrawn();
        Files.createDirectories(folder.resolve(ofTheDecks(PICTURES)));
        Files.writeString(folder.resolve(ofTheDecks(A_PICTURE)), SVG);

        Map<String, Path> gets = theDockerfileAnd(DRAWN_AT, DRAWINGS);
        gets.put(PICTURES, folder.resolve(ofTheDecks(PICTURES)));
        assertEquals(gets, beside());
    }

    @Test
    void aFolderOfTheDecksAtThePlaceOfAMountGivesWayToIt() throws IOException {
        aDrawingIsDrawn();
        Files.createDirectories(folder.resolve(ofTheDecks(DRAWN_AT)));

        assertEquals(theDockerfileAnd(DRAWN_AT, DRAWINGS), beside());
    }

    @Test
    void aDeckGetsTheFoldersTheSettingNamesAndNoOther() throws IOException {
        aDrawingIsDrawn();
        Files.createDirectories(folder.resolve(A_FOLDER));

        assertEquals(
                theDockerfileAnd(ANOTHER_PLACE, A_FOLDER), besideWith(ANOTHER_PLACE, A_FOLDER));
    }

    @Test
    void theSettingThatNamesNoFolderGivesADeckNone() throws IOException {
        aDrawingIsDrawn();

        assertEquals(
                theDockerfile(),
                Slidev.beside(folder, settings().with(Slidev.MOUNTS, NO_FOLDER).in(folder)));
    }

    @Test
    void theDrawingsAreNotGivenBeforeOneIsDrawn() {
        assertEquals(theDockerfile(), beside());
    }

    @Test
    void aFolderTheSettingNamesThatIsNotThereIsNotGiven() throws IOException {
        assertEquals(theDockerfile(), besideWith(ANOTHER_PLACE, NOWHERE));
    }
}
