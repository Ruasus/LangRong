package me.ruasus.lrcore.common.internal.global.storage.sql.embedded.sqlite;

import com.zaxxer.hikari.HikariConfig;
import org.sqlite.JDBC;

import me.ruasus.lrcore.common.external.plugin.config.ConfigSource;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class SQLiteConnectionFactory {
  private SQLiteConnectionFactory() {}

  public static HikariConfig create(final ConfigSource config) {
    return SQLConnectionFactory.create(config, JDBC.class);
  }
}
