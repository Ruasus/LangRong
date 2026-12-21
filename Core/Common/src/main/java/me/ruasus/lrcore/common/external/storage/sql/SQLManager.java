package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import me.ruasus.lrcore.common.external.storage.Repository;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.Storage;
import me.ruasus.lrcore.common.external.storage.StorageException;

public final class SQLManager implements Storage {
  private final Dialect dialect;
  private final HikariDataSource source;
  private final String prefix;

  public SQLManager(final Dialect dialect, final Config config) {
    this.dialect = dialect;
    this.prefix = config.prefix();
    final HikariConfig hikari = new HikariConfig();
    hikari.setJdbcUrl(config.url());
    hikari.setUsername(config.username());
    hikari.setPassword(config.password());
    hikari.setMaximumPoolSize(config.maximumPoolSize());
    hikari.setMinimumIdle(config.minimumIdle());
    hikari.setConnectionTimeout(config.connectionTimeout());
    hikari.setIdleTimeout(config.idleTimeout());
    hikari.setMaxLifetime(config.maxLifetime());
    this.source = new HikariDataSource(hikari);
  }

  @Override
  public void close() {
    source.close();
  }

  @Override
  public <K, V> Repository<K, V> repository(final Schema<K, V> schema) {
    return new Table<>(schema);
  }

  private static List<Column> columns(final String name, final Schema.Type type) {
    if (type == Schema.Type.UUID)
      return List.of(new Column(name + "_most", Schema.Type.LONG), new Column(name + "_least", Schema.Type.LONG));
    return List.of(new Column(name, type));
  }

  private static void expand(final Schema.Type type, final Object value, final List<Object> out) {
    if (type != Schema.Type.UUID) {
      out.add(value);
      return;
    }
    if (value == null) {
      out.add(null);
      out.add(null);
      return;
    }
    final UUID uuid = (UUID) value;
    out.add(uuid.getMostSignificantBits());
    out.add(uuid.getLeastSignificantBits());
  }

  private static List<String> names(final List<Column> columns) {
    return columns.stream().map(Column::name).toList();
  }

  private static Object read(final ResultSet rs, final int index, final Schema.Type type) throws SQLException {
    return switch (type) {
      case BOOLEAN -> {
        final boolean value = rs.getBoolean(index);
        yield rs.wasNull() ? null : value;
      }
      case INT -> {
        final int value = rs.getInt(index);
        yield rs.wasNull() ? null : value;
      }
      case LONG -> {
        final long value = rs.getLong(index);
        yield rs.wasNull() ? null : value;
      }
      case STRING -> rs.getString(index);
      case UUID -> {
        final long most = rs.getLong(index);
        final boolean absent = rs.wasNull();
        final long least = rs.getLong(index + 1);
        yield absent ? null : new UUID(most, least);
      }
    };
  }

  private static Schema.Type typeOf(final Class<?> type) {
    if (type == UUID.class)
      return Schema.Type.UUID;
    if (type == String.class)
      return Schema.Type.STRING;
    if (type == Integer.class)
      return Schema.Type.INT;
    if (type == Long.class)
      return Schema.Type.LONG;
    if (type == Boolean.class)
      return Schema.Type.BOOLEAN;
    throw new IllegalArgumentException("Unsupported key type: " + type);
  }

  private static void bind(final PreparedStatement statement, final List<Object> params) throws SQLException {
    for (int i = 0; i < params.size(); i++) {
      final Object value = params.get(i);
      if (value == null)
        statement.setNull(i + 1, Types.NULL);
      else
        statement.setObject(i + 1, value);
    }
  }

  private <T> T query(final String sql, final List<Object> params, final ResultMapper<T> mapper) {
    try (
      Connection connection = source.getConnection();
      PreparedStatement statement = connection.prepareStatement(sql)
    ) {
      bind(statement, params);
      try (ResultSet rs = statement.executeQuery()) {
        return mapper.map(rs);
      }
    } catch (SQLException e) {
      throw new StorageException("Query failed: " + e.getMessage(), e);
    }
  }

  private int update(final String sql, final List<Object> params) {
    try (
      Connection connection = source.getConnection();
      PreparedStatement statement = connection.prepareStatement(sql)
    ) {
      bind(statement, params);
      return statement.executeUpdate();
    } catch (SQLException e) {
      throw new StorageException("Update failed: " + e.getMessage(), e);
    }
  }

  @FunctionalInterface
  private interface ResultMapper<T> {
    T map(ResultSet rs) throws SQLException;
  }

  public record Config(String url, String username, String password, String prefix, int maximumPoolSize, int minimumIdle, long connectionTimeout, long idleTimeout, long maxLifetime) {
  }

  private record Column(String name, Schema.Type type) {
  }

  private final class Table<K, V> implements Repository<K, V> {
    private final Schema<K, V> schema;
    private final Schema.Type keyType;
    private final String table;
    private final List<Column> keys;
    private final List<Column> values;
    private final String delete;
    private final String insert;
    private final String select;
    private final String selectAll;
    private final String upsert;

    private Table(final Schema<K, V> schema) {
      this.schema = schema;
      this.keyType = typeOf(schema.keyType());
      this.table = prefix + schema.name();
      this.keys = columns(schema.keyName(), keyType);
      this.values = schema.fields().stream().flatMap(field -> columns(field.name(), field.type()).stream()).toList();
      final String quoted = dialect.quote(table);
      final String where = keys.stream().map(column -> dialect.quote(column.name()) + " = ?").collect(Collectors.joining(" AND "));
      final List<String> keyNames = names(keys);
      final List<String> valueNames = names(values);
      this.delete = "DELETE FROM " + quoted + " WHERE " + where;
      this.insert = dialect.insertIfAbsent(table, keyNames, valueNames);
      this.select = "SELECT " + dialect.join(valueNames) + " FROM " + quoted + " WHERE " + where;
      this.selectAll = "SELECT " + dialect.join(Stream.concat(keyNames.stream(), valueNames.stream()).toList()) + " FROM " + quoted;
      this.upsert = dialect.upsert(table, keyNames, valueNames);
      create();
    }

    @Override
    public boolean delete(final K key) {
      return update(delete, keyValues(key)) > 0;
    }

    @Override
    public Optional<V> find(final K key) {
      return query(select, keyValues(key), rs -> rs.next() ? Optional.ofNullable(decode(rs, 1)) : Optional.empty());
    }

    @Override
    public Map<K, V> findAll() {
      return query(selectAll, List.of(), rs -> {
        final Map<K, V> result = new LinkedHashMap<>();
        while (rs.next())
          result.put(schema.keyType().cast(read(rs, 1, keyType)), decode(rs, keys.size() + 1));
        return result;
      });
    }

    @Override
    public void save(final K key, final V value) {
      update(upsert, params(key, value));
    }

    @Override
    public boolean saveIfAbsent(final K key, final V value) {
      return update(insert, params(key, value)) > 0;
    }

    private void create() {
      final String quoted = dialect.quote(table);
      final String definitions = Stream.concat(keys.stream(), values.stream())
        .map(column -> dialect.quote(column.name()) + " " + dialect.columnType(column.type()) + (keys.contains(column) ? " NOT NULL" : ""))
        .collect(Collectors.joining(", "));
      try (
        Connection connection = source.getConnection();
        Statement statement = connection.createStatement()
      ) {
        statement.execute("CREATE TABLE IF NOT EXISTS " + quoted + " (" + definitions + ", PRIMARY KEY (" + dialect.join(names(keys)) + "))");
        final Set<String> existing = new HashSet<>();
        try (ResultSet rs = statement.executeQuery("SELECT * FROM " + quoted + " WHERE 1 = 0")) {
          final ResultSetMetaData meta = rs.getMetaData();
          for (int i = 1; i <= meta.getColumnCount(); i++)
            existing.add(meta.getColumnName(i).toLowerCase(Locale.ROOT));
        }
        for (final Column column : values)
          if (!existing.contains(column.name().toLowerCase(Locale.ROOT)))
            statement.execute("ALTER TABLE " + quoted + " ADD COLUMN " + dialect.quote(column.name()) + " " + dialect.columnType(column.type()));
      } catch (SQLException e) {
        throw new StorageException("Failed to create table " + table + ": " + e.getMessage(), e);
      }
    }

    private V decode(final ResultSet rs, final int offset) throws SQLException {
      final Map<String, Object> row = new HashMap<>();
      int index = offset;
      for (final Schema.Field field : schema.fields()) {
        row.put(field.name(), read(rs, index, field.type()));
        index += field.type() == Schema.Type.UUID ? 2 : 1;
      }
      return schema.codec().decode(row);
    }

    private List<Object> keyValues(final K key) {
      final List<Object> params = new ArrayList<>();
      expand(keyType, key, params);
      return params;
    }

    private List<Object> params(final K key, final V value) {
      final List<Object> params = keyValues(key);
      final Map<String, Object> row = schema.codec().encode(value);
      for (final Schema.Field field : schema.fields())
        expand(field.type(), row.get(field.name()), params);
      return params;
    }
  }
}
