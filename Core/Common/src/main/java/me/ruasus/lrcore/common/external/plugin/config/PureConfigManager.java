package me.ruasus.lrcore.common.external.plugin.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;

import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.logging.PluginLogger;

public abstract class PureConfigManager<T> extends MapManager<String, PureConfigManager.Snapshot<T>> implements FileManager {
  private final LRPlugin plugin;

  /**
   * Creates a file manager and loads the supplied files.
   *
   * @param plugin the plugin whose files are managed
   * @param files the files discovered in the plugin data directory
   * @throws FileAccessException if an I/O error occurs while loading files
   */
  public PureConfigManager(final LRPlugin plugin, final List<Path> files) {
    this.plugin = plugin;
    load(files);
  }

  /**
   * Loads the specified files into this manager.
   *
   * @param files the files to load
   * @throws FileAccessException if an I/O error occurs
   */
  public final void load(final List<Path> files) {
    final Path directory = plugin.getBootstrap().getDataDirectory();
    final PluginLogger logger = plugin.getBootstrap().getPluginLogger();
    final Map<String, Set<String>> dynamicKeys = plugin.provideDynamicKeys();
    final String extension = getExtension();
    for (final Path file : files) {
      if (!Files.isRegularFile(file) || !file.toString().endsWith(extension))
        continue;
      final String relative = directory.relativize(file).toString().replace(file.getFileSystem().getSeparator(), "/");
      final String name = relative.substring(0, relative.length() - extension.length());
      final Snapshot<T> previous = get(name);
      try {
        final T template;
        try (InputStream resource = plugin.getBootstrap().getResourceStream(relative)) {
          template = resource == null ? null : load(new InputStreamReader(resource, StandardCharsets.UTF_8));
        }
        T user = read(file);
        if (user == null) {
          if (previous != null) {
            logger.severe("Invalid configuration; keeping previous in-memory values: " + relative);
            continue;
          }
          if (template == null) {
            logger.severe("Corrupted file skipped, no bundled template: " + relative);
            continue;
          }
          Backup.migrate(file, "broken");
          user = template;
          save(file, user);
          logger.severe("Corrupted file backed up and restored from template: " + relative);
        } else if (template != null) {
          final SyncResult result = sync(template, user, dynamicKeys.getOrDefault(relative, Set.of()));
          for (final String key : result.added())
            logger.info("Added missing key \"" + key + "\" in " + relative);
          for (final String key : result.extra())
            logger.warn("Unknown key \"" + key + "\" in " + relative);
          if (result.dirty())
            save(file, user);
        }
        put(name, new Snapshot<>(user, leaves(user)));
      } catch (IOException | RuntimeException e) {
        logger.severe("Failed to load configuration; keeping previous in-memory values: " + relative + ": " + e.getMessage());
      }
    }
  }

  /**
   * Loads files from the specified path into this manager.
   *
   * @param path the file or directory to load
   * @throws FileAccessException if an I/O error occurs
   */
  public void load(final Path path) throws FileAccessException {
    final List<Path> files;
    try (Stream<Path> stream = Files.walk(path)) {
      files = stream.toList();
    } catch (IOException e) {
      throw new FileAccessException("Failed to load " + path, e);
    }
    load(files);
  }

  /**
   * Reloads files from the plugin data directory.
   *
   * @throws FileAccessException if an I/O error occurs while loading files
   */
  public void reload() throws FileAccessException {
    final Path directory = plugin.getBootstrap().getDataDirectory();
    final String extension = getExtension();
    if (Files.isDirectory(directory))
      load(directory);
    removeIf(name -> !Files.exists(directory.resolve(name + extension)));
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
    final Snapshot<T> snapshot = get(file);
    if (snapshot == null)
      return fallback;
    final Object value = snapshot.leaves().get(path);
    if (value == null)
      return fallback;
    if (!type.isInstance(value)) {
      plugin.getBootstrap().getPluginLogger().severe("Type mismatch for \"" + path + "\" in " + file + getExtension() + ": expected " + type.getSimpleName() + ", got " + value.getClass().getSimpleName());
      return fallback;
    }
    return type.cast(value);
  }

  protected abstract T load(Reader reader) throws IOException;

  protected abstract SyncResult sync(T template, T user, Set<String> dynamic);

  protected abstract void dump(Writer writer, T root) throws IOException;

  protected abstract Map<String, Object> leaves(T root);

  protected static boolean isDynamic(final Set<String> dynamic, final String path) {
    if (dynamic.isEmpty())
      return false;
    if (dynamic.contains(""))
      return true;
    int index = path.indexOf('.');
    while (index >= 0) {
      if (dynamic.contains(path.substring(0, index)))
        return true;
      index = path.indexOf('.', index + 1);
    }
    return dynamic.contains(path);
  }

  private T read(final Path file) throws IOException {
    try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
      return load(reader);
    }
  }

  private void save(final Path file, final T root) throws IOException {
    final Path temp = file.resolveSibling(file.getFileName() + ".tmp");
    try {
      try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
        dump(writer, root);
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

  static List<Factory> factories(final LRPlugin plugin) {
    return List.of(
      new Factory(JSONConfigManager.class, ".json", files -> new JSONConfigManager(plugin, files)),
      new Factory(YAMLConfigManager.class, ".yml", files -> new YAMLConfigManager(plugin, files))
    );
  }

  record Factory(
    Class<? extends PureConfigManager<?>> type,
    String extension,
    Function<List<Path>, PureConfigManager<?>> creator
  ) {
    boolean matches(final Path file) {
      return file.getFileName().toString().endsWith(extension);
    }

    PureConfigManager<?> create(final List<Path> files) {
      return creator.apply(files);
    }
  }

  public record Snapshot<R>(R root, Map<String, Object> leaves) {
  }

  public record SyncResult(List<String> added, List<String> extra) {
    public boolean dirty() {
      return !added.isEmpty();
    }
  }
}
