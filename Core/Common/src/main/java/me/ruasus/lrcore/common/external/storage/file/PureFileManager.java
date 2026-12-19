package me.ruasus.lrcore.common.external.storage.file;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public abstract class PureFileManager extends MapManager<String, Map<String, Object>> {
  private final LRPlugin plugin;

  protected PureFileManager(final LRPlugin plugin) {
    this.plugin = plugin;
  }

  /**
   * Returns the file extension handled by this manager.
   *
   * @return the file extension
   */
  protected abstract String getExtension();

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
   * Provides additional bundled resources to load for this manager.
   *
   * @return resource names, or {@code null} if none are provided
   */
  protected String[] provideDefaultResources() {
    return null;
  }

  /**
   * Loads or reloads the specified files from the plugin data directory.
   *
   * @param names file names without extensions
   * @throws IOException if a file cannot be read or parsed
   */
  @SuppressWarnings("unchecked")
  public synchronized void reload(final String... names) throws IOException {
    final Set<String> targets = new LinkedHashSet<>(Arrays.asList(names));
    if (targets.isEmpty()) {
      final String suffix = "." + getExtension();
      final String[] resources = plugin.provideResources();
      if (resources != null)
        for (final String resource : resources)
          if (resource.endsWith(suffix))
            targets.add(resource.substring(0, resource.length() - suffix.length()));
      final String[] defaults = provideDefaultResources();
      if (defaults != null)
        targets.addAll(Arrays.asList(defaults));
    }
    final Path directory = plugin.getBootstrap().getDataDirectory();
    for (final String name : targets) {
      final String fileName = name + "." + getExtension();
      final byte[] bundled;
      try (InputStream resource = plugin.getBootstrap().getResourceStream(fileName)) {
        if (resource == null)
          continue;
        bundled = resource.readAllBytes();
      }
      final String bundledText = new String(bundled, StandardCharsets.UTF_8);
      final Map<String, Object> template = parse(new StringReader(bundledText));
      if (template == null)
        throw new IllegalStateException("Invalid bundled template: " + fileName);
      final Path file = directory.resolve(fileName);
      Map<String, Object> user = null;
      if (Files.exists(file)) {
        final String content = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        try {
          user = parse(new StringReader(content));
        } catch (IOException e) {
          user = null;
        }
        if (user == null) {
          final Path broken = Backup.migrate(file, "broken");
          plugin.getBootstrap().getPluginLogger().severe("Corrupted " + fileName + " backed up and reset: " + broken);
        }
      }
      if (user == null) {
        Files.createDirectories(file.getParent());
        Files.write(file, bundled);
        user = parse(new StringReader(bundledText));
      }
      final Set<String> dynamic = plugin.provideDynamicKeys() == null ? null : plugin.provideDynamicKeys().get(name);
      boolean dirty = false;
      final Deque<Object[]> pending = new ArrayDeque<>();
      pending.push(new Object[]{"", template, user});
      while (!pending.isEmpty()) {
        final Object[] frame = pending.pop();
        final String prefix = (String) frame[0];
        final Map<String, Object> source = (Map<String, Object>) frame[1];
        final Map<String, Object> target = (Map<String, Object>) frame[2];
        for (final Map.Entry<String, Object> entry : source.entrySet()) {
          final String path = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
          if (!target.containsKey(entry.getKey())) {
            final boolean skipped = dynamic != null && dynamic.stream().anyMatch(item -> item.isEmpty() || path.equals(item) || path.startsWith(item + "."));
            if (skipped)
              continue;
            target.put(entry.getKey(), entry.getValue());
            dirty = true;
            plugin.getBootstrap().getPluginLogger().info("Added missing key \"" + path + "\" in " + fileName);
            continue;
          }
          if (entry.getValue() instanceof Map<?, ?> child && target.get(entry.getKey()) instanceof Map<?, ?> existing)
            pending.push(new Object[]{path, child, existing});
        }
        for (final String key : target.keySet()) {
          if (source.containsKey(key))
            continue;
          final String path = prefix.isEmpty() ? key : prefix + "." + key;
          final boolean skipped = dynamic != null && dynamic.stream().anyMatch(item -> item.isEmpty() || path.equals(item) || path.startsWith(item + "."));
          if (!skipped)
            plugin.getBootstrap().getPluginLogger().warn("Unknown key \"" + path + "\" in " + fileName);
        }
      }
      if (dirty)
        write(file, user);
      put(name, user);
    }
  }

  public synchronized void loadAll(final String directory) throws IOException {
    final String prefix = directory.isEmpty() ? "" : directory + "/";
    final Path base = plugin.getBootstrap().getDataDirectory().resolve(directory);
    final Map<String, Map<String, Object>> loaded = new HashMap<>();
    if (Files.exists(base))
      loadDirectory(base, prefix, loaded);
    putAll(loaded);
    removeIf(key -> key.startsWith(prefix) && !loaded.containsKey(key));
  }

  /**
   * Saves the cached contents of the specified files to the plugin data directory.
   *
   * @param names file names without extensions
   * @throws IOException if a file cannot be written
   */
  public synchronized void save(final String... names) throws IOException {
    final Path directory = plugin.getBootstrap().getDataDirectory();
    for (final String name : names) {
      final Map<String, Object> root = get(name);
      if (root == null)
        throw new IllegalStateException("Not loaded: " + name);
      write(directory.resolve(name + "." + getExtension()), root);
    }
  }

  private void loadDirectory(final Path directory, final String prefix, final Map<String, Map<String, Object>> loaded) throws IOException {
    final String suffix = "." + getExtension();
    final List<Path> children;
    try (Stream<Path> stream = Files.list(directory)) {
      children = stream.toList();
    }
    for (final Path child : children) {
      final String name = prefix + child.getFileName();
      if (Files.isDirectory(child)) {
        loadDirectory(child, name + "/", loaded);
        continue;
      }
      if (!name.endsWith(suffix))
        continue;
      final String content = new String(Files.readAllBytes(child), StandardCharsets.UTF_8);
      Map<String, Object> node;
      try {
        node = parse(new StringReader(content));
      } catch (IOException e) {
        node = null;
      }
      if (node == null) {
        final Path broken = Backup.migrate(child, "broken");
        plugin.getBootstrap().getPluginLogger().severe("Corrupted " + name + " backed up and skipped: " + broken);
        continue;
      }
      loaded.put(name.substring(0, name.length() - suffix.length()), node);
    }
  }
}

// Nếu path là file, load file, nếu là dir, duyệt vào trong (có đệ quy)
// Nếu file hỏng, backup, template mới
// Nếu type sai, invalid để runtime nơi dùng nó raise lỗi (hoặc severe rồi dùng default), bắt user tự vào yml|json sửa (vì hầu hết case là do nó nghịch ngu)
// Nếu thừa key, warn (không tự xóa)
// Nếu thiếu key, dump lại vào đúng vị trí theo template (ví dụ key a b c mà bất key b thì dump vào a b c chứ không phải a c b, nếu giữ được comment nhưu dump thì càng tốt)