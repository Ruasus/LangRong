package me.ruasus.lrcore.common.internal.global.storage.sql.mysql;

import com.mysql.jdbc.Driver;
import com.zaxxer.hikari.HikariConfig;

import me.ruasus.lrcore.common.external.plugin.config.ConfigSource;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class MySQLConnectionFactory {
  private MySQLConnectionFactory() {}

  public static HikariConfig create(final ConfigSource config) {
    return SQLConnectionFactory.create(config, Driver.class);
  }
}
