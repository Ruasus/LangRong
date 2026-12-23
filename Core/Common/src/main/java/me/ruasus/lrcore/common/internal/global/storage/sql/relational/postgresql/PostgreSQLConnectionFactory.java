package me.ruasus.lrcore.common.internal.global.storage.sql.relational.postgresql;

import com.zaxxer.hikari.HikariConfig;
import org.postgresql.Driver;

import me.ruasus.lrcore.common.external.plugin.config.ConfigSource;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class PostgreSQLConnectionFactory {
  private PostgreSQLConnectionFactory() {}

  public static HikariConfig create(final ConfigSource config) {
    return SQLConnectionFactory.create(config, Driver.class);
  }
}
