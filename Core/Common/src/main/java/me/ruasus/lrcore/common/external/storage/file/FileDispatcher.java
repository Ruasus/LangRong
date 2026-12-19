package me.ruasus.lrcore.common.external.storage.file;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Stream;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.file.json.JSONManager;
import me.ruasus.lrcore.common.external.storage.file.yaml.YAMLManager;

/**
 * Creates and reloads file managers only when matching files are available.
 */
public final class FileDispatcher {
  private final JSONManager jsonManager;
  private final YAMLManager yamlManager;

  /**
   * Creates managers for the file formats used by the plugin.
   *
   * @param plugin the plugin whose resources and data directory are managed
   * @throws FileAccessException if the data directory cannot be scanned
   */
  public FileDispatcher(final LRPlugin plugin) throws FileAccessException {
    final JSONManager json = new JSONManager(plugin);
    final YAMLManager yaml = new YAMLManager(plugin);
    final Set<String> resources = new LinkedHashSet<>();
    if (plugin.provideResources() != null)
      resources.addAll(Arrays.asList(plugin.provideResources()));
    if (json.provideDefaultResources() != null)
      resources.addAll(Arrays.asList(json.provideDefaultResources()));
    if (yaml.provideDefaultResources() != null)
      resources.addAll(Arrays.asList(yaml.provideDefaultResources()));

    final Path directory = plugin.getBootstrap().getDataDirectory();
    try {
      if (hasFiles(directory, resources, json.getExtension()))
        jsonManager = json;
      else
        jsonManager = null;
      if (hasFiles(directory, resources, yaml.getExtension()))
        yamlManager = yaml;
      else
        yamlManager = null;
    } catch (IOException e) {
      throw new FileAccessException("Failed to discover plugin files", e);
    }
  }

  /**
   * Gets the JSON file manager.
   *
   * @return the JSON manager, or {@code null} if no JSON files are available
   */
  public JSONManager getJSONManager() {
    return jsonManager;
  }

  /**
   * Gets the YAML file manager.
   *
   * @return the YAML manager, or {@code null} if no YAML files are available
   */
  public YAMLManager getYAMLManager() {
    return yamlManager;
  }

  /**
   * Reloads all available file managers.
   *
   * @throws FileAccessException if a manager fails to reload
   */
  public void reload() throws FileAccessException {
    if (jsonManager != null)
      jsonManager.reload();
    if (yamlManager != null)
      yamlManager.reload();
  }

  private static boolean hasFiles(final Path directory, final Set<String> resources, final String extension) throws IOException {
    for (final String resource : resources)
      if (resource.endsWith(extension))
        return true;
    if (!Files.isDirectory(directory))
      return false;
    try (Stream<Path> files = Files.walk(directory)) {
      return files.anyMatch(file -> Files.isRegularFile(file) && file.getFileName().toString().endsWith(extension));
    }
  }
}
