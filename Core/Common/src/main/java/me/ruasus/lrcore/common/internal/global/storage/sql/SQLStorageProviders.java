package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.util.function.BiFunction;

import com.zaxxer.hikari.HikariConfig;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.ConfigDispatcher;
import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;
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
  private SQLStorageProviders() {}

  public static void register(final StorageFactory factory, final ConnectionPoolRegistry pools, final ConfigDispatcher dispatcher) {
    register(factory, pools, dispatcher, Method.H2, H2ConnectionFactory::create, new H2Dialect());
    register(factory, pools, dispatcher, Method.SQLITE, SQLiteConnectionFactory::create, new SQLiteDialect());
    register(factory, pools, dispatcher, Method.MARIADB, MariaDBConnectionFactory::create, new MariaDBDialect());
    register(factory, pools, dispatcher, Method.MYSQL, MySQLConnectionFactory::create, new MySQLDialect());
    register(factory, pools, dispatcher, Method.POSTGRESQL, PostgreSQLConnectionFactory::create, new PostgreSQLDialect());
  }

  private static void register(final StorageFactory factory, final ConnectionPoolRegistry pools, final ConfigDispatcher dispatcher,
      final Method method, final BiFunction<LRPlugin, ConfigReader, HikariConfig> connectionFactory, final Dialect dialect) {
    factory.register(method, (plugin, config) -> {
      final HikariConfig hikari = connectionFactory.apply(plugin, config);
      final ConfigReader coreConfig = dispatcher.getManager(YAMLConfigManager.class);
      hikari.setMaximumPoolSize(method == Method.SQLITE ? 1 : coreConfig.getInt("config", "storage.data.pool.maximum_pool_size", 10));
      hikari.setMinimumIdle(method == Method.SQLITE ? 1 : coreConfig.getInt("config", "storage.data.pool.minimum_idle", 2));
      hikari.setConnectionTimeout(coreConfig.getLong("config", "storage.data.pool.connection_timeout", 5000));
      hikari.setIdleTimeout(coreConfig.getLong("config", "storage.data.pool.idle_timeout", 600000));
      hikari.setMaxLifetime(coreConfig.getLong("config", "storage.data.pool.max_lifetime", 1800000));
      return new SQLStorage(pools, hikari, dialect, config.getString("config", "storage.data.table_prefix", "lr_"));
    });
  }
}
