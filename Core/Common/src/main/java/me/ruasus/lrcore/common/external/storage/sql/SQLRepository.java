package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import javax.sql.DataSource;

import me.ruasus.lrcore.common.external.storage.Repository;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.StorageException;

/**
 * SQL-backed repository for a domain schema.
 *
 * @param <K> the primary key type
 * @param <V> the domain object type
 */
public final class SQLRepository<K, V> implements Repository<K, V> {
  private final DataSource source;
  private final Dialect dialect;
  private final Schema<K, V> schema;
  private final String table;

  public SQLRepository(final DataSource source, final Dialect dialect, final Schema<K, V> schema, final String prefix) {
    this.source = source;
    this.dialect = dialect;
    this.schema = schema;
    this.table = prefix + schema.name();
    try {
      createTable();
    } catch (SQLException e) {
      throw new StorageException("Failed to create SQL table " + table, e);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean delete(final K key) {
    Schema.Type type = schema.keyType() == UUID.class ? Schema.Type.UUID : schema.keyType() == Long.class ? Schema.Type.LONG : schema.keyType() == Integer.class ? Schema.Type.INT : schema.keyType() == Boolean.class ? Schema.Type.BOOLEAN : Schema.Type.STRING;
    List<String> keys = type == Schema.Type.UUID ? List.of(schema.keyName() + "_most", schema.keyName() + "_least") : List.of(schema.keyName());
    String where = keys.stream().map(column -> dialect.quote(column) + " = ?").collect(java.util.stream.Collectors.joining(" AND "));
    try (Connection connection = source.getConnection(); PreparedStatement statement = connection.prepareStatement("DELETE FROM " + dialect.quote(table) + " WHERE " + where)) {
      bind(statement, 1, type, key);
      return statement.executeUpdate() > 0;
    } catch (SQLException e) {
      throw new StorageException("Failed to delete from SQL table " + table, e);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Optional<V> find(final K key) {
    Schema.Type type = schema.keyType() == UUID.class ? Schema.Type.UUID : schema.keyType() == Long.class ? Schema.Type.LONG : schema.keyType() == Integer.class ? Schema.Type.INT : schema.keyType() == Boolean.class ? Schema.Type.BOOLEAN : Schema.Type.STRING;
    List<String> keys = type == Schema.Type.UUID ? List.of(schema.keyName() + "_most", schema.keyName() + "_least") : List.of(schema.keyName());
    String where = keys.stream().map(column -> dialect.quote(column) + " = ?").collect(java.util.stream.Collectors.joining(" AND "));
    try (Connection connection = source.getConnection(); PreparedStatement statement = connection.prepareStatement("SELECT * FROM " + dialect.quote(table) + " WHERE " + where)) {
      bind(statement, 1, type, key);
      try (ResultSet result = statement.executeQuery()) {
        return result.next() ? Optional.ofNullable(schema.codec().decode(read(result))) : Optional.empty();
      }
    } catch (SQLException e) {
      throw new StorageException("Failed to find in SQL table " + table, e);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Map<K, V> findAll() {
    Map<K, V> records = new LinkedHashMap<>();
    try (Connection connection = source.getConnection(); Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery("SELECT * FROM " + dialect.quote(table))) {
      while (result.next()) {
        Map<String, Object> row = read(result);
        records.put(schema.keyType().cast(row.get(schema.keyName())), schema.codec().decode(row));
      }
      return records;
    } catch (SQLException e) {
      throw new StorageException("Failed to read SQL table " + table, e);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void save(final K key, final V value) {
    Schema.Type keyType = schema.keyType() == UUID.class ? Schema.Type.UUID : schema.keyType() == Long.class ? Schema.Type.LONG : schema.keyType() == Integer.class ? Schema.Type.INT : schema.keyType() == Boolean.class ? Schema.Type.BOOLEAN : Schema.Type.STRING;
    List<String> keys = keyType == Schema.Type.UUID ? List.of(schema.keyName() + "_most", schema.keyName() + "_least") : List.of(schema.keyName());
    List<String> columns = new ArrayList<>();
    List<Schema.Type> types = new ArrayList<>();
    for (Schema.Field field : schema.fields()) {
      if (field.type() == Schema.Type.UUID) {
        columns.add(field.name() + "_most");
        columns.add(field.name() + "_least");
        types.add(field.type());
        types.add(field.type());
      } else {
        columns.add(field.name());
        types.add(field.type());
      }
    }
    Map<String, Object> row = schema.codec().encode(value);
    row.put(schema.keyName(), key);
    String sql = dialect.upsert(table, keys, columns);
    try (Connection connection = source.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
      bind(statement, 1, keyType, key);
      int index = keys.size() == 2 ? 3 : 2;
      for (Schema.Field field : schema.fields()) {
        bind(statement, index, field.type(), row.get(field.name()));
        index += field.type() == Schema.Type.UUID ? 2 : 1;
      }
      statement.executeUpdate();
    } catch (SQLException e) {
      throw new StorageException("Failed to save to SQL table " + table, e);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean saveIfAbsent(final K key, final V value) {
    Schema.Type keyType = schema.keyType() == UUID.class ? Schema.Type.UUID : schema.keyType() == Long.class ? Schema.Type.LONG : schema.keyType() == Integer.class ? Schema.Type.INT : schema.keyType() == Boolean.class ? Schema.Type.BOOLEAN : Schema.Type.STRING;
    List<String> keys = keyType == Schema.Type.UUID ? List.of(schema.keyName() + "_most", schema.keyName() + "_least") : List.of(schema.keyName());
    List<String> columns = new ArrayList<>();
    for (Schema.Field field : schema.fields()) {
      if (field.type() == Schema.Type.UUID) {
        columns.add(field.name() + "_most");
        columns.add(field.name() + "_least");
      } else {
        columns.add(field.name());
      }
    }
    Map<String, Object> row = schema.codec().encode(value);
    row.put(schema.keyName(), key);
    String sql = dialect.insertIfAbsent(table, keys, columns);
    try (Connection connection = source.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
      bind(statement, 1, keyType, key);
      int index = keys.size() == 2 ? 3 : 2;
      for (Schema.Field field : schema.fields()) {
        bind(statement, index, field.type(), row.get(field.name()));
        index += field.type() == Schema.Type.UUID ? 2 : 1;
      }
      return statement.executeUpdate() > 0;
    } catch (SQLException e) {
      throw new StorageException("Failed to insert into SQL table " + table, e);
    }
  }

  private void createTable() throws SQLException {
    Schema.Type keyType = schema.keyType() == UUID.class ? Schema.Type.UUID : schema.keyType() == Long.class ? Schema.Type.LONG : schema.keyType() == Integer.class ? Schema.Type.INT : schema.keyType() == Boolean.class ? Schema.Type.BOOLEAN : Schema.Type.STRING;
    Map<String, String> columns = new LinkedHashMap<>();
    List<String> keys = new ArrayList<>();
    if (keyType == Schema.Type.UUID) {
      columns.put(schema.keyName() + "_most", dialect.columnType(Schema.Type.LONG));
      columns.put(schema.keyName() + "_least", dialect.columnType(Schema.Type.LONG));
      keys.add(schema.keyName() + "_most");
      keys.add(schema.keyName() + "_least");
    } else {
      columns.put(schema.keyName(), dialect.columnType(keyType));
      keys.add(schema.keyName());
    }
    for (Schema.Field field : schema.fields()) {
      if (field.type() == Schema.Type.UUID) {
        columns.put(field.name() + "_most", dialect.columnType(Schema.Type.LONG));
        columns.put(field.name() + "_least", dialect.columnType(Schema.Type.LONG));
      } else {
        columns.put(field.name(), dialect.columnType(field.type()));
      }
    }
    String definitions = columns.entrySet().stream().map(entry -> dialect.quote(entry.getKey()) + " " + entry.getValue()).collect(java.util.stream.Collectors.joining(", "));
    try (Connection connection = source.getConnection(); Statement statement = connection.createStatement()) {
      statement.executeUpdate("CREATE TABLE IF NOT EXISTS " + dialect.quote(table) + " (" + definitions + ", PRIMARY KEY (" + dialect.join(keys) + "))");
      DatabaseMetaData metadata = connection.getMetaData();
      List<String> existing = new ArrayList<>();
      try (ResultSet result = metadata.getColumns(connection.getCatalog(), null, table, null)) {
        while (result.next())
          existing.add(result.getString("COLUMN_NAME").toLowerCase(java.util.Locale.ROOT));
      }
      for (Map.Entry<String, String> column : columns.entrySet()) {
        if (!existing.contains(column.getKey().toLowerCase(java.util.Locale.ROOT)))
          statement.executeUpdate("ALTER TABLE " + dialect.quote(table) + " ADD COLUMN " + dialect.quote(column.getKey()) + " " + column.getValue());
      }
    }
  }

  private void bind(final PreparedStatement statement, final int index, final Schema.Type type, final Object value) throws SQLException {
    if (type == Schema.Type.UUID) {
      UUID uuid = (UUID) value;
      if (uuid == null) {
        statement.setNull(index, java.sql.Types.BIGINT);
        statement.setNull(index + 1, java.sql.Types.BIGINT);
      } else {
        statement.setLong(index, uuid.getMostSignificantBits());
        statement.setLong(index + 1, uuid.getLeastSignificantBits());
      }
      return;
    }
    if (value == null) {
      statement.setNull(index, switch (type) {
        case BOOLEAN -> java.sql.Types.BOOLEAN;
        case INT -> java.sql.Types.INTEGER;
        case LONG -> java.sql.Types.BIGINT;
        case STRING -> java.sql.Types.VARCHAR;
        case UUID -> throw new IllegalStateException();
      });
      return;
    }
    switch (type) {
      case BOOLEAN -> statement.setBoolean(index, (Boolean) value);
      case INT -> statement.setInt(index, ((Number) value).intValue());
      case LONG -> statement.setLong(index, ((Number) value).longValue());
      case STRING -> statement.setString(index, (String) value);
      case UUID -> throw new IllegalStateException();
    }
  }

  private Map<String, Object> read(final ResultSet result) throws SQLException {
    Map<String, Object> row = new LinkedHashMap<>();
    Schema.Type keyType = schema.keyType() == UUID.class ? Schema.Type.UUID : schema.keyType() == Long.class ? Schema.Type.LONG : schema.keyType() == Integer.class ? Schema.Type.INT : schema.keyType() == Boolean.class ? Schema.Type.BOOLEAN : Schema.Type.STRING;
    if (keyType == Schema.Type.UUID) {
      long most = result.getLong(schema.keyName() + "_most");
      boolean mostNull = result.wasNull();
      long least = result.getLong(schema.keyName() + "_least");
      row.put(schema.keyName(), mostNull || result.wasNull() ? null : new UUID(most, least));
    } else {
      row.put(schema.keyName(), result.getObject(schema.keyName()));
    }
    for (Schema.Field field : schema.fields()) {
      if (field.type() == Schema.Type.UUID) {
        long most = result.getLong(field.name() + "_most");
        boolean mostNull = result.wasNull();
        long least = result.getLong(field.name() + "_least");
        row.put(field.name(), mostNull || result.wasNull() ? null : new UUID(most, least));
      } else {
        row.put(field.name(), result.getObject(field.name()));
      }
    }
    return row;
  }
}
