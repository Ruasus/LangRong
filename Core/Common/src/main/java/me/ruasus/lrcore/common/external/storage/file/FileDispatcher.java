package me.ruasus.lrcore.common.external.storage.file;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.file.json.JSONManager;
import me.ruasus.lrcore.common.external.storage.file.yaml.YAMLManager;

/**
 * Creates and reloads file managers only when matching files are available.
 */
public final class FileDispatcher {
  private volatile JSONManager jsonManager;
  private volatile YAMLManager yamlManager;

  /**
   * Creates managers for the file formats used by the plugin.
   *
   * @param plugin the plugin whose resources and data directory are managed
   * @throws FileAccessException if the data directory cannot be scanned
   */
  public FileDispatcher(final LRPlugin plugin) throws FileAccessException {}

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
}
