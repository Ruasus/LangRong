package me.ruasus.lrcore.common.internal.global.storage.mariadb;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.mariadb.jdbc.Driver;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.ConfigSource;
import me.ruasus.lrcore.common.external.storage.Repository;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.Storage;
import me.ruasus.lrcore.common.external.storage.StorageException;

public final class MariaDBStorage implements Storage, AutoCloseable {
  private final Map<String, LRPlugin> tables = new ConcurrentHashMap<>();
  private final HikariDataSource source;
  private final String prefix;

  public MariaDBStorage(final ConfigSource config) {
    prefix = config.getString("storage.data.table_prefix", "lr_");
    final HikariConfig hikari = new HikariConfig();
    hikari.setDriverClassName(Driver.class.getName());
    hikari.setJdbcUrl("jdbc:mariadb://" + config.getString("storage.data.address", "localhost:3306") + "/" + config.getString("storage.data.database", "minecraft") + "?" + config.getString("storage.data.params", ""));
    hikari.setUsername(config.getString("storage.data.username", "root"));
    hikari.setPassword(config.getString("storage.data.password", ""));
    hikari.setMaximumPoolSize(config.getInt("storage.data.pool.maximum_pool_size", 10));
    hikari.setMinimumIdle(config.getInt("storage.data.pool.minimum_idle", 2));
    hikari.setConnectionTimeout(config.getLong("storage.data.pool.connection_timeout", 5000));
    hikari.setIdleTimeout(config.getLong("storage.data.pool.idle_timeout", 600000));
    hikari.setMaxLifetime(config.getLong("storage.data.pool.max_lifetime", 1800000));
    source = new HikariDataSource(hikari);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public <K, V> Repository<K, V> register(final LRPlugin plugin, final Schema<K, V> schema) {
    final String table = prefix + plugin.getPluginName().toLowerCase(Locale.ROOT) + "_" + schema.name();
    if (schema.keyColumns().size() != 1)
      throw new IllegalArgumentException("Exactly one key column is required: " + table);
    final String definitions = schema.columns().stream()
      .map(column -> quote(column.name()) + " " + type(column.type(), schema.keyColumns().contains(column.name())))
      .collect(Collectors.joining(", "));
    final String sql = "CREATE TABLE IF NOT EXISTS " + quote(table) + " (" + definitions + ", PRIMARY KEY (" + quote(schema.keyColumns().get(0)) + ")) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin";
    if (tables.putIfAbsent(table, plugin) != null)
      throw new IllegalStateException("Table already registered: " + table);
    try (
      Connection connection = source.getConnection();
      Statement statement = connection.createStatement()
    ) {
      statement.execute(sql);
    } catch (SQLException e) {
      tables.remove(table);
      throw new StorageException("Failed to create table: " + table, e);
    }
    return new MariaDBRepository<>(source, quote(table), schema);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void unregister(final LRPlugin plugin) {
    tables.values().removeIf(owner -> owner == plugin);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void close() {
    tables.clear();
    source.close();
  }

  static String quote(final String identifier) {
    return "`" + identifier.replace("`", "``") + "`";
  }

  private static String type(final Class<?> type, final boolean key) {
    if (type == String.class)
      return key ? "VARCHAR(191)" : "TEXT";
    if (type == UUID.class)
      return "CHAR(36)";
    if (type == Integer.class || type == int.class)
      return "INT";
    if (type == Long.class || type == long.class)
      return "BIGINT";
    if (type == Boolean.class || type == boolean.class)
      return "BOOLEAN";
    if (type == Double.class || type == double.class)
      return "DOUBLE";
    if (type == byte[].class)
      return key ? "VARBINARY(191)" : "LONGBLOB";
    throw new IllegalArgumentException("Unsupported column type: " + type.getName());
  }
}
