package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import javax.sql.DataSource;

import me.ruasus.lrcore.common.external.storage.Repository;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.StorageException;

final class SQLRepository<K, V> implements Repository<K, V> {
  private final DataSource dataSource;
  private final Dialect dialect;
  private final Schema<K, V> schema;
  private final String table;

  SQLRepository(final DataSource dataSource, final Dialect dialect, final Schema<K, V> schema, final String table) {
    this.dataSource = dataSource;
    this.dialect = dialect;
    this.schema = schema;
    this.table = dialect.quote(table);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Optional<V> find(final K key) {
    final String sql = "SELECT " + getColumns() + " FROM " + table + " WHERE " + getKeyCondition();
    try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
      bind(statement, getKeyValues(key));
      try (ResultSet result = statement.executeQuery()) {
        return result.next() ? Optional.of(decode(result)) : Optional.empty();
      }
    } catch (final SQLException exception) {
      throw failure(exception);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<V> findAll() {
    final List<V> values = new ArrayList<>();
    try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement("SELECT " + getColumns() + " FROM " + table);
         ResultSet result = statement.executeQuery()) {
      while (result.next())
        values.add(decode(result));
      return values;
    } catch (final SQLException exception) {
      throw failure(exception);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean insertIfAbsent(final V value) {
    final Map<String, Object> values = encode(value);
    final List<Object> keyValues = getKeyValues(values);
    try {
      insert(values);
      return true;
    } catch (final SQLException exception) {
      if (isConstraintViolation(exception) && exists(keyValues))
        return false;
      throw failure(exception);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void upsert(final V value) {
    final Map<String, Object> values = encode(value);
    final List<Object> keyValues = getKeyValues(values);
    while (true) {
      if (updateValues(values, keyValues))
        return;
      try {
        insert(values);
        return;
      } catch (final SQLException exception) {
        if (!isConstraintViolation(exception) || !exists(keyValues))
          throw failure(exception);
      }
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean update(final K key, final Predicate<V> condition, final UnaryOperator<V> updater) {
    final List<Object> keyValues = getKeyValues(key);
    while (true) {
      final Optional<V> current = find(key);
      if (current.isEmpty() || !condition.test(current.get()))
        return false;

      final Map<String, Object> previous = encode(current.get());
      final Map<String, Object> updated = encode(updater.apply(current.get()));
      if (!keyValues.equals(getKeyValues(previous)) || !keyValues.equals(getKeyValues(updated)))
        throw new IllegalArgumentException("An update cannot change primary key values: " + schema.name());
      if (previous.equals(updated))
        return true;
      try {
        if (compareAndSet(key, previous, updated))
          return true;
      } catch (final SQLException exception) {
        throw failure(exception);
      }
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void delete(final K key) {
    final String sql = "DELETE FROM " + table + " WHERE " + getKeyCondition();
    try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
      bind(statement, getKeyValues(key));
      statement.executeUpdate();
    } catch (final SQLException exception) {
      throw failure(exception);
    }
  }

  private void insert(final Map<String, Object> values) throws SQLException {
    final List<String> columns = schema.columns().stream().map(Schema.Column::name).toList();
    final String sql = "INSERT INTO " + table + " (" + String.join(", ", columns.stream().map(dialect::quote).toList()) + ") VALUES ("
      + String.join(", ", columns.stream().map(ignored -> "?").toList()) + ")";
    try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
      bind(statement, columns.stream().map(values::get).toList());
      statement.executeUpdate();
    }
  }

  private boolean updateValues(final Map<String, Object> values, final List<Object> keyValues) throws SQLException {
    final List<String> columns = schema.columns().stream().map(Schema.Column::name).filter(name -> !schema.keyColumns().contains(name)).toList();
    if (columns.isEmpty())
      return matches(values, keyValues);

    final String assignments = String.join(", ", columns.stream().map(name -> dialect.quote(name) + " = ?").toList());
    final String sql = "UPDATE " + table + " SET " + assignments + " WHERE " + getKeyCondition();
    try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
      final List<Object> parameters = new ArrayList<>(columns.stream().map(values::get).toList());
      parameters.addAll(keyValues);
      bind(statement, parameters);
      if (statement.executeUpdate() > 0)
        return true;
    }
    return matches(values, keyValues);
  }

  private boolean matches(final Map<String, Object> values, final List<Object> keyValues) throws SQLException {
    final String sql = "SELECT " + getColumns() + " FROM " + table + " WHERE " + getKeyCondition();
    try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
      bind(statement, keyValues);
      try (ResultSet result = statement.executeQuery()) {
        if (!result.next())
          return false;
        for (final Schema.Column column : schema.columns())
          if (!Objects.equals(convert(column.type(), result.getObject(column.name())), values.get(column.name())))
            return false;
        return true;
      }
    }
  }

  private boolean exists(final List<Object> keyValues) {
    final String sql = "SELECT 1 FROM " + table + " WHERE " + getKeyCondition();
    try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
      bind(statement, keyValues);
      try (ResultSet result = statement.executeQuery()) {
        return result.next();
      }
    } catch (final SQLException exception) {
      throw failure(exception);
    }
  }

  private boolean compareAndSet(final K key, final Map<String, Object> previous, final Map<String, Object> updated) throws SQLException {
    final List<Schema.Column> columns = schema.columns();
    final String assignments = String.join(", ", columns.stream().map(column -> dialect.quote(column.name()) + " = ?").toList());
    final List<String> conditions = new ArrayList<>();
    for (final Schema.Column column : columns) {
      final String name = dialect.quote(column.name());
      conditions.add(previous.get(column.name()) == null ? name + " IS NULL" : name + " = ?");
    }

    final String sql = "UPDATE " + table + " SET " + assignments + " WHERE " + getKeyCondition() + " AND " + String.join(" AND ", conditions);
    final List<Object> parameters = new ArrayList<>(columns.stream().map(column -> updated.get(column.name())).toList());
    parameters.addAll(getKeyValues(key));
    for (final Schema.Column column : columns)
      if (previous.get(column.name()) != null)
        parameters.add(previous.get(column.name()));

    try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
      bind(statement, parameters);
      return statement.executeUpdate() > 0;
    }
  }

  private Map<String, Object> encode(final V value) {
    final Map<String, Object> values = schema.encode(value);
    for (final Schema.Column column : schema.columns())
      if (!values.containsKey(column.name()))
        throw new IllegalArgumentException("Missing encoded SQL column: " + column.name());
    return values;
  }

  private V decode(final ResultSet result) throws SQLException {
    final Map<String, Object> values = new LinkedHashMap<>();
    for (final Schema.Column column : schema.columns()) {
      final Object value = result.getObject(column.name());
      values.put(column.name(), convert(column.type(), value));
    }
    return schema.decode(values);
  }

  private List<Object> getKeyValues(final K key) {
    return getKeyValues(schema.encodeKey(key).values());
  }

  private List<Object> getKeyValues(final Map<String, Object> values) {
    final List<Object> keys = schema.keyColumns().stream().map(values::get).toList();
    if (keys.stream().anyMatch(Objects::isNull))
      throw new IllegalArgumentException("SQL primary keys cannot be null: " + schema.name());
    return keys;
  }

  private List<Object> getKeyValues(final List<Object> values) {
    if (values.size() != schema.keyColumns().size() || values.stream().anyMatch(Objects::isNull))
      throw new IllegalArgumentException("SQL key does not match schema: " + schema.name());
    return values;
  }

  private String getColumns() {
    return String.join(", ", schema.columns().stream().map(Schema.Column::name).map(dialect::quote).toList());
  }

  private String getKeyCondition() {
    return String.join(" AND ", schema.keyColumns().stream().map(name -> dialect.quote(name) + " = ?").toList());
  }

  private Object convert(final Class<?> type, final Object value) {
    if (value == null)
      return null;
    if (type == UUID.class && !(value instanceof UUID))
      return UUID.fromString(value.toString());
    if (type == Integer.class && value instanceof Number number)
      return number.intValue();
    if (type == Long.class && value instanceof Number number)
      return number.longValue();
    if (type == Boolean.class && value instanceof Number number)
      return number.intValue() != 0;
    return value;
  }

  private void bind(final PreparedStatement statement, final List<?> values) throws SQLException {
    for (int i = 0; i < values.size(); i++) {
      final Object value = values.get(i);
      statement.setObject(i + 1, value instanceof UUID ? value.toString() : value);
    }
  }

  private boolean isConstraintViolation(final SQLException exception) {
    return exception.getErrorCode() == 19 || exception.getSQLState() != null && exception.getSQLState().startsWith("23");
  }

  private StorageException failure(final SQLException exception) {
    return new StorageException("SQL operation failed for schema: " + schema.name(), exception);
  }
}