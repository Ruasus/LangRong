package me.ruasus.lrcore.common.external.plugin.config.json;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import me.ruasus.lrcore.common.external.format.JSONFormat;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.FileAccessException;
import me.ruasus.lrcore.common.external.plugin.config.PureConfigManager;

public final class JSONConfigManager extends PureConfigManager<JsonObject> {
  /**
   * Creates a manager and loads the discovered files.
   *
   * @param plugin the plugin whose files are managed
   * @param files the files discovered in the plugin data directory
   * @throws FileAccessException if an I/O error occurs while loading files
   */
  public JSONConfigManager(final LRPlugin plugin, final List<Path> files) {
    super(plugin, ".json", files);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected JsonObject load(final Reader reader) throws IOException {
    return JSONFormat.load(reader);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected SyncResult sync(final JsonObject template, final JsonObject user, final Set<String> dynamic) {
    final List<String> added = new ArrayList<>();
    final List<String> extra = new ArrayList<>();
    sync("", template, user, dynamic, added, extra);
    return new SyncResult(added, extra);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected void dump(final Writer writer, final JsonObject root) throws IOException {
    JSONFormat.dump(writer, root);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected Map<String, Object> leaves(final JsonObject root) {
    final Map<String, Object> result = new HashMap<>();
    collect("", root, result);
    return Map.copyOf(result);
  }

  private void collect(final String prefix, final JsonObject object, final Map<String, Object> result) {
    for (final Map.Entry<String, JsonElement> entry : object.entrySet()) {
      final String path = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
      final JsonElement element = entry.getValue();
      if (element instanceof JsonObject child) {
        collect(path, child, result);
        continue;
      }
      if (!element.isJsonPrimitive())
        continue;
      final JsonPrimitive primitive = element.getAsJsonPrimitive();
      if (primitive.isBoolean())
        result.put(path, primitive.getAsBoolean());
      else if (primitive.isNumber())
        result.put(path, primitive.getAsNumber());
      else
        result.put(path, primitive.getAsString());
    }
  }

  private void sync(final String prefix, final JsonObject template, final JsonObject user, final Set<String> dynamic, final List<String> added, final List<String> extra) {
    final List<String> keys = new ArrayList<>(user.keySet());
    final Map<String, JsonElement> inserted = new HashMap<>();
    int anchor = -1;
    for (final Map.Entry<String, JsonElement> def : template.entrySet()) {
      final String name = def.getKey();
      final String path = prefix.isEmpty() ? name : prefix + "." + name;
      final int index = keys.indexOf(name);
      if (index >= 0) {
        anchor = index;
        if (def.getValue() instanceof JsonObject child && user.get(name) instanceof JsonObject target)
          sync(path, child, target, dynamic, added, extra);
        continue;
      }
      if (isDynamic(dynamic, path))
        continue;
      anchor++;
      keys.add(anchor, name);
      inserted.put(name, def.getValue().deepCopy());
      added.add(path);
    }
    for (final String key : user.keySet()) {
      if (template.has(key))
        continue;
      final String path = prefix.isEmpty() ? key : prefix + "." + key;
      if (!isDynamic(dynamic, path))
        extra.add(path);
    }
    if (inserted.isEmpty())
      return;
    final Map<String, JsonElement> values = new HashMap<>(inserted);
    for (final String key : user.keySet())
      values.put(key, user.get(key));
    for (final String key : new ArrayList<>(user.keySet()))
      user.remove(key);
    for (final String key : keys)
      user.add(key, values.get(key));
  }
}