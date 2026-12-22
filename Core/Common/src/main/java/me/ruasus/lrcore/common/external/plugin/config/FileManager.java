package me.ruasus.lrcore.common.external.plugin.config;

/**
 * Defines the file format and bundled default resources managed by a file manager.
 */
public interface FileManager {
  /**
   * Gets the file extension used by this manager.
   *
   * @return the file extension, including its leading dot
   */
  String getExtension();
}
