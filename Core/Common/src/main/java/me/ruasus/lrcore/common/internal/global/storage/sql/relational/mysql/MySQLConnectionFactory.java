package me.ruasus.lrcore.common.internal.global.storage.sql.relational.mysql;

import com.mysql.jdbc.Driver;
import com.zaxxer.hikari.HikariConfig;

import me.ruasus.lrcore.common.external.plugin.config.PureConfigManager;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class MySQLConnectionFactory {
  private MySQLConnectionFactory() {}

  public static HikariConfig create(final PureConfigManager<?> config) {
    final String address = config.getString("config", "storage.data.address", "");
    final String database = config.getString("config", "storage.data.database", "");
    final String params = config.getString("config", "storage.data.params", "");
    final String url = "jdbc:mysql://" + address + "/" + database + (params.isEmpty() ? "" : "?" + params);
    return SQLConnectionFactory.create(config, Driver.class, url);
  }
}
