package me.ruasus.lrcore.common.external.storage.file.json;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.file.PureFileManager;

public final class JSONManager extends PureFileManager {
  public JSONManager(final LRPlugin plugin) {
    super(plugin);
  }

  @Override
  public String getExtension() {
    return "json";
  }

  @Override
  protected Map<String, Object> parse(final Reader reader) throws IOException {
    final JsonReader json = new JsonReader(reader);
    json.setLenient(false);

    try {
      if (json.peek() != JsonToken.BEGIN_OBJECT)
        throw new IOException("JSON root must be an object.");

      final Map<String, Object> root = readObject(json);
      if (json.peek() != JsonToken.END_DOCUMENT)
        throw new IOException("Unexpected content after the JSON root.");

      return root;
    } catch (IllegalStateException | NumberFormatException e) {
      throw new IOException("Invalid JSON content.", e);
    }
  }

  @Override
  protected void write(final Path file, final Map<String, Object> root) throws IOException {
    final JsonObject content = toObject(root);
    final Path parent = file.getParent();
    if (parent != null)
      Files.createDirectories(parent);

    try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
      gson().toJson(content, writer);
    }
  }

  private static Map<String, Object> readObject(final JsonReader json) throws IOException {
    final Map<String, Object> result = new LinkedHashMap<>();
    final Set<String> keys = new HashSet<>();

    json.beginObject();
    while (json.hasNext()) {
      final String key = json.nextName();
      if (!keys.add(key))
        throw new IOException("Duplicate JSON key: " + key);
      result.put(key, readValue(json));
    }
    json.endObject();

    return result;
  }

  private static List<Object> readArray(final JsonReader json) throws IOException {
    final List<Object> result = new ArrayList<>();

    json.beginArray();
    while (json.hasNext())
      result.add(readValue(json));
    json.endArray();

    return result;
  }

  private static Object readValue(final JsonReader json) throws IOException {
    return switch (json.peek()) {
      case BEGIN_OBJECT -> readObject(json);
      case BEGIN_ARRAY -> readArray(json);
      case STRING -> json.nextString();
      case NUMBER -> readNumber(json.nextString());
      case BOOLEAN -> json.nextBoolean();
      case NULL -> {
        json.nextNull();
        yield null;
      }
      default -> throw new IOException("Unexpected JSON token: " + json.peek());
    };
  }

  private static Number readNumber(final String value) throws IOException {
    try {
      if (value.indexOf('.') >= 0 || value.indexOf('e') >= 0 || value.indexOf('E') >= 0) {
        final double number = Double.parseDouble(value);
        if (!Double.isFinite(number))
          throw new NumberFormatException("Non-finite number");
        return number;
      }
      return Long.parseLong(value);
    } catch (NumberFormatException e) {
      throw new IOException("Unsupported JSON number: " + value, e);
    }
  }

  private static JsonObject toObject(final Map<String, Object> source) throws IOException {
    final JsonObject result = new JsonObject();
    for (final Map.Entry<String, Object> entry : source.entrySet())
      result.add(entry.getKey(), toElement(entry.getValue()));
    return result;
  }

  private static JsonElement toElement(final Object value) throws IOException {
    if (value == null)
      return JsonNull.INSTANCE;
    if (value instanceof String string)
      return new JsonPrimitive(string);
    if (value instanceof Boolean bool)
      return new JsonPrimitive(bool);
    if (value instanceof Number number) {
      if (number instanceof Double || number instanceof Float) {
        if (!Double.isFinite(number.doubleValue()))
          throw new IOException("JSON numbers must be finite.");
      }
      return new JsonPrimitive(number);
    }
    if (value instanceof Map<?, ?> mapping)
      return toObject(toStringMap(mapping));
    if (value instanceof List<?> list) {
      final JsonArray result = new JsonArray();
      for (final Object element : list)
        result.add(toElement(element));
      return result;
    }

    throw new IOException("Unsupported JSON value type: " + value.getClass().getName());
  }

  private static Map<String, Object> toStringMap(final Map<?, ?> source) throws IOException {
    final Map<String, Object> result = new LinkedHashMap<>();
    for (final Map.Entry<?, ?> entry : source.entrySet()) {
      if (!(entry.getKey() instanceof String key))
        throw new IOException("JSON object keys must be strings.");
      result.put(key, entry.getValue());
    }
    return result;
  }

  private static Gson gson() {
    return new GsonBuilder()
        .setPrettyPrinting()
        .disableHtmlEscaping()
        .create();
  }
}
