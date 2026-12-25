package me.ruasus.lrcore.common.internal.global.storage.sql.relational.mariadb;

import com.zaxxer.hikari.HikariConfig;
import org.mariadb.jdbc.Driver;

import me.ruasus.lrcore.common.external.plugin.config.PureConfigManager;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class MariaDBConnectionFactory {
  private MariaDBConnectionFactory() {}

  public static HikariConfig create(final PureConfigManager<?> config) {
    return SQLConnectionFactory.createRelational(config, Driver.class, "mariadb", "localhost:3306");
  }
}
