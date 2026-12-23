package me.ruasus.lrcore.common.internal.global.storage.sql.embedded.h2;

import com.zaxxer.hikari.HikariConfig;
import org.h2.Driver;

import me.ruasus.lrcore.common.external.plugin.config.ConfigSource;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLConnectionFactory;

public final class H2ConnectionFactory {
  private H2ConnectionFactory() {}

  public static HikariConfig create(final ConfigSource config) {
    return SQLConnectionFactory.create(config, Driver.class);
  }
}
