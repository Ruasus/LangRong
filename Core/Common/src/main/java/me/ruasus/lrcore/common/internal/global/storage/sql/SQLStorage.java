package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import javax.sql.DataSource;

import com.zaxxer.hikari.HikariConfig;

import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.storage.Repository;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.Storage;

public final class SQLStorage extends MapManager<String, Schema<?, ?>> implements Storage {
  private final ConnectionPoolRegistry pools;
  private final ConnectionKey key;
  private final HikariConfig config;
  private DataSource dataSource;
  private final Dialect dialect;
  private final String tablePrefix;

  public SQLStorage(final ConnectionPoolRegistry pools, final HikariConfig config, final Dialect dialect, final String tablePrefix) {
    this.pools = pools;
    this.key = new ConnectionKey(config);
    this.config = config;
    this.dialect = dialect;
    this.tablePrefix = tablePrefix;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public synchronized <K, V> Repository<K, V> register(final Schema<K, V> schema) {
    if (dataSource == null)
      dataSource = pools.acquire(key, config);
    final Schema<?, ?> registered = get(schema.name());
    if (registered == null) {
      createTable(schema);
      put(schema.name(), schema);
    } else if (registered != schema) {
      throw new IllegalArgumentException("A different schema is already registered: " + schema.name());
    }
    return new SQLRepository<>(dataSource, dialect, schema, tablePrefix + schema.name());
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public synchronized void close() {
    if (dataSource != null) {
      pools.release(key);
      dataSource = null;
    }
  }

  private void createTable(final Schema<?, ?> schema) {
    if (schema.name().isBlank() || schema.columns().isEmpty() || schema.keyColumns().isEmpty())
      throw new IllegalArgumentException("Invalid SQL schema: " + schema.name());

    final List<String> names = schema.columns().stream().map(Schema.Column::name).toList();
    if (new HashSet<>(names).size() != names.size() || !new HashSet<>(names).containsAll(schema.keyColumns()))
      throw new IllegalArgumentException("Invalid columns or primary key in SQL schema: " + schema.name());

    final List<String> definitions = new ArrayList<>();
    for (final Schema.Column column : schema.columns())
      definitions.add(dialect.quote(column.name()) + " " + getType(column.type()));
    definitions.add("PRIMARY KEY (" + String.join(", ", schema.keyColumns().stream().map(dialect::quote).toList()) + ")");

    final String sql = "CREATE TABLE IF NOT EXISTS " + dialect.quote(tablePrefix + schema.name())
      + " (" + String.join(", ", definitions) + ")";

    try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
      statement.execute(sql);
    } catch (final SQLException exception) {
      throw new IllegalStateException("Failed to create SQL table: " + schema.name(), exception);
    }
  }

  private String getType(final Class<?> type) {
    for (final Dialect.Type value : Dialect.Type.values())
      if (value.getType().equals(type))
        return dialect.getType(value);
    throw new IllegalArgumentException("Unsupported SQL column type: " + type.getName());
  }
}
