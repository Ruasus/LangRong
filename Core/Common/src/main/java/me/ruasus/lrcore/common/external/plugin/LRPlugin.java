package me.ruasus.lrcore.common.external.plugin;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.plugin.config.FileDispatcher;
import me.ruasus.lrcore.common.external.storage.Storage;

/**
 * Defines the common metadata, lifecycle, and bootstrap access exposed by an LRPlugin.
 */
public interface LRPlugin {
  /**
   * Gets the plugin's name.
   *
   * @return the plugin name
   */
  String getPluginName();

  /**
   * Gets the plugin author's name.
   *
   * @return the author name
   */
  String getAuthor();

  /**
   * Gets the platform bootstrap associated with this plugin.
   *
   * @return the plugin bootstrap
   */
  LRPluginBootstrap getBootstrap();

  /**
   * Gets the file dispatcher.
   *
   * @return the file dispatcher, or {@code null} if the plugin has not been loaded
   */
  FileDispatcher getFileDispatcher();

  /**
   * Gets the storage owned by this plugin.
   *
   * @return the plugin storage, or empty if no provider is registered for its configured method
   */
  Optional<Storage> getStorage();

  /**
   * Provides bundled resource files to copy into the plugin data directory.
   * Each name must identify an existing resource file.
   *
   * @return resource file names, or an empty list if none are provided
   */
  default List<String> provideResources() {
    return List.of();
  }

  /**
   * Provides paths whose missing keys must not be copied from bundled defaults.
   * File names are relative to the plugin data directory and include their extensions.
   * Key paths use {@code .} as the separator.
   *
   * @return dynamic key paths grouped by file name, or an empty map if none are provided
   */
  default Map<String, Set<String>> provideDynamicKeys() {
    return Map.of();
  }

  /**
   * Runs the plugin load lifecycle hooks.
   */
  void load();

  /**
   * Runs the plugin enable lifecycle hooks.
   */
  void enable();

  /**
   * Runs the plugin disable lifecycle hooks.
   */
  void disable();
}