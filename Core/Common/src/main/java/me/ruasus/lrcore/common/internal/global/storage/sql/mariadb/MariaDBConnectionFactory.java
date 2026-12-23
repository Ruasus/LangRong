package me.ruasus.lrcore.common.internal.global.storage.sql.mariadb;

import com.zaxxer.hikari.HikariConfig;

import me.ruasus.lrcore.common.external.plugin.config.ConfigSource;

public final class MariaDBConnectionFactory {
  private MariaDBConnectionFactory() {}

  public static HikariConfig create(final ConfigSource config) {
    final HikariConfig hikari = new HikariConfig();
    hikari.setDriverClassName("org.mariadb.jdbc.Driver");
    hikari.setJdbcUrl(config.getString("url", ""));
    hikari.setUsername(config.getString("username", ""));
    hikari.setPassword(config.getString("password", ""));
    return hikari;
  }
}
