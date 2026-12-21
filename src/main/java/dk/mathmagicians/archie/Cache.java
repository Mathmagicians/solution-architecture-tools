package dk.mathmagicians.archie;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.error.YAMLException;

/// The cache of the tool, `.archie.cache.yaml` beside `archie.yaml`: what the tool learned from a
/// site and keeps, a section per kind. The tool writes it, and it is git ignored.
public final class Cache {

    public static final String FILE = ".archie.cache.yaml";

    private Cache() {}

    /// What a section of the file holds, each value under its name, in the order of the file:
    /// nothing where the file, or the section, is not there.
    public static Map<String, String> of(Path file, String section) {
        Map<String, String> held = new LinkedHashMap<>();
        if (read(file).get(section) instanceof Map<?, ?> entries) {
            entries.forEach(
                    (name, value) -> {
                        if (value != null) {
                            held.put(name.toString(), value.toString());
                        }
                    });
        }
        return held;
    }

    /// The section has an entry more, and what else the file holds stays.
    public static void add(Path file, String section, String name, String value) {
        Map<Object, Object> all = new LinkedHashMap<>(read(file));
        Map<Object, Object> entries = new LinkedHashMap<>();
        if (all.get(section) instanceof Map<?, ?> there) {
            entries.putAll(there);
        }
        entries.put(name, value);
        all.put(section, entries);
        DumperOptions asAFileReads = new DumperOptions();
        asAFileReads.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        try {
            Files.writeString(file, new Yaml(asAFileReads).dump(all));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Map<?, ?> read(Path file) {
        try {
            return Settings.read(Files.readString(file));
        } catch (NoSuchFileException e) {
            return Map.of();
        } catch (YAMLException e) {
            throw new Refused(Settings.NO_YAML, file, e.getMessage());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
