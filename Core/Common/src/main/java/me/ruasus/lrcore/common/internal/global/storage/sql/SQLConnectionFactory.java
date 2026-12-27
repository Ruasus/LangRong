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
    final String database = method.getCategory() == Method.Type.Category.EMBEDDED
      ? plugin.getBootstrap().getDataDirectory().resolve(method == Method.Type.SQLITE ? "storage.db" : "storage")
        .toAbsolutePath().toString().replace('\\', '/')
      : config.getString("config", "storage.data.database", "minecraft");
    hikari.setJdbcUrl(
      "jdbc:" + protocol
      + (method.getCategory() == Method.Type.Category.RELATIONAL ? config.getString("config", "storage.data.address", defaultAddress) + "/" : "")
      + database + "?" + config.getString("config", "storage.data.params", "")
    );
    hikari.setUsername(config.getString("config", "storage.data.username", "root"));
    hikari.setPassword(config.getString("config", "storage.data.password", ""));
    return hikari;
  }
}
