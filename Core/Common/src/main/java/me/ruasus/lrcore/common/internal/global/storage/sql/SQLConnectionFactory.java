package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.sql.Driver;

import com.zaxxer.hikari.HikariConfig;

import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;

public final class SQLConnectionFactory {
  private SQLConnectionFactory() {}

  public static HikariConfig create(final ConfigReader config, final Class<? extends Driver> driver, final String protocol) {
    return createConfig(config, driver, "jdbc:" + protocol + config.getString("config", "storage.data.database", "minecraft") + "?" + config.getString("config", "storage.data.params", ""));
  }

  public static HikariConfig create(final ConfigReader config, final Class<? extends Driver> driver, final String protocol, final String defaultAddress, final String databaseSeparator) {
    return createConfig(config, driver, "jdbc:" + protocol + config.getString("config", "storage.data.address", defaultAddress) + databaseSeparator + config.getString("config", "storage.data.database", "minecraft") + "?" + config.getString("config", "storage.data.params", ""));
  }

  private static HikariConfig createConfig(final ConfigReader config, final Class<? extends Driver> driver, final String jdbcUrl) {
    final HikariConfig hikari = new HikariConfig();
    hikari.setDriverClassName(driver.getName());
    hikari.setJdbcUrl(jdbcUrl);
    hikari.setUsername(config.getString("config", "storage.data.username", "root"));
    hikari.setPassword(config.getString("config", "storage.data.password", ""));
    return hikari;
  }
}
