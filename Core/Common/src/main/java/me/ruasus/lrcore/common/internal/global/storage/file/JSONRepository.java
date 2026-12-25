package me.ruasus.lrcore.common.internal.global.storage.file;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import me.ruasus.lrcore.common.external.storage.Repository;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.StorageException;

final class JSONRepository<K, V> implements Repository<K, V> {
  private static final Gson GSON = new Gson();

  private final JSONFile file;
  private final Schema<K, V> schema;
  private final List<String> keyColumns;
  private final Map<String, Class<?>> columnTypes = new LinkedHashMap<>();

  JSONRepository(final JSONFile file, final Schema<K, V> schema) {
    this.file = file;
    this.schema = schema;
    if (schema.name() == null || schema.name().isBlank())
      throw new StorageException("Invalid JSON schema name.", new IllegalArgumentException("Schema name cannot be blank."));
    for (final Schema.Column column : schema.columns())
      columnTypes.put(column.name(), column.type());
    this.keyColumns = List.copyOf(schema.keyColumns());
    if (keyColumns.isEmpty() || !columnTypes.keySet().containsAll(keyColumns))
      throw new StorageException("Invalid JSON schema keys: " + schema.name(), new IllegalArgumentException("Key columns must exist in the schema."));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Optional<V> find(final K key) {
    final Schema.Key encodedKey = encodeKey(key);
    return file.read(schema.name(), rows -> {
      final int index = findIndex(rows, encodedKey, -1);
      return index < 0 ? Optional.empty() : Optional.ofNullable(decode(objectAt(rows, index)));
    });
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<V> findAll() {
    return file.read(schema.name(), rows -> {
      final List<V> result = new ArrayList<>(rows.size());
      for (final JsonElement element : rows)
        result.add(decode(object(element)));
      return List.copyOf(result);
    });
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean insertIfAbsent(final V value) {
    final JsonObject row = encode(value);
    validateKey(row);
    return file.write(schema.name(), rows -> {
      if (findIndex(rows, row, -1) >= 0)
        return false;
      rows.add(row);
      return true;
    });
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void upsert(final V value) {
    final JsonObject row = encode(value);
    validateKey(row);
    file.write(schema.name(), rows -> {
      final int index = findIndex(rows, row, -1);
      if (index < 0)
        rows.add(row);
      else
        rows.set(index, row);
      return null;
    });
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean update(final K key, final Predicate<V> condition, final UnaryOperator<V> updater) {
    final Schema.Key encodedKey = encodeKey(key);
    return file.write(schema.name(), rows -> {
      final int index = findIndex(rows, encodedKey, -1);
      if (index < 0)
        return false;
      final V current = decode(objectAt(rows, index));
      if (!condition.test(current))
        return false;
      final JsonObject updated = encode(updater.apply(current));
      validateKey(updated);
      if (findIndex(rows, updated, index) >= 0)
        throw new StorageException("Duplicate JSON storage key: " + schema.name(), new IllegalStateException("The updated key already exists."));
      rows.set(index, updated);
      return true;
    });
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void delete(final K key) {
    final Schema.Key encodedKey = encodeKey(key);
    file.write(schema.name(), rows -> {
      final int index = findIndex(rows, encodedKey, -1);
      if (index >= 0)
        rows.remove(index);
      return null;
    });
  }

  private JsonObject encode(final V value) {
    final Map<String, Object> values = schema.encode(value);
    if (values == null)
      throw new StorageException("Failed to encode JSON storage value: " + schema.name(), new IllegalStateException("Schema returned null."));
    final JsonObject row = new JsonObject();
    values.forEach((name, item) -> row.add(name, GSON.toJsonTree(item)));
    return row;
  }

  private V decode(final JsonObject row) {
    final Map<String, Object> values = new LinkedHashMap<>();
    for (final Map.Entry<String, Class<?>> column : columnTypes.entrySet()) {
      final JsonElement element = row.get(column.getKey());
      values.put(column.getKey(), element == null || element.isJsonNull() ? null : GSON.fromJson(element, column.getValue()));
    }
    return schema.decode(values);
  }

  private Schema.Key encodeKey(final K key) {
    final Schema.Key encoded = schema.encodeKey(key);
    if (encoded == null || encoded.values().size() != keyColumns.size() || encoded.values().contains(null))
      throw new StorageException("Invalid JSON storage key: " + schema.name(), new IllegalArgumentException("Key values must match key columns and cannot be null."));
    return encoded;
  }

  private void validateKey(final JsonObject row) {
    for (final String column : keyColumns) {
      final JsonElement value = row.get(column);
      if (value == null || value.isJsonNull())
        throw new StorageException("Invalid JSON storage key: " + schema.name(), new IllegalArgumentException("Key columns cannot be null."));
    }
  }

  private int findIndex(final JsonArray rows, final Schema.Key key, final int excluded) {
    for (int i = 0; i < rows.size(); i++) {
      if (i == excluded)
        continue;
      final JsonObject row = objectAt(rows, i);
      boolean matches = true;
      for (int j = 0; j < keyColumns.size(); j++) {
        if (!GSON.toJsonTree(key.values().get(j)).equals(row.get(keyColumns.get(j)))) {
          matches = false;
          break;
        }
      }
      if (matches)
        return i;
    }
    return -1;
  }

  private int findIndex(final JsonArray rows, final JsonObject key, final int excluded) {
    for (int i = 0; i < rows.size(); i++) {
      if (i == excluded)
        continue;
      final JsonObject row = objectAt(rows, i);
      boolean matches = true;
      for (final String column : keyColumns) {
        if (!key.get(column).equals(row.get(column))) {
          matches = false;
          break;
        }
      }
      if (matches)
        return i;
    }
    return -1;
  }

  private JsonObject objectAt(final JsonArray rows, final int index) {
    return object(rows.get(index));
  }

  private JsonObject object(final JsonElement element) {
    if (!element.isJsonObject())
      throw new StorageException("Invalid JSON storage row: " + schema.name(), new IllegalStateException("Expected an object."));
    return element.getAsJsonObject();
  }
}
