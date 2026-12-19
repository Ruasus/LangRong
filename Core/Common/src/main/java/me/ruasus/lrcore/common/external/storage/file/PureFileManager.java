package me.ruasus.lrcore.common.external.storage.file;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public abstract class PureFileManager extends MapManager<String, Map<String, Object>> {
  private final LRPlugin plugin;

  protected PureFileManager(final LRPlugin plugin) {
    this.plugin = plugin;
  }

  /**
   * Returns the file extension handled by this manager.
   *
   * @return the file extension
   */
  protected abstract String getExtension();

  /**
   * Parses file contents into the common nested map representation.
   *
   * @param reader the reader to parse
   * @return the parsed root map
   * @throws IOException if parsing fails
   */
  protected abstract Map<String, Object> parse(Reader reader) throws IOException;

  /**
   * Writes the given root map to a file.
   *
   * @param file the destination file
   * @param root the data to write
   * @throws IOException if writing fails
   */
  protected abstract void write(Path file, Map<String, Object> root) throws IOException;

  /**
   * Provides additional bundled resources to load for this manager.
   *
   * @return resource names, or {@code null} if none are provided
   */
  protected String[] provideDefaultResources() {
    return null;
  }

  /**
   * Loads or reloads the specified files from the plugin data directory.
   *
   * @param names file names without extensions
   * @throws IOException if a file cannot be read or parsed
   */
  public void reload(final String... names) throws IOException {
    final Path directory = plugin.getBootstrap().getDataDirectory();
    final Set<String> resources = new LinkedHashSet<>();
    final String[] defaults = provideDefaultResources();
    if (defaults != null) {
      for (final String name : defaults) {
        if (name != null && !name.isBlank())
          resources.add(name);
      }
    }
    if (names != null) {
      for (final String name : names) {
        if (name != null && !name.isBlank())
          resources.add(name);
      }
    }

    final Map<String, Map<String, Object>> loaded = new HashMap<>();
    for (final String name : resources) {
      final Path file = directory.resolve(name + "." + getExtension());
      if (defaults != null && java.util.Arrays.asList(defaults).contains(name) && !Files.exists(file)) {
        final Path parent = file.getParent();
        if (parent != null)
          Files.createDirectories(parent);
        try (InputStream resource = plugin.getBootstrap().getResourceStream(name + "." + getExtension())) {
          if (resource == null)
            throw new IOException("Missing bundled resource: " + name + "." + getExtension());
          Files.copy(resource, file);
        }
      }
      try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
        loaded.put(name, parse(reader));
      }
    }
    loaded.forEach(this::put);
  }

  /**
   * Saves the cached contents of the specified files to the plugin data directory.
   *
   * @param names file names without extensions
   * @throws IOException if a file cannot be written
   */
  public void save(final String... names) throws IOException {
    final Path directory = plugin.getBootstrap().getDataDirectory();
    for (final String name : names) {
      final Path file = directory.resolve(name + getExtension());
      final Path parent = file.getParent();
      Files.createDirectories(parent);
      final Path temporary = Files.createTempFile(parent, file.getFileName().toString(), ".tmp");
      try {
        write(temporary, get(name));
        try {
          Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
          Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        }
      } finally {
        Files.deleteIfExists(temporary);
      }
    }
  }
}
