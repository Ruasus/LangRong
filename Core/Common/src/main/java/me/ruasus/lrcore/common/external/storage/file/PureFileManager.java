package me.ruasus.lrcore.common.external.storage.file;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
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
import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;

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
   * Loads all resources declared by the plugin and this manager.
   *
   * @throws IOException if a resource cannot be loaded or parsed
   */
  public void reloadAll() throws IOException {
    if (!(plugin instanceof PureLRPlugin<?> purePlugin))
      throw new IllegalStateException("The plugin must extend PureLRPlugin to provide resources.");

    final Set<String> resources = new LinkedHashSet<>();
    final String[] pluginResources = purePlugin.provideResources();
    if (pluginResources != null)
      java.util.Collections.addAll(resources, pluginResources);
    final String[] defaultResources = provideDefaultResources();
    if (defaultResources != null)
      java.util.Collections.addAll(resources, defaultResources);

    final String suffix = "." + getExtension();
    for (final String resource : resources)
      if (resource.endsWith(suffix))
        reload(resource.substring(0, resource.length() - suffix.length()));
  }

  /**
   * Loads or reloads the specified files from bundled resources and the plugin data directory.
   *
   * @param names file names without extensions
   * @throws IOException if a file cannot be read or parsed
   */
  public void reload(final String... names) throws IOException {
    final Path directory = plugin.getBootstrap().getDataDirectory();
    final Map<String, Map<String, Object>> loaded = new HashMap<>();
    final Map<String, Set<String>> dynamicKeys =
        plugin instanceof PureLRPlugin<?> purePlugin ? purePlugin.provideDynamicKeys() : null;

    for (final String name : names) {
      final String fileName = name + "." + getExtension();
      final Path file = directory.resolve(fileName);
      final Path parent = file.getParent();
      Map<String, Object> template = null;

      try (InputStream resource = plugin.getBootstrap().getResourceStream(fileName)) {
        if (!Files.exists(file)) {
          if (resource == null)
            throw new IOException("Missing file and bundled resource: " + fileName);
          if (parent != null)
            Files.createDirectories(parent);
          Files.copy(resource, file);
        } else if (resource != null) {
          try (Reader reader = new InputStreamReader(resource, StandardCharsets.UTF_8)) {
            template = parse(reader);
          }
          if (template == null)
            throw new IOException("Invalid bundled resource: " + fileName);
        }
      }

      try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
        final Map<String, Object> root = parse(reader);
        if (root == null)
          throw new IOException("Invalid file: " + file);
        if (template != null && merge("", template, root, dynamicKeys == null ? null : dynamicKeys.get(name)))
          write(file, root);
        loaded.put(name, root);
      }
    }
    loaded.forEach(this::put);
  }

  private boolean merge(final String prefix, final Map<String, Object> template,
      final Map<String, Object> user, final Set<String> dynamicKeys) {
    boolean changed = false;
    for (final Map.Entry<String, Object> entry : template.entrySet()) {
      final String path = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
      final Object defaultValue = entry.getValue();
      if (isDynamic(path, dynamicKeys))
        continue;

      if (!user.containsKey(entry.getKey())) {
        if (defaultValue instanceof Map<?, ?> defaultMap) {
          @SuppressWarnings("unchecked")
          final Map<String, Object> nestedDefault = (Map<String, Object>) defaultMap;
          final Map<String, Object> nestedUser = new java.util.LinkedHashMap<>();
          merge(path, nestedDefault, nestedUser, dynamicKeys);
          if (!nestedUser.isEmpty() || nestedDefault.isEmpty()) {
            user.put(entry.getKey(), nestedUser);
            changed = true;
          }
        } else {
          user.put(entry.getKey(), defaultValue);
        }
        changed = true;
        continue;
      }

      final Object userValue = user.get(entry.getKey());
      if (defaultValue instanceof Map<?, ?> defaultMap && userValue instanceof Map<?, ?> userMap) {
        @SuppressWarnings("unchecked")
        final Map<String, Object> nestedDefault = (Map<String, Object>) defaultMap;
        @SuppressWarnings("unchecked")
        final Map<String, Object> nestedUser = (Map<String, Object>) userMap;
        if (merge(path, nestedDefault, nestedUser, dynamicKeys))
          changed = true;
      }
    }
    return changed;
  }

  private static boolean isDynamic(final String path, final Set<String> dynamicKeys) {
    return dynamicKeys != null && dynamicKeys.stream().anyMatch(key ->
        key.isEmpty() || path.equals(key) || path.startsWith(key + "."));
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
      final Path file = directory.resolve(name + "." + getExtension());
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
