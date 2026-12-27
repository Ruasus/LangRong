package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.sql.Driver;

import com.zaxxer.hikari.HikariConfig;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;
import me.ruasus.lrcore.common.external.storage.Method;

public final class SQLConnectionFactory {
  private SQLConnectionFactory() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static HikariConfig create(final LRPlugin plugin, final ConfigReader config, final Class<? extends Driver> driver,
      final Method.Type method, final String protocol, final String defaultAddress) {
    final HikariConfig hikari = new HikariConfig();
    hikari.setDriverClassName(driver.getName());

    final boolean relational = method.getCategory() == Method.Type.Category.RELATIONAL;
    final String database = method.getCategory() == Method.Type.Category.EMBEDDED
      ? plugin.getBootstrap().getDataDirectory().resolve(method == Method.Type.SQLITE ? "storage.db" : "storage")
        .toAbsolutePath().toString().replace('\\', '/')
      : config.getString("config", "storage.data.database", "minecraft");
    final String params = relational ? config.getString("config", "storage.data.params", "") : "";
    hikari.setJdbcUrl(
      "jdbc:" + protocol
      + (relational ? config.getString("config", "storage.data.address", defaultAddress) + "/" : "")
      + database + (params.isBlank() ? "" : "?" + params)
    );

    if (relational) {
      hikari.setUsername(config.getString("config", "storage.data.username", "root"));
      hikari.setPassword(config.getString("config", "storage.data.password", ""));
    } else if (method == Method.Type.H2) {
      hikari.setUsername("sa");
      hikari.setPassword("");
    }
    return hikari;
  }
}
