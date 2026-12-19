package me.ruasus.lrcore.common.external.storage.file;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.file.json.JSONManager;
import me.ruasus.lrcore.common.external.storage.file.yaml.YAMLManager;

/**
 * Discovers bundled and user files and creates the corresponding file managers.
 */
public final class FileDispatcher {
  private final JSONManager jsonManager;
  private final YAMLManager yamlManager;

  /**
   * Copies missing bundled resources and creates managers for the available file formats.
   *
   * @param plugin the plugin whose resources and data directory are managed
   * @param resources resource files or directories bundled with the plugin
   * @throws FileAccessException if resources cannot be copied or files cannot be loaded
   */
  public FileDispatcher(final LRPlugin plugin, String... resources) throws FileAccessException {
    final Path directory = plugin.getBootstrap().getDataDirectory();
    List<Path> files = List.of();
    resources = Stream.concat(Arrays.stream(resources), Stream.of("message.yml")).distinct().toArray(String[]::new);
    try {
      final Path source = Path.of(plugin.getClass().getProtectionDomain().getCodeSource().getLocation().toURI());
      try (FileSystem jar = Files.isDirectory(source) ? null : FileSystems.newFileSystem(source)) {
        final Path root = jar == null ? source : jar.getPath("/");
        for (final String resource : resources) {
          final Path from = root.resolve(resource);
          if (!Files.exists(from))
            continue;
          try (Stream<Path> stream = Files.walk(from)) {
            for (final Path file : stream.filter(Files::isRegularFile).toList()) {
              final Path target = directory.resolve(root.relativize(file).toString().replace(file.getFileSystem().getSeparator(), "/"));
              if (!Files.exists(target)) {
                Files.createDirectories(target.getParent());
                Files.copy(file, target);
              }
            }
          }
        }
      }
      if (Files.isDirectory(directory)) {
        try (Stream<Path> stream = Files.walk(directory)) {
          files = stream.toList();
        }
      }
    } catch (IOException | URISyntaxException e) {
      throw new FileAccessException("Failed to copy default resources", e);
    }
    final JSONManager json = new JSONManager(plugin, files);
    final YAMLManager yaml = new YAMLManager(plugin, files);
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
}
