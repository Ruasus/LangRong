package me.ruasus.lrcore.common.internal.global.storage.sql.relational.mariadb;

import com.zaxxer.hikari.HikariConfig;
import org.mariadb.jdbc.Driver;

import me.ruasus.lrcore.common.external.plugin.config.PureConfigManager;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class MariaDBConnectionFactory {
  private MariaDBConnectionFactory() {}

  public static HikariConfig create(final PureConfigManager<?> config) {
    return SQLConnectionFactory.create(
      config,
      Driver.class,
      "jdbc:mariadb://" + config.getString("config", "storage.data.address", "")
        + "/" + config.getString("config", "storage.data.database", "")
        + (config.getString("config", "storage.data.params", "").isEmpty()
          ? ""
          : "?" + config.getString("config", "storage.data.params", ""))
    );
  }
}
