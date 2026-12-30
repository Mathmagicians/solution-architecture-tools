package dk.mathmagicians.archie;

import dk.mathmagicians.archie.atlassian.Confluence;
import dk.mathmagicians.archie.atlassian.FileFixtures;
import dk.mathmagicians.archie.atlassian.People;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/// The `archie.yaml` a test writes, built from its parts in the words the code reads them by: the
/// host of the site, a setting at the top, and a section with its line `enabled` and its settings.
/// What a repository names in it is invented.
public final class SettingsFixtures {

    /// a site no test asks
    public static final String A_HOST = "https://your-site.atlassian.net";

    /// A comment of the file opens with it, and a setting the file leaves out stands under one.
    static final String COMMENT = "#";

    static final String LEFT_OUT = COMMENT + " %s";

    /// what a test says of a setting or a section the file names without a comment
    static final String NO_COMMENT = " has no comment";

    /// a word that names no section
    static final String NO_SECTION = "decks";

    /// what a file of the repository holds that the tool leaves as it is
    static final String OURS = FileFixtures.file(CommandFixtures.OURS);

    /// Two sections of a cache, and the entry the second holds.
    static final String PEOPLE = People.SECTION;

    static final String BURROWS = "burrows";
    static final String THE_TRENCH = "trench";
    static final String DEEP = "deep";

    /// a port a repository names in place of the one the tool brings
    static final String A_PORT = "4000";

    /// A folder a test makes, the folder of the repository itself, and a folder and a file no test
    /// writes.
    public static final String A_FOLDER = "pages";

    /// the folder of the issues of a site, and the id of the page its pages hang under
    public static final String ISSUES = "issues";

    public static final String A_ROOT_PAGE = "100";

    static final String HERE = ".";
    static final String NOWHERE = "nowhere";

    /// the settings as the tool brings them: a folder without a file of settings
    static final Settings OF_THE_TOOL = Settings.ofOrDefaults(Path.of(NOWHERE));

    /// The keys a repository misspells, at the top and in a section: no setting of the tool.
    static final String NO_SETTING_AT_THE_TOP = "hots";

    static final String NO_SETTING = "pagez";
    static final String NOR_THIS = "prot";

    /// what a setting says where no test reads it
    static final String ANYTHING = "x";

    /// A size of an image that is the repository's own, and the widths it gives two sizes.
    static final String THUMB = "thumb";

    static final String A_WIDTH = "32";
    static final String ANOTHER_WIDTH = "24";

    private static final String SAYS = "%s: %s";
    private static final String OPENS = Init.OPENS;

    /// a level of the file: a setting stands one under its section, and what a set says three
    private static final String IN = "  ";

    private static final String UNDER = IN + SAYS;

    /// the settings a repository has before `archie init` runs
    static final String SETTINGS_THAT_ARE_THERE = ofASite().text();

    private final List<String> lines = new ArrayList<>();

    private SettingsFixtures() {}

    /// A value of a file of settings with a comment after it, as a person writes one.
    static String commented(Object value, String comment) {
        return "%s  %s %s".formatted(value, COMMENT, comment);
    }

    /// The settings with nothing in them.
    public static SettingsFixtures settings() {
        return new SettingsFixtures();
    }

    /// The settings of a site: the host is named.
    public static SettingsFixtures ofASite() {
        return settings().top(Confluence.HOST, A_HOST);
    }

    /// A setting at the top: its key, and what it says.
    SettingsFixtures top(String key, String says) {
        lines.add(SAYS.formatted(key, says));
        return this;
    }

    /// A section that is on, with its settings: a key and what it says, and the next key. A key is
    /// the one of the file, `program`, or the name of the setting, `brief.program`.
    public SettingsFixtures on(String section, String... keysAndValues) {
        return section(section, true, keysAndValues);
    }

    /// A section that is off, with its settings.
    SettingsFixtures off(String section, String... keysAndValues) {
        return section(section, false, keysAndValues);
    }

    /// A section without the line `enabled`, with its settings: a section of the cache is written
    /// the same way.
    public SettingsFixtures section(String section, String... keysAndValues) {
        lines.add(OPENS.formatted(section));
        for (int at = 0; at < keysAndValues.length; at += 2) {
            lines.add(UNDER.formatted(key(section, keysAndValues[at]), keysAndValues[at + 1]));
        }
        return this;
    }

    /// A set a setting of the section written last names, with what the set says: the setting,
    /// `confluence.pages`, the name of the set, then a key and what it says, and the next key. The
    /// setting is opened by its first set.
    public SettingsFixtures set(String setting, String name, String... keysAndValues) {
        String section = sectionOf(setting);
        String opens = IN + OPENS.formatted(key(section, setting));
        if (!lines.contains(opens)) {
            lines.add(opens);
        }
        lines.add(IN + IN + OPENS.formatted(name));
        for (int at = 0; at < keysAndValues.length; at += 2) {
            lines.add(
                    IN
                            + IN
                            + UNDER.formatted(
                                    key(section, keysAndValues[at]), keysAndValues[at + 1]));
        }
        return this;
    }

    /// A section that holds the one setting: its name, `slidev.port`, and what it says.
    public SettingsFixtures with(String setting, String says) {
        return section(sectionOf(setting), setting, says);
    }

    /// The names a setting of the section written last gives, each with what it says: the setting,
    /// `confluence.sizes`, then a name and what it says, and the next name.
    public SettingsFixtures entries(String setting, String... namesAndValues) {
        lines.add(IN + OPENS.formatted(key(sectionOf(setting), setting)));
        for (int at = 0; at < namesAndValues.length; at += 2) {
            lines.add(IN + UNDER.formatted(namesAndValues[at], namesAndValues[at + 1]));
        }
        return this;
    }

    /// A size of an image the tool brings, by its name.
    static String aSizeOfTheTool() {
        return sizesOfTheTool().keySet().iterator().next();
    }

    /// The sizes of an image the tool brings, each with its width.
    static Map<String, String> sizesOfTheTool() {
        return OF_THE_TOOL.byName(Confluence.SIZES);
    }

    /// The name of a setting: its section, and its key.
    static String named(String section, String key) {
        return section + Settings.OF + key;
    }

    /// The section of a setting, by its name: `slidev` of `slidev.port`.
    static String sectionOf(String setting) {
        return setting.substring(0, setting.indexOf(Settings.OF));
    }

    /// The key a section has for a setting: the name of the setting without its section.
    private static String key(String section, String setting) {
        String named = section + Settings.OF;
        return setting.startsWith(named) ? setting.substring(named.length()) : setting;
    }

    private SettingsFixtures section(String section, boolean on, String... keysAndValues) {
        List<String> said = new ArrayList<>(List.of(Settings.ENABLED, String.valueOf(on)));
        said.addAll(List.of(keysAndValues));
        return section(section, said.toArray(String[]::new));
    }

    /// The file written into the folder, and the settings read from it.
    public Settings in(Path folder) throws IOException {
        Files.writeString(folder.resolve(Init.SETTINGS), text());
        return Settings.of(folder);
    }

    /// The text of the file, each line closed.
    public String text() {
        return FileFixtures.file(lines);
    }
}
