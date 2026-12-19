package me.ruasus.lrcore.common.external.storage.file;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Stream;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.file.json.JSONManager;
import me.ruasus.lrcore.common.external.storage.file.yaml.YAMLManager;

/**
 * Creates and reloads file managers only when matching files are available.
 */
public final class FileDispatcher {
  private volatile JSONManager jsonManager;
  private volatile YAMLManager yamlManager;

  public FileDispatcher(final LRPlugin plugin, String... resources) throws FileAccessException {
    final Path directory = plugin.getBootstrap().getDataDirectory();
    final JSONManager json = new JSONManager(plugin);
    final YAMLManager yaml = new YAMLManager(plugin);
    boolean hasJson = false;
    boolean hasYaml = false;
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
              final String name = root.relativize(file).toString().replace(file.getFileSystem().getSeparator(), "/");
              final Path target = directory.resolve(name);
              if (!Files.exists(target)) {
                Files.createDirectories(target.getParent());
                Files.copy(file, target);
              }
              hasJson |= name.endsWith(json.getExtension());
              hasYaml |= name.endsWith(yaml.getExtension());
            }
          }
        }
      }
      if (!(hasJson && hasYaml) && Files.isDirectory(directory)) {
        try (Stream<Path> stream = Files.walk(directory)) {
          for (final Path file : stream.filter(Files::isRegularFile).toList()) {
            hasJson |= file.toString().endsWith(json.getExtension());
            hasYaml |= file.toString().endsWith(yaml.getExtension());
          }
        }
      }
    } catch (IOException | URISyntaxException e) {
      throw new FileAccessException("Failed to copy default resources", e);
    }
    jsonManager = hasJson ? json : null;
    yamlManager = hasYaml ? yaml : null;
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
