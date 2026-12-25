package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.sql.Driver;

import com.zaxxer.hikari.HikariConfig;

import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;

public final class SQLConnectionFactory {
  private SQLConnectionFactory() {}

  public static HikariConfig create(final ConfigReader config, final Class<? extends Driver> driver, final String protocol, final String defaultAddress, final String defaultUsername) {
    final String database = config.getString("config", "storage.data.database", "minecraft");
    final String address = config.getString("config", "storage.data.address", defaultAddress);
    final String params = config.getString("config", "storage.data.params", "");
    final HikariConfig hikari = new HikariConfig();
    hikari.setDriverClassName(driver.getName());
    hikari.setJdbcUrl("jdbc:" + protocol + address + database + "?" + params);
    hikari.setUsername(config.getString("config", "storage.data.username", defaultUsername));
    hikari.setPassword(config.getString("config", "storage.data.password", ""));
    return hikari;
  }
}
