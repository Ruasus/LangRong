package me.ruasus.lrcore.common.internal.global.storage.sql;

import com.zaxxer.hikari.HikariConfig;

public record ConnectionKey(String driver, String url, String username, String password, int maximumPoolSize, int minimumIdle,
    long connectionTimeout, long idleTimeout, long maxLifetime) {
  public ConnectionKey(final HikariConfig config) {
    this(config.getDriverClassName(), config.getJdbcUrl(), config.getUsername(), config.getPassword(), config.getMaximumPoolSize(),
      config.getMinimumIdle(), config.getConnectionTimeout(), config.getIdleTimeout(), config.getMaxLifetime());
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String toString() {
    return "ConnectionKey[driver=" + driver + ", credentials=REDACTED]";
  }
}
