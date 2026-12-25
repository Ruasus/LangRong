package me.ruasus.lrcore.common.internal.global.storage.sql.relational.mysql;

import com.mysql.jdbc.Driver;
import com.zaxxer.hikari.HikariConfig;

import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class MySQLConnectionFactory {
  private MySQLConnectionFactory() {}

  public static HikariConfig create(final ConfigReader config) {
    final String url = "jdbc:mysql://"
      + config.getString("config", "storage.data.address", "localhost:3306") + "/"
      + config.getString("config", "storage.data.database", "minecraft") + "?"
      + config.getString("config", "storage.data.params", "");
    return SQLConnectionFactory.create(config, Driver.class, url, "root");
  }
}
