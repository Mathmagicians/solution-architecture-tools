package dk.mathmagicians.archie;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.YAMLException;

/// The settings of a site, `archie.yaml` in the folder the tool is run in, over the defaults of the
/// tool: a setting the file leaves out has the tool's value. A setting is named as the file names
/// it, `confluence.pages`, and a folder or a file it names is taken from the folder of
/// `archie.yaml`.
public final class Settings {

    private static final String NOT_THERE =
            "%s is not in this folder: archie init writes it, with every setting a command needs";
    static final String NO_YAML = "%s is no YAML: %s";
    static final String NO_VALUE = "%s: %s has no value";
    static final String DEFAULTS = "defaults.yaml";

    static final String ENABLED = "enabled";

    /// the folder of an entry that says more than its folder
    public static final String FOLDER = "folder";

    /// between a section and a setting of it, in the name of a setting
    static final String OF = ".";

    static final String OFF = "%1$s is off: " + Archie.NAME + " init %1$s turns it on";
    static final String OFF_HERE = "%s is off on this machine: %s";
    static final String LINE = Account.LINE + " in %s";

    /// what is said of a setting that names a file that is not there: the file of the settings, the
    /// setting, and what is said of the file
    static final String NAMES_NO_FILE = "%s: %s: %s";

    private final Path folder;
    private final Map<?, ?> values;

    /// null: the settings of the repository alone
    private final Account account;

    /// The settings a text of YAML holds, none where it holds no map.
    static Map<?, ?> read(String yaml) {
        Object read = new Yaml(new SafeConstructor(new LoaderOptions())).load(yaml);
        return read instanceof Map<?, ?> map ? map : Map.of();
    }

    private Settings(Path folder, Map<?, ?> values, Account account) {
        this.folder = folder;
        this.values = values;
        this.account = account;
    }

    /// Reads `archie.yaml` of the folder. Without the file, the refusal names it and how it is
    /// written.
    public static Settings of(Path folder) {
        return of(folder, null);
    }

    /// A line of the account wins over the file for the line `enabled` of a section, and for no
    /// other setting.
    public static Settings of(Path folder, Account account) {
        Path file = folder.resolve(Init.SETTINGS);
        try {
            return new Settings(folder, read(Files.readString(file)), account);
        } catch (NoSuchFileException e) {
            throw new Refused(NOT_THERE, Init.SETTINGS);
        } catch (YAMLException e) {
            throw new Refused(NO_YAML, Init.SETTINGS, e.getMessage());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// The settings of the folder, or settings without a value where the folder has no
    /// `archie.yaml`: for a command whose every setting has a default.
    public static Settings ofOrDefaults(Path folder) {
        return ofOrDefaults(folder, null);
    }

    public static Settings ofOrDefaults(Path folder, Account account) {
        return Files.isRegularFile(folder.resolve(Init.SETTINGS))
                ? of(folder, account)
                : new Settings(folder, Map.of(), account);
    }

    /// The value of a setting, or the refusal that names the setting that has none.
    public String value(String setting) {
        String value = valueOr(setting, null);
        if (value == null) {
            throw new Refused(NO_VALUE, Init.SETTINGS, setting);
        }
        return value;
    }

    /// The value of a setting: the one of `archie.yaml`, else the tool's default, else the other
    /// value.
    public String valueOr(String setting, String other) {
        String own = in(values, setting);
        if (own != null) {
            return own;
        }
        String ours = in(Defaults.VALUES, setting);
        return ours != null ? ours : other;
    }

    /// Whether `archie.yaml` itself names the setting, by a value or by entries, `{}` too. A
    /// setting it leaves out, or names without a value, is the tool's.
    public boolean names(String setting) {
        return at(values, setting) != null;
    }

    public boolean on(String section) {
        String own = account == null ? null : account.valueOr(line(section), null);
        return own != null ? Boolean.parseBoolean(own) : inTheRepository(section);
    }

    public boolean inTheRepository(String section) {
        return Boolean.parseBoolean(valueOr(section + OF + ENABLED, null));
    }

    /// The line of the person with its place, or null where no place gives one.
    public String person(String section) {
        String name = line(section);
        String place = account == null ? null : account.placeOf(name);
        return place == null ? null : LINE.formatted(name, account.valueOr(name, null), place);
    }

    /// `JIRA_ENABLED` for `jira`: a shell takes no variable with a dot in its name.
    static String line(String section) {
        return (section + "_" + ENABLED).toUpperCase(Locale.ROOT);
    }

    public void needs(String section) {
        if (!on(section)) {
            throw off(section);
        }
    }

    public Refused off(String section) {
        String person = person(section);
        return person == null ? new Refused(OFF, section) : new Refused(OFF_HERE, section, person);
    }

    private static String in(Map<?, ?> values, String setting) {
        Object value = at(values, setting);
        return value == null || value instanceof Map<?, ?> ? null : value.toString();
    }

    private static Object at(Map<?, ?> values, String setting) {
        Object value = values;
        for (String key : setting.split("\\.")) {
            value = value instanceof Map<?, ?> map ? map.get(key) : null;
        }
        return value;
    }

    /// The defaults the tool brings, `defaults.yaml` beside its classes, read once.
    private static final class Defaults {
        static final Map<?, ?> VALUES = read();

        private static Map<?, ?> read() {
            try (InputStream defaults = Archie.resource(DEFAULTS)) {
                return Settings.read(new String(defaults.readAllBytes(), StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }

    /// The folder or the file a setting names.
    public Path path(String setting) {
        return folder.resolve(value(setting));
    }

    /// The folder or the file a setting names, or nothing where the file gives it none.
    public Path pathOr(String setting, Path other) {
        String value = valueOr(setting, null);
        return value == null ? other : folder.resolve(value);
    }

    /// The folders a setting names, each under its name, in the order of the file: an entry is a
    /// folder, or holds its `folder` beside what else it says. None where the setting names one
    /// folder, which has no name.
    public Map<String, Path> named(String setting) {
        Object own = at(values, setting);
        Map<String, Path> named = new LinkedHashMap<>();
        if ((own != null ? own : at(Defaults.VALUES, setting)) instanceof Map<?, ?> entries) {
            for (Map.Entry<?, ?> entry : entries.entrySet()) {
                String name = setting + OF + entry.getKey();
                Object where = entry.getValue();
                if (where instanceof Map<?, ?> says) {
                    name += OF + FOLDER;
                    where = says.get(FOLDER);
                }
                if (where == null) {
                    throw new Refused(NO_VALUE, Init.SETTINGS, name);
                }
                named.put(entry.getKey().toString(), folder.resolve(where.toString()));
            }
        }
        return named;
    }

    /// The name of what an entry of a setting says of its own: `adr.records.guild.decided` for the
    /// entry `guild` of `adr.records` and the word `adr.decided`, or `folder`.
    public static String own(String setting, String entry, String word) {
        return String.join(OF, setting, entry, word.substring(word.lastIndexOf(OF) + 1));
    }

    /// The values a setting names, each under its name: the ones the tool brings, and the ones of
    /// the file over them, so a file names only what it changes.
    public Map<String, String> byName(String setting) {
        Map<String, String> byName = new LinkedHashMap<>();
        for (Object named : new Object[] {at(Defaults.VALUES, setting), at(values, setting)}) {
            if (named instanceof Map<?, ?> entries) {
                entries.forEach(
                        (name, value) -> byName.put(name.toString(), String.valueOf(value)));
            }
        }
        return byName;
    }
}
