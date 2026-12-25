package me.ruasus.lrcore.common.internal.global.storage.sql.relational.mariadb;

import com.zaxxer.hikari.HikariConfig;
import org.mariadb.jdbc.Driver;

import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class MariaDBConnectionFactory {
  private MariaDBConnectionFactory() {}

  public static HikariConfig create(final ConfigReader config) {
    final String url = "jdbc:mariadb://"
      + config.getString("config", "storage.data.address", "localhost:3306") + "/"
      + config.getString("config", "storage.data.database", "minecraft") + "?"
      + config.getString("config", "storage.data.params", "");
    return SQLConnectionFactory.create(config, Driver.class, url, "root");
  }
}
