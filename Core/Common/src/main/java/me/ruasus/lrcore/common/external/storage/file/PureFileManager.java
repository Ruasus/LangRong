package me.ruasus.lrcore.common.external.storage.file;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;

import me.ruasus.lrcore.common.external.model.manager.MapManager;

public abstract class PureFileManager extends MapManager<String, Map<String, Object>> {

  private final Path directory;

  protected PureFileManager(final Path directory) {
    this.directory = directory;
  }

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
   * Loads or reloads the specified files from disk into the manager.
   *
   * @param names file names without extensions
   * @throws IOException if a file cannot be read or parsed
   */
  public void reload(final String... names) throws IOException {
    final Map<String, Map<String, Object>> loaded = new LinkedHashMap<>();

    for (final String name : names) {
      final Path file = directory.resolve(name + getExtension());

      try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
        loaded.put(name, parse(reader));
      }
    }

    loaded.forEach(this::put);
  }

  /**
   * Saves the cached contents of the specified files to disk.
   *
   * @param names file names without extensions
   * @throws IOException if a file cannot be written
   */
  public void save(final String... names) throws IOException {
    for (final String name : names) {
      final Map<String, Object> root = get(name);
      final Path file = directory.resolve(name + getExtension());
      final Path parent = file.getParent();

      Files.createDirectories(parent);

      final Path temporary = Files.createTempFile(parent, file.getFileName().toString(), ".tmp");

      try {
        write(temporary, root);

        try {
          Files.move(
              temporary,
              file,
              StandardCopyOption.REPLACE_EXISTING,
              StandardCopyOption.ATOMIC_MOVE
          );
        } catch (IOException e) {
          Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        }
      } finally {
        Files.deleteIfExists(temporary);
      }
    }
  }
}