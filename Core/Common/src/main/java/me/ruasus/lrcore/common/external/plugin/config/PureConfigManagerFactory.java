package me.ruasus.lrcore.common.external.plugin.config;

import java.nio.file.Path;
import java.util.List;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;

/**
 * Creates a configuration manager for a specific file format.
 */
public interface PureConfigManagerFactory {
  /**
   * Creates a configuration manager for the supplied files.
   *
   * @param plugin the plugin whose files are managed
   * @param files the discovered files in the plugin data directory
   * @return the created manager, or null when no files match this format
   */
  PureConfigManager<?> create(LRPlugin plugin, List<Path> files);
}
