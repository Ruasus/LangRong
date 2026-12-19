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
   * Returns the file extension handled by this manager, without a leading dot.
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
   * Loads all resources provided by the plugin and this manager.
   * Missing files are created from their bundled resources before loading.
   *
   * @throws IOException if a resource cannot be copied or a file cannot be read or parsed
   */
  public void reloadAll() throws IOException {
    final Set<String> names = new LinkedHashSet<>();
    addResourceNames(names, plugin.provideResources());
    addResourceNames(names, provideDefaultResources());

    final Path directory = plugin.getBootstrap().getDataDirectory();
    for (final String name : names) {
      final Path file = resolveFile(directory, name);
      if (Files.exists(file))
        continue;
      final Path parent = file.getParent();
      if (parent != null)
        Files.createDirectories(parent);
      final String resourceName = name + "." + getExtension();
      try (InputStream resource = plugin.getBootstrap().getResourceStream(resourceName)) {
        if (resource == null)
          throw new IllegalStateException("Missing bundled resource: " + resourceName);
        Files.copy(resource, file);
      }
    }
    reload(names.toArray(String[]::new));
  }

  /**
   * Loads or reloads the specified files from the plugin data directory.
   *
   * @param names file names without extensions
   * @throws IOException if a file cannot be read or parsed
   */
  public void reload(final String... names) throws IOException {
    final Path directory = plugin.getBootstrap().getDataDirectory();
    final Map<String, Map<String, Object>> loaded = new HashMap<>();
    for (final String name : names) {
      try (Reader reader = Files.newBufferedReader(resolveFile(directory, name), StandardCharsets.UTF_8)) {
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
      final Path file = resolveFile(directory, name);
      final Path parent = file.getParent();
      if (parent != null)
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

  private void addResourceNames(final Set<String> names, final String[] resources) {
    if (resources == null)
      return;
    final String extension = "." + getExtension();
    for (final String resource : resources) {
      if (resource == null || resource.isBlank())
        continue;
      if (resource.endsWith(extension)) {
        names.add(resource.substring(0, resource.length() - extension.length()));
      } else if (resource.lastIndexOf('/') < resource.lastIndexOf('.')) {
        continue;
      } else {
        names.add(resource);
      }
    }
  }

  private Path resolveFile(final Path directory, final String name) {
    return directory.resolve(name + "." + getExtension());
  }
}
