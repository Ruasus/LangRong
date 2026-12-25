package me.ruasus.lrcore.common.internal.global.storage.sql.relational.postgresql;

import com.zaxxer.hikari.HikariConfig;
import org.postgresql.Driver;

import me.ruasus.lrcore.common.external.plugin.config.PureConfigManager;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class PostgreSQLConnectionFactory {
  private PostgreSQLConnectionFactory() {}

  public static HikariConfig create(final PureConfigManager<?> config) {
    final String address = config.getString("config", "storage.data.address", "");
    final String database = config.getString("config", "storage.data.database", "");
    final String params = config.getString("config", "storage.data.params", "");
    final String url = "jdbc:postgresql://" + address + "/" + database + (params.isEmpty() ? "" : "?" + params);
    return SQLConnectionFactory.create(config, Driver.class, url);
  }
}
