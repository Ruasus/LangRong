package me.ruasus.lrcore.common.external.plugin.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;

/**
 * Discovers bundled and user files and creates the corresponding file managers.
 */
public final class FileDispatcher {
  private final LRPlugin plugin;
  private volatile JSONConfigManager jsonConfigManager;
  private volatile YAMLConfigManager yamlConfigManager;

  /**
   * Copies missing bundled resources and creates managers for the available file formats.
   *
   * @param plugin the plugin whose resources and data directory are managed
   * @throws FileAccessException if resources cannot be copied or files cannot be loaded
   */
  public FileDispatcher(final LRPlugin plugin) throws FileAccessException {
    this.plugin = plugin;
    reload(null);
  }

  /**
   * Reloads all files or the specified files, creating managers when files become available.
   *
   * @param names the data-directory-relative file names with extensions, or {@code null} to reload all files
   * @throws FileAccessException if resources cannot be copied or files cannot be loaded
   */
  public synchronized void reload(final List<String> names) throws FileAccessException {
    final Path directory = plugin.getBootstrap().getDataDirectory();
    final List<Path> files = prepare(names);
    final JSONConfigManager jsonConfig = jsonConfigManager == null ? new JSONConfigManager(plugin, List.of()) : jsonConfigManager;
    final YAMLConfigManager yamlConfig = yamlConfigManager == null ? new YAMLConfigManager(plugin, List.of()) : yamlConfigManager;
    for (final PureConfigManager<?> manager : List.of(jsonConfig, yamlConfig)) {
      manager.load(files);
      manager.removeIf(key -> (names == null || names.contains(key + manager.getExtension())) && !Files.exists(directory.resolve(key + manager.getExtension())));
    }
    jsonConfigManager = jsonConfig.isEmpty() ? null : jsonConfig;
    yamlConfigManager = yamlConfig.isEmpty() ? null : yamlConfig;
  }

  /**
   * Gets the JSON config manager.
   *
   * @return the JSON config manager, or {@code null} if no JSON files are available
   */
  public JSONConfigManager getJSONConfigManager() {
    return jsonConfigManager;
  }

  /**
   * Gets the YAML config manager.
   *
   * @return the YAML config manager, or {@code null} if no YAML files are available
   */
  public YAMLConfigManager getYAMLConfigManager() {
    return yamlConfigManager;
  }

  private List<Path> prepare(final List<String> names) throws FileAccessException {
    final Path directory = plugin.getBootstrap().getDataDirectory();
    final List<String> resources = plugin.provideResources();
    final List<Path> files = new ArrayList<>();
    try {
      for (final String resource : resources) {
        if (names != null && !names.contains(resource))
          continue;
        final Path target = directory.resolve(resource);
        if (!Files.isRegularFile(target)) {
          try (InputStream stream = plugin.getBootstrap().getResourceStream(resource)) {
            if (stream == null)
              continue;
            Files.createDirectories(target.getParent());
            Files.copy(stream, target);
          }
        }
        if (Files.isRegularFile(target))
          files.add(target);
      }
      if (names != null)
        files.addAll(names.stream().map(directory::resolve).filter(Files::isRegularFile).filter(file -> !files.contains(file)).toList());
      return files;
    } catch (IOException e) {
      throw new FileAccessException("Failed to copy default resources", e);
    }
  }
}
