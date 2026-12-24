package me.ruasus.lrcore.common.external.plugin.config;

import java.nio.file.Path;
import java.util.List;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;

/**
 * Creates a configuration manager for a specific file format.
 */
public interface PureConfigManagerFactory {
  /**
   * Gets the file extension handled by this factory.
   *
   * @return the supported file extension
   */
  String extension();

  /**
   * Gets the configuration manager type created by this factory.
   *
   * @return the manager type
   */
  Class<? extends PureConfigManager<?>> type();

  /**
   * Creates a configuration manager for the supplied files.
   *
   * @param plugin the plugin whose files are managed
   * @param files the matching files
   * @return the created configuration manager
   */
  PureConfigManager<?> create(LRPlugin plugin, List<Path> files);

  /**
   * Checks whether the supplied file uses this factory's extension.
   *
   * @param file the file to check
   * @return whether the file matches this factory
   */
  default boolean matches(final Path file) {
    return file.getFileName().toString().endsWith(extension());
  }
}
