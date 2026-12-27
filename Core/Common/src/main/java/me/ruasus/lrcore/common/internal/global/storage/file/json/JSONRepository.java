package me.ruasus.lrcore.common.internal.global.storage.file.json;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import me.ruasus.lrcore.common.external.storage.Repository;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.StorageException;
import me.ruasus.lrcore.common.internal.global.storage.SchemaValidator;

final class JSONRepository<K, V> implements Repository<K, V> {
  private static final Gson GSON = new Gson();

  private final JSONFile file;
  private final ReentrantLock lock;
  private final Schema<K, V> schema;

  JSONRepository(final JSONFile file, final ReentrantLock lock, final Schema<K, V> schema) {
    this.file = file;
    this.lock = lock;
    this.schema = schema;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Optional<V> find(final K key) {
    lock.lock();
    try {
      final JsonElement row = table(file.read()).get(keyString(getKeyValues(key)));
      if (row == null)
        return Optional.empty();
      if (!row.isJsonObject())
        throw new StorageException("Invalid JSON row in schema: " + schema.name(), null);
      return Optional.of(decode(row.getAsJsonObject()));
    } finally {
      lock.unlock();
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<V> findAll() {
    lock.lock();
    try {
      final List<V> values = new ArrayList<>();
      for (final Map.Entry<String, JsonElement> entry : table(file.read()).entrySet()) {
        if (!entry.getValue().isJsonObject())
          throw new StorageException("Invalid JSON row in schema: " + schema.name(), null);
        values.add(decode(entry.getValue().getAsJsonObject()));
      }
      return values;
    } finally {
      lock.unlock();
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean insertIfAbsent(final V value) {
    lock.lock();
    try {
      final Map<String, Object> values = encode(value);
      final String key = keyString(getKeyValues(values));
      final JsonObject root = copyObject(file.read());
      final JsonObject table = copyObject(table(root));
      if (table.has(key))
        return false;
      table.add(key, toRow(values));
      root.add(schema.name(), table);
      file.write(root);
      return true;
    } finally {
      lock.unlock();
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void upsert(final V value) {
    lock.lock();
    try {
      final Map<String, Object> values = encode(value);
      final String key = keyString(getKeyValues(values));
      final JsonObject root = copyObject(file.read());
      final JsonObject table = copyObject(table(root));
      table.add(key, toRow(values));
      root.add(schema.name(), table);
      file.write(root);
    } finally {
      lock.unlock();
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean update(final K key, final Predicate<V> condition, final UnaryOperator<V> updater) {
    lock.lock();
    try {
      final Optional<V> current = find(key);
      if (current.isEmpty() || !condition.test(current.get()))
        return false;
      final Map<String, Object> previous = encode(current.get());
      final Map<String, Object> updated = encode(updater.apply(current.get()));
      final Schema.Key keyValues = getKeyValues(key);
      if (!keyValues.equals(getKeyValues(previous)) || !keyValues.equals(getKeyValues(updated)))
        throw new IllegalArgumentException("An update cannot change primary key values: " + schema.name());
      if (previous.equals(updated))
        return true;
      final JsonObject root = copyObject(file.read());
      final JsonObject table = copyObject(table(root));
      table.add(keyString(keyValues), toRow(updated));
      root.add(schema.name(), table);
      file.write(root);
      return true;
    } finally {
      lock.unlock();
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void delete(final K key) {
    lock.lock();
    try {
      final JsonObject root = copyObject(file.read());
      final JsonObject table = copyObject(table(root));
      if (table.remove(keyString(getKeyValues(key))) == null)
        return;
      root.add(schema.name(), table);
      file.write(root);
    } finally {
      lock.unlock();
    }
  }

  private JsonObject copyObject(final JsonObject source) {
    final JsonObject copy = new JsonObject();
    source.entrySet().forEach(entry -> copy.add(entry.getKey(), entry.getValue()));
    return copy;
  }

  private JsonObject table(final JsonObject root) {
    final JsonElement table = root.get(schema.name());
    if (table == null)
      return new JsonObject();
    if (!table.isJsonObject())
      throw new StorageException("Invalid JSON table in schema: " + schema.name(), null);
    return table.getAsJsonObject();
  }

  private Map<String, Object> encode(final V value) {
    return SchemaValidator.validateValues(schema, schema.encode(value));
  }

  private Schema.Key getKeyValues(final Map<String, Object> values) {
    final List<Object> keys = schema.keyColumns().stream().map(values::get).toList();
    if (keys.stream().anyMatch(Objects::isNull))
      throw new IllegalArgumentException("JSON primary keys cannot be null: " + schema.name());
    return new Schema.Key(keys);
  }

  private Schema.Key getKeyValues(final K key) {
    return SchemaValidator.validateKey(schema, schema.encodeKey(key));
  }

  private JsonObject toRow(final Map<String, Object> values) {
    final JsonObject row = new JsonObject();
    for (final Schema.Column column : schema.columns())
      row.add(column.name(), toElement(values.get(column.name()), column.type()));
    return row;
  }

  private V decode(final JsonObject row) {
    final Map<String, Object> values = new LinkedHashMap<>();
    for (final Schema.Column column : schema.columns())
      values.put(column.name(), fromElement(column.type(), row.get(column.name())));
    return schema.decode(values);
  }

  private String keyString(final Schema.Key key) {
    return GSON.toJson(key.values());
  }

  private JsonElement toElement(final Object value, final Class<?> type) {
    if (value == null)
      return JsonNull.INSTANCE;
    if (type == UUID.class && value instanceof UUID uuid)
      return new JsonPrimitive(uuid.toString());
    if (type == String.class && value instanceof String string)
      return new JsonPrimitive(string);
    if (type == Boolean.class && value instanceof Boolean bool)
      return new JsonPrimitive(bool);
    if (type == Integer.class && value instanceof Integer number)
      return new JsonPrimitive(number);
    if (type == Long.class && value instanceof Long number)
      return new JsonPrimitive(number);
    throw new IllegalArgumentException("Unsupported JSON value for column type: " + type.getName());
  }

  private Object fromElement(final Class<?> type, final JsonElement element) {
    if (element == null || element.isJsonNull())
      return null;
    if (type == UUID.class)
      return UUID.fromString(element.getAsString());
    if (type == Integer.class)
      return element.getAsInt();
    if (type == Long.class)
      return element.getAsLong();
    if (type == Boolean.class)
      return element.getAsBoolean();
    if (type == String.class)
      return element.getAsString();
    throw new IllegalArgumentException("Unsupported JSON column type: " + type.getName());
  }
}
