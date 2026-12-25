package me.ruasus.lrcore.common.internal.global.storage.sql.embedded.h2;

import com.zaxxer.hikari.HikariConfig;
import org.h2.Driver;

import me.ruasus.lrcore.common.external.plugin.config.PureConfigManager;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class H2ConnectionFactory {
  private H2ConnectionFactory() {}

  public static HikariConfig create(final PureConfigManager<?> config) {
    final String database = config.getString("config", "storage.data.database", "");
    return SQLConnectionFactory.create(config, Driver.class, "jdbc:h2:" + database);
  }
}
