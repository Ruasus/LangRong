package me.ruasus.lrcore.common.internal.global.storage.sql.embedded.sqlite;

import com.zaxxer.hikari.HikariConfig;
import org.sqlite.JDBC;

import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;
import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class SQLiteConnectionFactory {
  private SQLiteConnectionFactory() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static HikariConfig create(final ConfigReader config) {
    return SQLConnectionFactory.create(config, JDBC.class, Method.Type.SQLITE, "sqlite:", "");
  }
}