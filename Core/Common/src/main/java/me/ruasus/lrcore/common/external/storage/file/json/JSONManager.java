package me.ruasus.lrcore.common.external.storage.file.json;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonParser;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.file.FileAccessException;
import me.ruasus.lrcore.common.external.storage.file.PureFileManager;

public final class JSONManager extends PureFileManager<JsonObject> {
  /**
   * Creates a manager and loads the discovered files.
   *
   * @param plugin the plugin whose files are managed
   * @param files the files discovered in the plugin data directory
   * @throws FileAccessException if an I/O error occurs while loading files
   */
  public JSONManager(final LRPlugin plugin, final List<Path> files) throws FileAccessException {
    super(plugin, files);
  }

  @Override
  public String getExtension() {
    return ".json";
  }

  @Override
  protected JsonObject parse(final Reader reader) throws IOException {
    try {
      final JsonElement root = JsonParser.parseReader(reader);
      return root.isJsonObject() ? root.getAsJsonObject() : null;
    } catch (JsonIOException e) {
      throw e.getCause() instanceof IOException io ? io : new IOException(e);
    } catch (JsonParseException e) {
      return null;
    }
  }

  @Override
  protected SyncResult sync(final JsonObject template, final JsonObject user, final Set<String> dynamic) {
    final List<String> added = new ArrayList<>();
    final List<String> extra = new ArrayList<>();
    sync("", template, user, dynamic, added, extra);
    return new SyncResult(added, extra);
  }

  @Override
  protected void write(final Writer writer, final JsonObject root) throws IOException {
    try {
      new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(root, writer);
    } catch (JsonIOException e) {
      throw e.getCause() instanceof IOException io ? io : new IOException(e);
    }
  }

  @Override
  protected Object extract(final JsonObject root, final String path) {
    JsonElement element = root;
    for (final String part : path.split("\\.")) {
      if (!(element instanceof JsonObject object) || !object.has(part))
        return null;
      element = object.get(part);
    }
    if (element == null || element.isJsonNull() || !element.isJsonPrimitive())
      return null;
    final JsonPrimitive primitive = element.getAsJsonPrimitive();
    if (primitive.isBoolean())
      return primitive.getAsBoolean();
    if (primitive.isNumber())
      return primitive.getAsNumber();
    return primitive.getAsString();
  }

  private void sync(final String prefix, final JsonObject template, final JsonObject user, final Set<String> dynamic, final List<String> added, final List<String> extra) {
    final Predicate<String> dynamicPath = path -> {
      if (dynamic == null)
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
    };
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
      if (dynamicPath.test(path))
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
      if (!dynamicPath.test(path))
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
