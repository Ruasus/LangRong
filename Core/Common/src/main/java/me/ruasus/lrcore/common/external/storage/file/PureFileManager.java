package me.ruasus.lrcore.common.external.storage.file;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Path;
import java.util.Map;

import me.ruasus.lrcore.common.external.model.manager.MapManager;

public abstract class PureFileManager extends MapManager<String, Object> {
  /**
   * Returns the file extension handled by this manager.
   *
   * @return the file extension
   */
  public abstract String getExtension();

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
   * Reloads the specified files from disk, replacing their cached contents.
   *
   * @param names file names without extensions
   * @throws IOException if a file cannot be read or parsed
   */
  public abstract void reload(String... names) throws IOException;

  /**
   * Saves the cached contents of the specified files to disk.
   *
   * @param names file names without extensions
   * @throws IOException if a file cannot be written
   */
  public abstract void save(String... names) throws IOException;
}
