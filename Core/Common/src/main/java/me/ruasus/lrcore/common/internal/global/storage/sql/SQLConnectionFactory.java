package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.sql.Driver;

import com.zaxxer.hikari.HikariConfig;

import me.ruasus.lrcore.common.external.plugin.config.ConfigSource;

public final class SQLConnectionFactory {
  private SQLConnectionFactory() {}

  public static HikariConfig create(
    final ConfigSource config,
    final Class<? extends Driver> driver
  ) {
    final HikariConfig hikari = new HikariConfig();
    hikari.setDriverClassName(driver.getName());
    hikari.setJdbcUrl(config.getString("url", ""));
    hikari.setUsername(config.getString("username", ""));
    hikari.setPassword(config.getString("password", ""));
    return hikari;
  }
}
