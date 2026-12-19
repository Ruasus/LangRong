package me.ruasus.lrcore.common.external.storage.file;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
   * Provides additional bundled resources to load for this manager.
   *
   * @return resource names, or {@code null} if none are provided
   */
  protected String[] provideDefaultResources() {
    return null;
  }

  /**
   * Reconciles {@code user} against {@code template} in place: keys missing from
   * {@code user} are restored at their template position, keys whose value type no
   * longer matches the template are reset to the template default, and keys present
   * in {@code user} but absent from {@code template} are left untouched and reported.
   *
   * @param name the file name without extension, used to resolve dynamic key exemptions
   * @param fileName the full file name, used only for log messages
   * @param template the bundled template structure
   * @param user the user-provided structure, reconciled in place
   * @return {@code true} if any key was added or reset
   */
  protected final boolean sync(final String name, final String fileName, final Map<String, Object> template, final Map<String, Object> user) {
    final Map<String, Set<String>> dynamicKeys = plugin.provideDynamicKeys();
    final Set<String> dynamic = dynamicKeys == null ? null : dynamicKeys.get(name);
    return sync("", template, user, dynamic, fileName);
  }

  @SuppressWarnings("unchecked")
  private boolean sync(final String prefix, final Map<String, Object> template, final Map<String, Object> user, final Set<String> dynamic, final String fileName) {
    boolean dirty = false;
    final Map<String, Object> merged = new LinkedHashMap<>();
    for (final Map.Entry<String, Object> entry : template.entrySet()) {
      final String key = entry.getKey();
      final String path = prefix.isEmpty() ? key : prefix + "." + key;
      final Object expected = entry.getValue();
      if (!user.containsKey(key)) {
        if (skipped(dynamic, path))
          continue;
        merged.put(key, expected);
        dirty = true;
        plugin.getBootstrap().getPluginLogger().info("Added missing key \"" + path + "\" in " + fileName);
        continue;
      }
      final Object actual = user.get(key);
      if (expected instanceof Map<?, ?> && actual instanceof Map<?, ?>) {
        final Map<String, Object> child = (Map<String, Object>) actual;
        dirty |= sync(path, (Map<String, Object>) expected, child, dynamic, fileName);
        merged.put(key, child);
        continue;
      }
      if (!compatible(expected, actual)) {
        merged.put(key, expected);
        dirty = true;
        plugin.getBootstrap().getPluginLogger().severe("Reset invalid key \"" + path + "\" in " + fileName);
        continue;
      }
      merged.put(key, actual);
    }
    for (final Map.Entry<String, Object> entry : user.entrySet()) {
      final String key = entry.getKey();
      if (template.containsKey(key))
        continue;
      merged.put(key, entry.getValue());
      final String path = prefix.isEmpty() ? key : prefix + "." + key;
      if (!skipped(dynamic, path))
        plugin.getBootstrap().getPluginLogger().warn("Unknown key \"" + path + "\" in " + fileName);
    }
    user.clear();
    user.putAll(merged);
    return dirty;
  }

  private static boolean skipped(final Set<String> dynamic, final String path) {
    return dynamic != null && dynamic.stream().anyMatch(item -> item.isEmpty() || path.equals(item) || path.startsWith(item + "."));
  }

  private static boolean compatible(final Object expected, final Object actual) {
    if (expected instanceof Map<?, ?>)
      return actual instanceof Map<?, ?>;
    if (expected instanceof List<?>)
      return actual instanceof List<?>;
    if (expected instanceof Number)
      return actual instanceof Number;
    if (expected instanceof Boolean)
      return actual instanceof Boolean;
    if (expected instanceof String)
      return actual instanceof String;
    return expected == null ? actual == null : expected.getClass().equals(actual.getClass());
  }
}