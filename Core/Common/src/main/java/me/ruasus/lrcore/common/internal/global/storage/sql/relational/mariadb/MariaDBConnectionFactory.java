package me.ruasus.lrcore.common.internal.global.storage.sql.relational.mariadb;

import com.zaxxer.hikari.HikariConfig;
import org.mariadb.jdbc.Driver;

import me.ruasus.lrcore.common.external.plugin.config.PureConfigManager;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class MariaDBConnectionFactory {
  private MariaDBConnectionFactory() {}

  public static HikariConfig create(final PureConfigManager<?> config) {
    final String params = config.getString("config", "storage.data.params", "");
    return SQLConnectionFactory.create(
      config,
      Driver.class,
      "jdbc:mariadb://" + config.getString("config", "storage.data.address", "localhost:3306")
        + "/" + config.getString("config", "storage.data.database", "")
        + (params.isEmpty() ? "" : "?" + params)
    );
  }
}
