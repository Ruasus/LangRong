package me.ruasus.lrcore.common.internal.global.storage.mariadb;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.lang.invoke.MethodType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import javax.sql.DataSource;

import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.Repository;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.StorageException;

final class MariaDBRepository<K, V> implements Repository<K, V> {
  private final DataSource source;
  private final Schema<K, V> schema;
  private final String select;
  private final String selectByKey;
  private final String insert;
  private final String upsert;
  private final String update;
  private final String delete;

  MariaDBRepository(final DataSource source, final String table, final Schema<K, V> schema) {
    this.source = source;
    this.schema = schema;
    final String keyName = schema.keyColumns().get(0);
    final String key = MariaDBStorage.quote(keyName);
    final List<String> names = schema.columns().stream().map(column -> MariaDBStorage.quote(column.name())).toList();
    final String duplicates = names.stream()
      .filter(name -> !name.equals(key))
      .map(name -> name + " = VALUES(" + name + ")")
      .collect(java.util.stream.Collectors.joining(", "));
    select = "SELECT * FROM " + table;
    selectByKey = select + " WHERE " + key + " = ?";
    insert = "INSERT INTO " + table + " (" + String.join(", ", names) + ") VALUES (" + String.join(", ", Collections.nCopies(names.size(), "?")) + ")";
    upsert = insert + " ON DUPLICATE KEY UPDATE " + (duplicates.isEmpty() ? key + " = " + key : duplicates);
    update = "UPDATE " + table + " SET " + names.stream().map(name -> name + " = ?").collect(java.util.stream.Collectors.joining(", ")) + " WHERE " + key + " = ?";
    delete = "DELETE FROM " + table + " WHERE " + key + " = ?";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Optional<V> find(final K key) {
    try (Connection connection = source.getConnection()) {
      return query(connection, selectByKey, schema.encodeKey(key)).stream().findFirst();
    } catch (SQLException e) {
      throw new StorageException("Failed to find in " + schema.name(), e);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<V> findAll() {
    try (Connection connection = source.getConnection()) {
      return query(connection, select);
    } catch (SQLException e) {
      throw new StorageException("Failed to find all in " + schema.name(), e);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean insertIfAbsent(final V value) {
    try (Connection connection = source.getConnection()) {
      execute(connection, insert, values(value));
      return true;
    } catch (SQLException e) {
      if (e.getErrorCode() == 1062)
        return false;
      throw new StorageException("Failed to insert into " + schema.name(), e);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void upsert(final V value) {
    try (Connection connection = source.getConnection()) {
      execute(connection, upsert, values(value));
    } catch (SQLException e) {
      throw new StorageException("Failed to upsert into " + schema.name(), e);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean update(final K key, final Predicate<V> condition, final UnaryOperator<V> updater) {
    try (Connection connection = source.getConnection()) {
      connection.setAutoCommit(false);
      final String encoded = schema.encodeKey(key);
      final Optional<V> current = query(connection, selectByKey + " FOR UPDATE", encoded).stream().findFirst();
      if (current.isEmpty() || !condition.test(current.get()))
        return false;
      final List<Object> params = values(updater.apply(current.get()));
      params.add(encoded);
      execute(connection, update, params);
      connection.commit();
      return true;
    } catch (SQLException e) {
      throw new StorageException("Failed to update " + schema.name(), e);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void delete(final K key) {
    try (Connection connection = source.getConnection()) {
      execute(connection, delete, List.of(schema.encodeKey(key)));
    } catch (SQLException e) {
      throw new StorageException("Failed to delete from " + schema.name(), e);
    }
  }

  private List<V> query(final Connection connection, final String sql, final Object... params) throws SQLException {
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      for (int i = 0; i < params.length; i++)
        statement.setObject(i + 1, params[i]);
      try (ResultSet result = statement.executeQuery()) {
        final List<V> values = new ArrayList<>();
        while (result.next()) {
          final Map<String, Object> row = new LinkedHashMap<>();
          for (final Schema.Column column : schema.columns())
            row.put(column.name(), read(result, column));
          values.add(schema.decode(row));
        }
        return values;
      }
    }
  }

  private void execute(final Connection connection, final String sql, final List<Object> params) throws SQLException {
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      for (int i = 0; i < params.size(); i++)
        statement.setObject(i + 1, params.get(i));
      statement.executeUpdate();
    }
  }

  private List<Object> values(final V value) {
    final Map<String, Object> row = schema.encode(value);
    final List<Object> values = new ArrayList<>();
    for (final Schema.Column column : schema.columns()) {
      final Object element = row.get(column.name());
      values.add(element instanceof UUID uuid ? uuid.toString() : element);
    }
    return values;
  }

  private Object read(final ResultSet result, final Schema.Column column) throws SQLException {
    if (column.type() == byte[].class)
      return result.getBytes(column.name());
    if (column.type() == UUID.class) {
      final String value = result.getString(column.name());
      return value == null ? null : UUID.fromString(value);
    }
    return result.getObject(column.name(), MethodType.methodType(column.type()).wrap().returnType());
  }
}
