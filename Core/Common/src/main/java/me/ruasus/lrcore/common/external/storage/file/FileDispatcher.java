package me.ruasus.lrcore.common.external.storage.file;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.file.json.JSONManager;
import me.ruasus.lrcore.common.external.storage.file.yaml.YAMLManager;

/**
 * Discovers bundled and user files and creates the corresponding file managers.
 */
public final class FileDispatcher {
  private final LRPlugin plugin;
  private volatile JSONManager jsonManager;
  private volatile YAMLManager yamlManager;

  /**
   * Copies missing bundled resources and creates managers for the available file formats.
   *
   * @param plugin the plugin whose resources and data directory are managed
   * @throws FileAccessException if resources cannot be copied or files cannot be loaded
   */
  public FileDispatcher(final LRPlugin plugin) throws FileAccessException {
    this.plugin = plugin;
    final List<Path> files = prepare(null);
    final JSONManager json = new JSONManager(plugin, files);
    final YAMLManager yaml = new YAMLManager(plugin, files);
    jsonManager = json.isEmpty() ? null : json;
    yamlManager = yaml.isEmpty() ? null : yaml;
  }

  /**
   * Reloads all files or the specified files, creating managers when files become available.
   *
   * @param names the data-directory-relative file names with extensions, or {@code null} to reload all files
   * @throws FileAccessException if resources cannot be copied or files cannot be loaded
   */
  public synchronized void reload(final List<String> names) throws FileAccessException {
    final Path directory = plugin.getBootstrap().getDataDirectory();
    final List<Path> files = prepare(names);
    final JSONManager json = jsonManager == null ? new JSONManager(plugin, List.of()) : jsonManager;
    final YAMLManager yaml = yamlManager == null ? new YAMLManager(plugin, List.of()) : yamlManager;
    for (final PureFileManager<?> manager : List.of(json, yaml)) {
      manager.load(files);
      manager.removeIf(key -> (names == null || names.contains(key + manager.getExtension())) && !Files.exists(directory.resolve(key + manager.getExtension())));
    }
    jsonManager = json.isEmpty() ? null : json;
    yamlManager = yaml.isEmpty() ? null : yaml;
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

  private List<Path> prepare(final List<String> names) throws FileAccessException {
    final Path directory = plugin.getBootstrap().getDataDirectory();
    final List<String> provided = plugin.provideResources();
    final List<String> resources = provided == null ? List.of() : provided;
    try {
      final Path archivePath = Path.of(plugin.getClass().getProtectionDomain().getCodeSource().getLocation().toURI());
      try (FileSystem jar = Files.isDirectory(archivePath) ? null : FileSystems.newFileSystem(archivePath)) {
        final Path root = jar == null ? archivePath : jar.getPath("/");
        final List<Path> sources = new ArrayList<>();
        for (final String resource : resources) {
          final Path from = root.resolve(resource);
          if (!Files.exists(from))
            continue;
          boolean covered = false;
          for (final Path existingSource : sources)
            if (from.startsWith(existingSource)) {
              covered = true;
              break;
            }
          if (!covered) {
            sources.removeIf(existingSource -> existingSource.startsWith(from));
            sources.add(from);
          }
        }
        for (final Path from : sources) {
          try (Stream<Path> stream = Files.walk(from)) {
            for (final Path file : stream.filter(Files::isRegularFile).toList()) {
              final String name = root.relativize(file).toString().replace(file.getFileSystem().getSeparator(), "/");
              final Path target = directory.resolve(name);
              if ((names == null || names.contains(name)) && !Files.exists(target)) {
                Files.createDirectories(target.getParent());
                Files.copy(file, target);
              }
            }
          }
        }
      }
      if (names != null)
        return names.stream().map(directory::resolve).toList();
      if (!Files.isDirectory(directory))
        return List.of();
      try (Stream<Path> stream = Files.walk(directory)) {
        return stream.toList();
      }
    } catch (IOException | URISyntaxException e) {
      throw new FileAccessException("Failed to copy default resources", e);
    }
  }
}