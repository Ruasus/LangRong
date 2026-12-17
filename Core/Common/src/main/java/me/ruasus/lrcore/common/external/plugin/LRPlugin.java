package me.ruasus.lrcore.common.external.plugin;

import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

/**
 * Defines the common metadata and bootstrap access exposed by an LRPlugin.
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
}