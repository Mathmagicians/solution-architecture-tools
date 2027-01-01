package dk.mathmagicians.archie;

import static dk.mathmagicians.archie.AdrFixtures.typed;
import static dk.mathmagicians.archie.CommandFixtures.lines;
import static dk.mathmagicians.archie.SettingsFixtures.A_PORT;
import static dk.mathmagicians.archie.SettingsFixtures.NOWHERE;
import static dk.mathmagicians.archie.SettingsFixtures.settings;
import static dk.mathmagicians.archie.SlidevFixtures.ANOTHER_PORT;
import static dk.mathmagicians.archie.SlidevFixtures.A_MIRROR;
import static dk.mathmagicians.archie.SlidevFixtures.BASE;
import static dk.mathmagicians.archie.SlidevFixtures.BUILDS;
import static dk.mathmagicians.archie.SlidevFixtures.DECK;
import static dk.mathmagicians.archie.SlidevFixtures.DECKS;
import static dk.mathmagicians.archie.SlidevFixtures.DECKS_UP;
import static dk.mathmagicians.archie.SlidevFixtures.DOCKERFILE;
import static dk.mathmagicians.archie.SlidevFixtures.FROM_SCRATCH;
import static dk.mathmagicians.archie.SlidevFixtures.GUIDE;
import static dk.mathmagicians.archie.SlidevFixtures.IMAGE_BUILT;
import static dk.mathmagicians.archie.SlidevFixtures.IMAGE_BUILT_FOR_NOBODY;
import static dk.mathmagicians.archie.SlidevFixtures.PORT;
import static dk.mathmagicians.archie.SlidevFixtures.ROOT;
import static dk.mathmagicians.archie.SlidevFixtures.RUNS;
import static dk.mathmagicians.archie.SlidevFixtures.SITE;
import static dk.mathmagicians.archie.SlidevFixtures.STALE;
import static dk.mathmagicians.archie.SlidevFixtures.THE_OWNER;
import static dk.mathmagicians.archie.SlidevFixtures.THE_RECORD;
import static dk.mathmagicians.archie.SlidevFixtures.THE_REPOSITORY;
import static dk.mathmagicians.archie.SlidevFixtures.THE_USER_GUIDE;
import static dk.mathmagicians.archie.SlidevFixtures.TITLED_IN_ITS_FIRST_LINES;
import static dk.mathmagicians.archie.SlidevFixtures.TOOL;
import static dk.mathmagicians.archie.SlidevFixtures.WITH_ITS_NUGGET;
import static dk.mathmagicians.archie.SlidevFixtures.WRITTEN;
import static dk.mathmagicians.archie.SlidevFixtures.address;
import static dk.mathmagicians.archie.SlidevFixtures.containers;
import static dk.mathmagicians.archie.SlidevFixtures.deck;
import static dk.mathmagicians.archie.SlidevFixtures.exportedAsPdf;
import static dk.mathmagicians.archie.SlidevFixtures.exportedAsPowerPoint;
import static dk.mathmagicians.archie.SlidevFixtures.imageBuiltFrom;
import static dk.mathmagicians.archie.SlidevFixtures.landsAt;
import static dk.mathmagicians.archie.SlidevFixtures.listed;
import static dk.mathmagicians.archie.SlidevFixtures.pdf;
import static dk.mathmagicians.archie.SlidevFixtures.placeOf;
import static dk.mathmagicians.archie.SlidevFixtures.played;
import static dk.mathmagicians.archie.SlidevFixtures.powerPoint;
import static dk.mathmagicians.archie.SlidevFixtures.servedUnder;
import static dk.mathmagicians.archie.SlidevFixtures.site;
import static dk.mathmagicians.archie.SlidevFixtures.siteBuilt;
import static dk.mathmagicians.archie.SlidevFixtures.stops;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/// `archie slidev`, with Docker faked: the deck Slidev gets, and the commands Docker is given.
class SlidevTest {

    @TempDir Path folder;

    private final Printed out = new Printed();
    private final List<String> commands = new ArrayList<>();

    /// what the person names in their environment
    private final Map<String, String> named = new HashMap<>();

    /// what `docker ps` answers: the containers that are up
    private String up = "";

    @BeforeEach
    void aRepositoryWithTwoDecksARecordAndItsOwnDockerfile() throws IOException {
        settings().with(Slidev.DOCKERFILE, DOCKERFILE).in(folder);
        Files.createDirectories(folder.resolve(DECKS));
        Files.writeString(folder.resolve(DOCKERFILE), FROM_SCRATCH);
        Files.writeString(folder.resolve(deck(DECK.name())), DECK.text());
        Files.writeString(folder.resolve(deck(GUIDE.name())), GUIDE.text());
        Files.writeString(folder.resolve(Burrow.RECORD), THE_RECORD);
    }

    /// The settings with the Dockerfile of the repository, and the port it names.
    private void thePortIs(String port) throws IOException {
        settings()
                .section(Slidev.SECTION, Slidev.DOCKERFILE, DOCKERFILE, Slidev.PORT, port)
                .in(folder);
    }

    /// whom the folders of the machine belong to: nobody, on a machine whose folders have no owner
    private Optional<String> owner = Optional.of(THE_OWNER);

    /// The machine, with Docker faked: a command ends 0, and a folder belongs to the owner.
    private final Slidev.Docker machine =
            new Slidev.Docker() {
                @Override
                public Answer run(List<String> command) {
                    return docker(command);
                }

                @Override
                public Optional<String> owner(Path folder) {
                    return owner;
                }
            };

    private Slidev.Docker.Answer docker(List<String> command) {
        commands.add(
                typed(command)
                        .replace(folder.toAbsolutePath().toString(), THE_REPOSITORY)
                        .replace('\\', '/'));
        return new Slidev.Docker.Answer(0, command.get(1).equals(Slidev.PS) ? up : "");
    }

    /// The person who plays the decks, with no file of their own: what they name is `named`.
    private Account account() {
        return new Account(folder, AccountTest.home(folder), named::get);
    }

    private void run(String base, String... words) {
        Slidev.run(folder, account(), out.stream(), machine, base, List.of(words));
    }

    private String printed() {
        return out.portable();
    }

    @Test
    void buildWritesTheDeckWithItsNuggetsInPlaceAndLeavesTheSourceAsItIs() throws IOException {
        run(BASE, Slidev.BUILD, DECK.name());

        assertEquals(WITH_ITS_NUGGET, Files.readString(folder.resolve(WRITTEN)));
        assertEquals(DECK.text(), Files.readString(folder.resolve(deck(DECK.name()))));
    }

    @Test
    void buildBuildsTheImageOfTheDockerfileThenTheDeckAsASiteUnderTheBaseAndItsName() {
        run(BASE, Slidev.BUILD, DECK.name());

        assertEquals(List.of(IMAGE_BUILT, siteBuilt(BASE, DECK.name())), commands);
        assertEquals(lines(site(DECK.name())), printed());
    }

    @Test
    void theImageTakesItsBaseFromTheMirrorThePersonNamesForTheRegistryOfMicrosoft() {
        named.put(Slidev.MIRROR, A_MIRROR);

        run(BASE, Slidev.BUILD, DECK.name());

        assertEquals(imageBuiltFrom(A_MIRROR), commands.get(0));
    }

    @Test
    void onAMachineWhoseFoldersHaveNoOwnerTheImageIsBuiltAsItsDockerfileSays() {
        owner = Optional.empty();

        run(BASE, Slidev.BUILD, DECK.name());

        assertEquals(IMAGE_BUILT_FOR_NOBODY, commands.get(0));
    }

    @Test
    void buildMakesTheFolderOfTheSiteSoDockerMakesNoneAsRoot() {
        run(BASE, Slidev.BUILD, DECK.name());

        assertTrue(Files.isDirectory(folder.resolve(SITE)));
    }

    @Test
    void thePlaceAMountLandsAtIsMadeAsWhatIsMountedThereSoDockerMakesNoneAsRoot() {
        run(BASE, Slidev.BUILD, DECK.name());

        assertTrue(Files.isDirectory(folder.resolve(landsAt(Slidev.PACKAGES))));
        assertTrue(Files.isRegularFile(folder.resolve(landsAt(placeOf(DOCKERFILE)))));
    }

    @Test
    void buildWithoutADeckBuildsEveryDeckAndWithoutABaseUnderTheRootOfAHost() {
        run(null, Slidev.BUILD);

        assertEquals(lines(site(GUIDE.name()), site(DECK.name())), printed());
        assertTrue(commands.get(1).endsWith(servedUnder(ROOT, GUIDE.name())), commands.get(1));
    }

    @Test
    void aBaseIsServedWithASlashAtBothEnds() {
        run(TOOL, Slidev.BUILD, DECK.name());

        assertTrue(commands.get(1).endsWith(servedUnder(BASE, DECK.name())), commands.get(1));
    }

    @Test
    void upStartsTheDeckOnItsPortAndPrintsItsAddress() {
        run(null, Archie.UP, DECK.name());

        assertEquals(List.of(IMAGE_BUILT, DECKS_UP, played(DECK.name(), PORT)), commands);
        assertEquals(lines(address(DECK.name(), PORT)), printed());
    }

    @Test
    void theSettingNamesTheOnePortEveryDeckPlaysOn() throws IOException {
        thePortIs(A_PORT);

        run(null, Archie.UP, DECK.name());

        assertEquals(played(DECK.name(), ANOTHER_PORT), commands.get(commands.size() - 1));
        assertEquals(lines(address(DECK.name(), ANOTHER_PORT)), printed());

        out.reset();
        up = containers(GUIDE.name());
        run(null, Archie.CHECK);
        assertEquals(lines(address(GUIDE.name(), ANOTHER_PORT)), printed());
    }

    @Test
    void upStopsTheDeckThatPlaysBeforeItStartsAnother() {
        up = containers(GUIDE.name());

        run(null, Archie.UP, DECK.name());

        int stopped = commands.indexOf(stops(GUIDE.name()));
        assertTrue(stopped >= 0, commands.toString());
        assertEquals(played(DECK.name(), PORT), commands.get(stopped + 1), commands.toString());
    }

    @Test
    void upWithoutADeckPlaysTheDeckThatWasChangedLast() throws IOException {
        Files.setLastModifiedTime(folder.resolve(deck(DECK.name())), FileTime.fromMillis(1_000));
        Files.setLastModifiedTime(folder.resolve(deck(GUIDE.name())), FileTime.fromMillis(2_000));

        run(null, Archie.UP);

        assertEquals(lines(address(GUIDE.name(), PORT)), printed());
    }

    static List<String> noPorts() {
        return SlidevFixtures.NO_PORTS;
    }

    @ParameterizedTest
    @MethodSource("noPorts")
    void aPortThatIsNoneIsRefusedWithTheNameOfTheSetting(String port) throws IOException {
        thePortIs(port);

        Refused refused = assertThrows(Refused.class, () -> run(null, Archie.CHECK));

        assertEquals(
                Slidev.NO_PORT.formatted(Init.SETTINGS, Slidev.PORT, port), refused.getMessage());
    }

    @Test
    void upOfADeckThatIsUpWritesItAgainAndStartsNoSecondOne() throws IOException {
        up = containers(DECK.name());
        Files.createDirectories(folder.resolve(WRITTEN).getParent());
        Files.writeString(folder.resolve(WRITTEN), STALE);

        run(null, Archie.UP, DECK.name());

        assertFalse(commands.stream().anyMatch(command -> command.startsWith(RUNS)));
        assertEquals(WITH_ITS_NUGGET, Files.readString(folder.resolve(WRITTEN)));
        assertEquals(lines(address(DECK.name(), PORT)), printed());
    }

    @Test
    void checkPrintsALinePerDeckThatIsUpOrThatNoneIsAndIsNeverRed() {
        run(null, Archie.CHECK);
        assertEquals(lines(Slidev.NONE_UP), printed());

        out.reset();
        up = containers(GUIDE.name(), DECK.name());
        run(null, Archie.CHECK);
        assertEquals(lines(address(GUIDE.name(), PORT), address(DECK.name(), PORT)), printed());
    }

    @Test
    void listPrintsTheDecksByNameALineEachWithItsTitleAndAsksDockerNothing() throws IOException {
        Files.writeString(folder.resolve(deck(GUIDE.name())), TITLED_IN_ITS_FIRST_LINES);

        run(null, Slidev.LIST);

        assertEquals(
                lines(listed(GUIDE.name(), THE_USER_GUIDE), listed(DECK.name(), DECK.title())),
                printed());
        assertEquals(List.of(), commands);
    }

    @Test
    void listInAFolderWithoutDecksSaysSoAndIsNotRed() throws IOException {
        Files.delete(folder.resolve(deck(DECK.name())));
        Files.delete(folder.resolve(deck(GUIDE.name())));

        run(null, Slidev.LIST);

        assertEquals(lines(Slidev.NO_DECKS.formatted(DECKS)), printed());
    }

    @Test
    void upWithoutADeckInAFolderWithoutDecksSaysSoAndIsNotRed() throws IOException {
        Files.delete(folder.resolve(deck(DECK.name())));
        Files.delete(folder.resolve(deck(GUIDE.name())));

        run(null, Archie.UP);

        assertEquals(lines(Slidev.NO_DECKS.formatted(DECKS)), printed());
        assertEquals(List.of(), commands);
    }

    @Test
    void downStopsTheDecksThatAreUp() {
        up = containers(DECK.name());

        run(null, Archie.DOWN);

        assertEquals(stops(DECK.name()), commands.get(commands.size() - 1));
        assertEquals(lines(DECK.name()), printed());
    }

    @Test
    void exportWritesADeckAsAPdfAndAsAPowerPointWithEditableText() {
        run(null, Slidev.EXPORT, DECK.name());

        assertEquals(
                List.of(IMAGE_BUILT, exportedAsPdf(DECK.name()), exportedAsPowerPoint(DECK.name())),
                commands);
        assertEquals(lines(pdf(DECK.name()), powerPoint(DECK.name())), printed());
    }

    @Test
    void aDeckTheFolderHasNotIsRefusedWithTheOnesItHas() {
        Refused refused = assertThrows(Refused.class, () -> run(null, Archie.UP, NOWHERE));

        assertEquals(
                Slidev.NO_DECK.formatted(
                        NOWHERE, DECKS, Refused.itHas(List.of(GUIDE.name(), DECK.name()))),
                refused.getMessage());
    }

    @Test
    void aCommandDockerEndsRedIsRefusedWithWhatWasRun() {
        Refused refused =
                assertThrows(
                        Refused.class,
                        () ->
                                Slidev.run(
                                        folder,
                                        account(),
                                        out.stream(),
                                        command -> new Slidev.Docker.Answer(1, ""),
                                        null,
                                        List.of(Slidev.BUILD)));

        assertTrue(refused.getMessage().startsWith(BUILDS), refused.getMessage());
    }

    @Test
    void withoutADockerfileOfYourOwnTheRefusalNamesTheSetting() throws IOException {
        Files.delete(folder.resolve(Init.SETTINGS));

        Refused refused = assertThrows(Refused.class, () -> run(null, Slidev.BUILD));

        assertTrue(refused.getMessage().contains(Slidev.DOCKERFILE), refused.getMessage());
    }
}
