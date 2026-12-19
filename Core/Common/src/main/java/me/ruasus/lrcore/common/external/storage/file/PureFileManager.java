package me.ruasus.lrcore.common.external.storage.file;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.logging.PluginLogger;

public abstract class PureFileManager<T> extends MapManager<String, T> implements FileManager {
  private final LRPlugin plugin;

  protected PureFileManager(final LRPlugin plugin) {
    this.plugin = plugin;
  }

  /**
   * Loads files from the specified path into this manager.
   *
   * @param path the file or directory to load
   * @throws FileAccessException if an I/O error occurs
   */
  public void load(final Path path) throws FileAccessException {
    final Path directory = plugin.getBootstrap().getDataDirectory();
    final PluginLogger logger = plugin.getBootstrap().getPluginLogger();
    final Map<String, Set<String>> dynamicKeys = plugin.provideDynamicKeys();
    try {
      final List<Path> files;
      try (Stream<Path> stream = Files.walk(path)) {
        files = stream.filter(file -> Files.isRegularFile(file) && file.toString().endsWith(getExtension())).toList();
      }
      replaceAll(map -> {
        try {
          for (final Path file : files) {
            final String relative = directory.relativize(file).toString().replace(file.getFileSystem().getSeparator(), "/");
            final String name = relative.substring(0, relative.length() - getExtension().length());
            final T template;
            try (InputStream resource = plugin.getBootstrap().getResourceStream(relative)) {
              template = resource == null ? null : parse(new InputStreamReader(resource, StandardCharsets.UTF_8));
            }
            T user = read(file);
            if (user == null) {
              Backup.migrate(file, "broken");
              if (template == null) {
                logger.severe("Corrupted file backed up and skipped, no bundled template: " + relative);
                continue;
              }
              save(file, template);
              user = template;
              logger.severe("Corrupted file backed up and restored from template: " + relative);
            } else if (template != null) {
              final SyncResult result = sync(template, user, dynamicKeys == null ? null : dynamicKeys.get(name));
              for (final String key : result.added())
                logger.info("Added missing key \"" + key + "\" in " + relative);
              for (final String key : result.extra())
                logger.warn("Unknown key \"" + key + "\" in " + relative);
              if (result.dirty())
                save(file, user);
            }
            map.put(name, user);
          }
        } catch (IOException e) {
          throw new UncheckedIOException(e);
        }
      });
    } catch (IOException | UncheckedIOException e) {
      throw new FileAccessException("Failed to load " + path, e);
    }
  }

  /**
   * Reloads all configured resources and replaces the loaded file map.
   *
   * @throws FileAccessException if an I/O error occurs while copying or loading resources
   */
  public void reload() throws FileAccessException {
    final Path directory = plugin.getBootstrap().getDataDirectory();
    final Set<String> resources = new LinkedHashSet<>();
    if (plugin.provideResources() != null)
      resources.addAll(Arrays.asList(plugin.provideResources()));
    if (provideDefaultResources() != null)
      resources.addAll(Arrays.asList(provideDefaultResources()));
    try {
      for (final String resource : resources) {
        final Path file = directory.resolve(resource);
        if (!resource.endsWith(getExtension()) || Files.exists(file))
          continue;
        try (InputStream stream = plugin.getBootstrap().getResourceStream(resource)) {
          if (stream == null)
            continue;
          Files.createDirectories(file.getParent());
          Files.copy(stream, file);
        }
      }
    } catch (IOException e) {
      throw new FileAccessException("Failed to copy default resources", e);
    }
    if (Files.isDirectory(directory))
      load(directory);
    else
      replaceAll(map -> {});
  }

  /**
   * Gets a typed value from the specified file and key path.
   *
   * @param file the file name without its extension
   * @param path the dot-separated key path
   * @param type the expected value type
   * @param fallback the value returned when the key is missing or has a different type
   * @param <V> the expected value type
   * @return the value, or the fallback when unavailable
   */
  public <V> V get(final String file, final String path, final Class<V> type, final V fallback) {
    final T root = get(file);
    if (root == null)
      return fallback;
    final Object value = extract(root, path);
    if (value == null)
      return fallback;
    if (!type.isInstance(value)) {
      plugin.getBootstrap().getPluginLogger().severe("Type mismatch for \"" + path + "\" in " + file + getExtension() + ": expected " + type.getSimpleName() + ", got " + value.getClass().getSimpleName());
      return fallback;
    }
    return type.cast(value);
  }

  protected abstract T parse(Reader reader) throws IOException;

  protected abstract SyncResult sync(T template, T user, Set<String> dynamic);

  protected abstract void write(Writer writer, T root) throws IOException;

  protected abstract Object extract(T root, String path);

  private T read(final Path file) throws IOException {
    try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
      return parse(reader);
    }
  }

  private void save(final Path file, final T root) throws IOException {
    final Path temp = file.resolveSibling(file.getFileName() + ".tmp");
    try {
      try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
        write(writer, root);
      }
      Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE);
    } catch (IOException | RuntimeException e) {
      try {
        Files.deleteIfExists(temp);
      } catch (IOException cleanup) {
        e.addSuppressed(cleanup);
      }
      throw e;
    }
  }

  public record SyncResult(List<String> added, List<String> extra) {
    public boolean dirty() {
      return !added.isEmpty();
    }
  }
}
