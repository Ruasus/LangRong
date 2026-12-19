package me.ruasus.lrcore.common.external.storage.file;

import java.io.IOException;
import java.io.InputStream;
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
    resources = Stream.concat(Arrays.stream(resources), Stream.of("message.yml")).distinct().toArray(String[]::new);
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
