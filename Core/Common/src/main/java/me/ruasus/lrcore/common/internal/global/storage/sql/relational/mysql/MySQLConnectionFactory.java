package me.ruasus.lrcore.common.internal.global.storage.sql.relational.mysql;

import com.mysql.cj.jdbc.Driver;
import com.zaxxer.hikari.HikariConfig;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;
import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class MySQLConnectionFactory {
  private MySQLConnectionFactory() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static HikariConfig create(final LRPlugin plugin, final ConfigReader config) {
    return SQLConnectionFactory.create(plugin, config, Driver.class, Method.Type.MYSQL, "mysql://", "localhost:3306");
  }
}