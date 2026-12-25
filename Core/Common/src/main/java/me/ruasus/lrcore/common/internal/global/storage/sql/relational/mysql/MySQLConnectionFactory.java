package me.ruasus.lrcore.common.internal.global.storage.sql.relational.mysql;

import com.mysql.jdbc.Driver;
import com.zaxxer.hikari.HikariConfig;

import me.ruasus.lrcore.common.external.plugin.config.PureConfigManager;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class MySQLConnectionFactory {
  private MySQLConnectionFactory() {}

  public static HikariConfig create(final PureConfigManager<?> config) {
    return SQLConnectionFactory.create(
      config,
      Driver.class,
      "jdbc:mysql://" + config.getString("config", "storage.data.address", "")
        + "/" + config.getString("config", "storage.data.database", "")
        + (config.getString("config", "storage.data.params", "").isEmpty()
          ? ""
          : "?" + config.getString("config", "storage.data.params", ""))
    );
  }
}
