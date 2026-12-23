package me.ruasus.lrcore.common.internal.global.storage.sql.relational.mariadb;

import com.zaxxer.hikari.HikariConfig;
import org.mariadb.jdbc.Driver;

import me.ruasus.lrcore.common.external.plugin.config.ConfigSource;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class MariaDBConnectionFactory {
  private MariaDBConnectionFactory() {}

  public static HikariConfig create(final ConfigSource config) {
    return SQLConnectionFactory.create(config, Driver.class);
  }
}
