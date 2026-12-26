package me.ruasus.lrcore.common.internal.global.storage.sql;

import com.zaxxer.hikari.HikariConfig;

public record ConnectionKey(String driver, String url, String username, String password) {
  public ConnectionKey(final HikariConfig config) {
    this(config.getDriverClassName(), config.getJdbcUrl(), config.getUsername(), config.getPassword());
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String toString() {
    return "ConnectionKey[driver=" + driver + ", url=" + url + ", username=" + username + ", password=<redacted>]";
  }
}
