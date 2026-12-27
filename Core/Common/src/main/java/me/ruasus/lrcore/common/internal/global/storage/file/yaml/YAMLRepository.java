package me.ruasus.lrcore.common.internal.global.storage.file.yaml;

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
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.nodes.Tag;

import me.ruasus.lrcore.common.external.storage.Repository;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.StorageException;
import me.ruasus.lrcore.common.internal.global.storage.SchemaValidator;

final class YAMLRepository<K, V> implements Repository<K, V> {
  private static final Gson GSON = new Gson();

  private final YAMLFile file;
  private final ReentrantLock lock;
  private final Schema<K, V> schema;

  YAMLRepository(final YAMLFile file, final ReentrantLock lock, final Schema<K, V> schema) {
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
      final Node row = find(table(file.read()), keyString(getKeyValues(key)));
      if (row == null)
        return Optional.empty();
      if (!(row instanceof MappingNode mapping))
        throw new StorageException("Invalid YAML row in schema: " + schema.name(), null);
      return Optional.of(decode(mapping));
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
      for (final NodeTuple tuple : table(file.read()).getValue()) {
        if (!(tuple.getValueNode() instanceof MappingNode row))
          throw new StorageException("Invalid YAML row in schema: " + schema.name(), null);
        values.add(decode(row));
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
      final MappingNode root = file.read();
      final MappingNode table = table(root);
      if (find(table, key) != null)
        return false;
      file.write(put(root, schema.name(), put(table, key, toRow(values))));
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
      final MappingNode root = file.read();
      final MappingNode table = table(root);
      file.write(put(root, schema.name(), put(table, key, toRow(values))));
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
      final MappingNode root = file.read();
      final MappingNode table = table(root);
      file.write(put(root, schema.name(), put(table, keyString(keyValues), toRow(updated))));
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
      final MappingNode root = file.read();
      final MappingNode table = table(root);
      final String keyStr = keyString(getKeyValues(key));
      if (find(table, keyStr) == null)
        return;
      file.write(put(root, schema.name(), remove(table, keyStr)));
    } finally {
      lock.unlock();
    }
  }

  private MappingNode table(final MappingNode root) {
    final Node table = find(root, schema.name());
    if (table == null)
      return mapping(List.of());
    if (!(table instanceof MappingNode mapping))
      throw new StorageException("Invalid YAML table in schema: " + schema.name(), null);
    return mapping;
  }

  private Map<String, Object> encode(final V value) {
    return SchemaValidator.validateValues(schema, schema.encode(value));
  }

  private Schema.Key getKeyValues(final Map<String, Object> values) {
    final List<Object> keys = schema.keyColumns().stream().map(values::get).toList();
    if (keys.stream().anyMatch(Objects::isNull))
      throw new IllegalArgumentException("YAML primary keys cannot be null: " + schema.name());
    return new Schema.Key(keys);
  }

  private Schema.Key getKeyValues(final K key) {
    return SchemaValidator.validateKey(schema, schema.encodeKey(key));
  }

  private MappingNode toRow(final Map<String, Object> values) {
    final List<NodeTuple> entries = new ArrayList<>();
    for (final Schema.Column column : schema.columns())
      entries.add(new NodeTuple(scalar(column.name()), value(values.get(column.name()), column.type())));
    return mapping(entries);
  }

  private V decode(final MappingNode row) {
    final Map<String, Object> values = new LinkedHashMap<>();
    for (final Schema.Column column : schema.columns())
      values.put(column.name(), convert(column.type(), find(row, column.name())));
    return schema.decode(values);
  }

  private Object convert(final Class<?> type, final Node node) {
    if (node == null || Tag.NULL.equals(node.getTag()))
      return null;
    if (!(node instanceof ScalarNode scalar))
      throw new IllegalArgumentException("Unsupported YAML value for column type: " + type.getName());
    final String value = scalar.getValue();
    if (type == UUID.class)
      return UUID.fromString(value);
    if (type == Integer.class)
      return Integer.valueOf(value);
    if (type == Long.class)
      return Long.valueOf(value);
    if (type == Boolean.class)
      return Boolean.valueOf(value);
    if (type == String.class)
      return value;
    throw new IllegalArgumentException("Unsupported YAML column type: " + type.getName());
  }

  private String keyString(final Schema.Key key) {
    return GSON.toJson(key.values());
  }

  private static MappingNode mapping(final List<NodeTuple> entries) {
    return new MappingNode(Tag.MAP, entries, DumperOptions.FlowStyle.BLOCK);
  }

  private static ScalarNode scalar(final String value) {
    return new ScalarNode(Tag.STR, value, null, null, DumperOptions.ScalarStyle.DOUBLE_QUOTED);
  }

  private static Node value(final Object value, final Class<?> type) {
    if (value == null)
      return new ScalarNode(Tag.NULL, "null", null, null, DumperOptions.ScalarStyle.PLAIN);
    if (type == UUID.class && value instanceof UUID || type == String.class && value instanceof String
        || type == Integer.class && value instanceof Integer || type == Long.class && value instanceof Long
        || type == Boolean.class && value instanceof Boolean)
      return scalar(value.toString());
    throw new IllegalArgumentException("Unsupported YAML value for column type: " + type.getName());
  }

  private static Node find(final MappingNode mapping, final String key) {
    for (final NodeTuple tuple : mapping.getValue())
      if (tuple.getKeyNode() instanceof ScalarNode scalar && scalar.getValue().equals(key))
        return tuple.getValueNode();
    return null;
  }

  private static MappingNode put(final MappingNode mapping, final String key, final Node value) {
    final List<NodeTuple> entries = new ArrayList<>();
    boolean replaced = false;
    for (final NodeTuple tuple : mapping.getValue()) {
      if (tuple.getKeyNode() instanceof ScalarNode scalar && scalar.getValue().equals(key)) {
        entries.add(new NodeTuple(scalar(key), value));
        replaced = true;
      } else {
        entries.add(tuple);
      }
    }
    if (!replaced)
      entries.add(new NodeTuple(scalar(key), value));
    return mapping(entries);
  }

  private static MappingNode remove(final MappingNode mapping, final String key) {
    final List<NodeTuple> entries = new ArrayList<>();
    for (final NodeTuple tuple : mapping.getValue())
      if (!(tuple.getKeyNode() instanceof ScalarNode scalar && scalar.getValue().equals(key)))
        entries.add(tuple);
    return mapping(entries);
  }
}
