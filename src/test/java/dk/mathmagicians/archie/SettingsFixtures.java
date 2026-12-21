package dk.mathmagicians.archie;

import dk.mathmagicians.archie.atlassian.Confluence;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/// The `archie.yaml` a test writes, built from its parts in the words the code reads them by: the
/// host of the site, a setting at the top, and a section with its line `enabled` and its settings.
public final class SettingsFixtures {

    /// a site no test asks
    static final String A_HOST = "https://your-site.atlassian.net";

    private static final String SAYS = "%s: %s";
    private static final String OPENS = "%s:";

    /// a level of the file: a setting stands one under its section, and what a set says three
    private static final String IN = "  ";

    private static final String UNDER = IN + SAYS;

    private final List<String> lines = new ArrayList<>();

    private SettingsFixtures() {}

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
        String section = setting.substring(0, setting.indexOf(Settings.OF));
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
        return String.join("\n", lines) + "\n";
    }
}
