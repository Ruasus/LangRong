package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.sql.Driver;

import com.zaxxer.hikari.HikariConfig;

import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;

public final class SQLConnectionFactory {
  private SQLConnectionFactory() {}

  public static HikariConfig create(final ConfigReader config, final Class<? extends Driver> driver, final String protocol, final String defaultAddress, final String databaseSeparator, final String defaultUsername) {
    final HikariConfig hikari = new HikariConfig();
    hikari.setDriverClassName(driver.getName());
    hikari.setJdbcUrl("jdbc:" + protocol + config.getString("config", "storage.data.address", defaultAddress) + databaseSeparator + config.getString("config", "storage.data.database", "minecraft") + "?" + config.getString("config", "storage.data.params", ""));
    hikari.setUsername(config.getString("config", "storage.data.username", defaultUsername));
    hikari.setPassword(config.getString("config", "storage.data.password", ""));
    return hikari;
  }
}
