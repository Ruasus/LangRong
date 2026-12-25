package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.sql.Driver;

import com.zaxxer.hikari.HikariConfig;

import me.ruasus.lrcore.common.external.plugin.config.PureConfigManager;

public final class SQLConnectionFactory {
  private SQLConnectionFactory() {}

  public static HikariConfig create(
    final PureConfigManager<?> config,
    final Class<? extends Driver> driver
  ) {
    final HikariConfig hikari = new HikariConfig();
    hikari.setDriverClassName(driver.getName());
    hikari.setJdbcUrl(config.getString("config", "storage.data.url", ""));
    hikari.setUsername(config.getString("config", "storage.data.username", ""));
    hikari.setPassword(config.getString("config", "storage.data.password", ""));
    return hikari;
  }
}
