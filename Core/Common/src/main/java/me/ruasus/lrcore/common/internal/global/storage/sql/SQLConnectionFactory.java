package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.sql.Driver;

import com.zaxxer.hikari.HikariConfig;

import me.ruasus.lrcore.common.external.plugin.config.PureConfigManager;

public final class SQLConnectionFactory {
  private SQLConnectionFactory() {}

  public static HikariConfig create(
    final PureConfigManager<?> config,
    final Class<? extends Driver> driver,
    final String protocol,
    final boolean embedded
  ) {
    final HikariConfig hikari = new HikariConfig();
    final String address = config.getString("config", "storage.data.address", "");
    final String database = config.getString("config", "storage.data.database", "");
    final String params = config.getString("config", "storage.data.params", "");
    hikari.setDriverClassName(driver.getName());
    hikari.setJdbcUrl(embedded
      ? "jdbc:" + protocol + ":" + database
      : "jdbc:" + protocol + "://" + address + "/" + database + (params.isEmpty() ? "" : "?" + params)
    );
    hikari.setUsername(config.getString("config", "storage.data.username", ""));
    hikari.setPassword(config.getString("config", "storage.data.password", ""));
    return hikari;
  }
}
