package me.ruasus.lrcore.common.internal.global.storage.sql.relational.postgresql;

import com.zaxxer.hikari.HikariConfig;
import org.postgresql.Driver;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;
import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class PostgreSQLConnectionFactory {
  private PostgreSQLConnectionFactory() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static HikariConfig create(final LRPlugin plugin, final ConfigReader config) {
    return SQLConnectionFactory.create(plugin, config, Driver.class, Method.Type.POSTGRESQL, "postgresql://", "localhost:5432");
  }
}