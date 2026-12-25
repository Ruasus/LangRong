package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.sql.Driver;

import com.zaxxer.hikari.HikariConfig;

import me.ruasus.lrcore.common.external.plugin.config.PureConfigManager;

public final class SQLConnectionFactory {
  private SQLConnectionFactory() {}

  public static HikariConfig createEmbedded(
    final PureConfigManager<?> config,
    final Class<? extends Driver> driver,
    final String url
  ) {
    final HikariConfig hikari = new HikariConfig();
    hikari.setDriverClassName(driver.getName());
    hikari.setJdbcUrl(url);
    hikari.setUsername(config.getString("config", "storage.data.username", ""));
    hikari.setPassword(config.getString("config", "storage.data.password", ""));
    return hikari;
  }

  public static HikariConfig createRelation(
    final PureConfigManager<?> config,
    final Class<? extends Driver> driver,
    final String protocol,
    final String defaultAddress
  ) {
    return createEmbedded(config, driver, "jdbc:" + protocol + "://" + config.getString("config", "storage.data.address", defaultAddress) + "/" + config.getString("config", "storage.data.database", "") + "?" + config.getString("config", "storage.data.params", ""));
  }
}
