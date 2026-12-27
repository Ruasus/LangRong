package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.util.function.BiFunction;

import com.zaxxer.hikari.HikariConfig;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;
import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.StorageFactory;
import me.ruasus.lrcore.common.internal.global.storage.sql.embedded.h2.H2ConnectionFactory;
import me.ruasus.lrcore.common.internal.global.storage.sql.embedded.h2.H2Dialect;
import me.ruasus.lrcore.common.internal.global.storage.sql.embedded.sqlite.SQLiteConnectionFactory;
import me.ruasus.lrcore.common.internal.global.storage.sql.embedded.sqlite.SQLiteDialect;
import me.ruasus.lrcore.common.internal.global.storage.sql.relational.mariadb.MariaDBConnectionFactory;
import me.ruasus.lrcore.common.internal.global.storage.sql.relational.mariadb.MariaDBDialect;
import me.ruasus.lrcore.common.internal.global.storage.sql.relational.mysql.MySQLConnectionFactory;
import me.ruasus.lrcore.common.internal.global.storage.sql.relational.mysql.MySQLDialect;
import me.ruasus.lrcore.common.internal.global.storage.sql.relational.postgresql.PostgreSQLConnectionFactory;
import me.ruasus.lrcore.common.internal.global.storage.sql.relational.postgresql.PostgreSQLDialect;

public final class SQLStorageProviders {
  private SQLStorageProviders() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static void register(final StorageFactory factory, final ConnectionPoolRegistry pools, final ConfigReader coreConfig) {
    register(factory, pools, coreConfig, Method.Type.H2, H2ConnectionFactory::create, new H2Dialect());
    register(factory, pools, coreConfig, Method.Type.SQLITE, SQLiteConnectionFactory::create, new SQLiteDialect());
    register(factory, pools, coreConfig, Method.Type.MARIADB, MariaDBConnectionFactory::create, new MariaDBDialect());
    register(factory, pools, coreConfig, Method.Type.MYSQL, MySQLConnectionFactory::create, new MySQLDialect());
    register(factory, pools, coreConfig, Method.Type.POSTGRESQL, PostgreSQLConnectionFactory::create, new PostgreSQLDialect());
  }

  private static void register(final StorageFactory factory, final ConnectionPoolRegistry pools, final ConfigReader coreConfig,
      final Method.Type method, final BiFunction<LRPlugin, ConfigReader, HikariConfig> connectionFactory, final Dialect dialect) {
    factory.register(method, (plugin, config) -> {
      final HikariConfig hikari = connectionFactory.apply(plugin, config);
      hikari.setMaximumPoolSize(method == Method.Type.SQLITE ? 1 : coreConfig.getInt("config", "storage.data.pool.maximum_pool_size", 10));
      hikari.setMinimumIdle(method == Method.Type.SQLITE ? 1 : coreConfig.getInt("config", "storage.data.pool.minimum_idle", 2));
      hikari.setConnectionTimeout(coreConfig.getLong("config", "storage.data.pool.connection_timeout", 5000));
      hikari.setIdleTimeout(coreConfig.getLong("config", "storage.data.pool.idle_timeout", 600000));
      hikari.setMaxLifetime(coreConfig.getLong("config", "storage.data.pool.max_lifetime", 1800000));
      return new SQLStorage(pools, hikari, dialect, config.getString("config", "storage.data.table_prefix", "lr_"));
    });
  }
}
