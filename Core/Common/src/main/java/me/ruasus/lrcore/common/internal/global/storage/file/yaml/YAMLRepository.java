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
      final Node row = find(table(file.read()), keyString(schema.encodeKey(key)));
      return row instanceof MappingNode mapping ? Optional.of(decode(mapping)) : Optional.empty();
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
      for (final NodeTuple tuple : table(file.read()).getValue())
        if (tuple.getValueNode() instanceof MappingNode row)
          values.add(decode(row));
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
      final V updated = updater.apply(current.get());
      if (encode(current.get()).equals(encode(updated)))
        return true;
      upsert(updated);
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
      final String keyStr = keyString(schema.encodeKey(key));
      if (find(table, keyStr) == null)
        return;
      file.write(put(root, schema.name(), remove(table, keyStr)));
    } finally {
      lock.unlock();
    }
  }

  private MappingNode table(final MappingNode root) {
    final Node table = find(root, schema.name());
    return table instanceof MappingNode mapping ? mapping : mapping(List.of());
  }

  private Map<String, Object> encode(final V value) {
    final Map<String, Object> values = schema.encode(value);
    for (final Schema.Column column : schema.columns())
      if (!values.containsKey(column.name()))
        throw new IllegalArgumentException("Missing encoded YAML column: " + column.name());
    return values;
  }

  private Schema.Key getKeyValues(final Map<String, Object> values) {
    final List<Object> keys = schema.keyColumns().stream().map(values::get).toList();
    if (keys.stream().anyMatch(Objects::isNull))
      throw new IllegalArgumentException("YAML primary keys cannot be null: " + schema.name());
    return new Schema.Key(keys);
  }

  private MappingNode toRow(final Map<String, Object> values) {
    final List<NodeTuple> entries = new ArrayList<>();
    for (final Schema.Column column : schema.columns())
      entries.add(new NodeTuple(scalar(column.name()), scalar(String.valueOf(values.get(column.name())))));
    return mapping(entries);
  }

  private V decode(final MappingNode row) {
    final Map<String, Object> values = new LinkedHashMap<>();
    for (final Schema.Column column : schema.columns())
      values.put(column.name(), convert(column.type(), find(row, column.name())));
    return schema.decode(values);
  }

  private Object convert(final Class<?> type, final Node node) {
    if (!(node instanceof ScalarNode scalar))
      return null;
    final String value = scalar.getValue();
    if (type == UUID.class)
      return UUID.fromString(value);
    if (type == Integer.class)
      return Integer.valueOf(value);
    if (type == Long.class)
      return Long.valueOf(value);
    if (type == Boolean.class)
      return Boolean.valueOf(value);
    return value;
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
