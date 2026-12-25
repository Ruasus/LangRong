package me.ruasus.lrcore.common.internal.global.storage.sql.relational.postgresql;

import com.zaxxer.hikari.HikariConfig;
import org.postgresql.Driver;

import me.ruasus.lrcore.common.external.plugin.config.PureConfigManager;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class PostgreSQLConnectionFactory {
  private PostgreSQLConnectionFactory() {}

  public static HikariConfig create(final PureConfigManager<?> config) {
    return SQLConnectionFactory.create(
      config,
      Driver.class,
      "jdbc:postgresql://" + config.getString("config", "storage.data.address", "")
        + "/" + config.getString("config", "storage.data.database", "")
        + (config.getString("config", "storage.data.params", "").isEmpty()
          ? ""
          : "?" + config.getString("config", "storage.data.params", ""))
    );
  }
}
