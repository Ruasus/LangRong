package me.ruasus.lrcore.common.internal.global.storage.sql.embedded.sqlite;

import com.zaxxer.hikari.HikariConfig;
import org.sqlite.JDBC;

import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class SQLiteConnectionFactory {
  private SQLiteConnectionFactory() {}

  public static HikariConfig create(final ConfigReader config) {
    return SQLConnectionFactory.create(config, JDBC.class, "jdbc:sqlite:" + config.getString("config", "storage.data.database", "minecraft"), "");
  }
}
