package me.ruasus.lrcore.common.internal.global.storage.sql.relational.mariadb;

import com.zaxxer.hikari.HikariConfig;
import org.mariadb.jdbc.Driver;

import me.ruasus.lrcore.common.external.plugin.config.PureConfigManager;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class MariaDBConnectionFactory {
  private MariaDBConnectionFactory() {}

  public static HikariConfig create(final PureConfigManager<?> config) {
    final String address = config.getString("config", "storage.data.address", "");
    final String database = config.getString("config", "storage.data.database", "");
    final String params = config.getString("config", "storage.data.params", "");
    final String url = "jdbc:mariadb://" + address + "/" + database + (params.isEmpty() ? "" : "?" + params);
    return SQLConnectionFactory.create(config, Driver.class, url);
  }
}
