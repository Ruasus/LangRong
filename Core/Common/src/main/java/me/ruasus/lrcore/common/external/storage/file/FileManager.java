package me.ruasus.lrcore.common.external.storage.file;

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

  /**
   * Provides the bundled resource names to load by default.
   *
   * @return resource names, or {@code null} if none are provided
   */
  default String[] provideDefaultResources() {
    return null;
  }
}
