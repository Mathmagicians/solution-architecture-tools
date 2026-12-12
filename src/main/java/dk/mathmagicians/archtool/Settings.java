package dk.mathmagicians.archtool;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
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
    private static final String NO_YAML = "%s is no YAML: %s";
    private static final String NO_VALUE = "%s: %s has no value";
    private static final String DEFAULTS = "defaults.yaml";

    private final Path folder;
    private final Map<?, ?> values;

    /// The settings a text of YAML holds, none where it holds no map.
    private static Map<?, ?> read(String yaml) {
        Object read = new Yaml(new SafeConstructor(new LoaderOptions())).load(yaml);
        return read instanceof Map<?, ?> map ? map : Map.of();
    }

    private Settings(Path folder, Map<?, ?> values) {
        this.folder = folder;
        this.values = values;
    }

    /// Reads `archie.yaml` of the folder. Without the file, the refusal names it and how it is
    /// written.
    public static Settings of(Path folder) {
        Path file = folder.resolve(Init.SETTINGS);
        try {
            return new Settings(folder, read(Files.readString(file)));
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
        return Files.isRegularFile(folder.resolve(Init.SETTINGS))
                ? of(folder)
                : new Settings(folder, Map.of());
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

    private static String in(Map<?, ?> values, String setting) {
        Object value = values;
        for (String key : setting.split("\\.")) {
            value = value instanceof Map<?, ?> map ? map.get(key) : null;
        }
        return value == null || value instanceof Map<?, ?> ? null : value.toString();
    }

    /// The defaults the tool brings, `defaults.yaml` beside its classes, read once.
    private static final class Defaults {
        static final Map<?, ?> VALUES = read();

        private static Map<?, ?> read() {
            try (InputStream defaults = ArchTool.resource(DEFAULTS)) {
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
}
