package me.ruasus.lrcore.common.internal.global.storage.sql.relational.postgresql;

import com.zaxxer.hikari.HikariConfig;
import org.postgresql.Driver;

import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class PostgreSQLConnectionFactory {
  private PostgreSQLConnectionFactory() {}

  public static HikariConfig create(final ConfigReader config) {
    final String url = "jdbc:postgresql://"
      + config.getString("config", "storage.data.address", "localhost:5432") + "/"
      + config.getString("config", "storage.data.database", "minecraft") + "?"
      + config.getString("config", "storage.data.params", "");
    return SQLConnectionFactory.create(config, Driver.class, url, "");
  }
}
