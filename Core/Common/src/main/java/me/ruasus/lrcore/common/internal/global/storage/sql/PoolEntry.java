package me.ruasus.lrcore.common.internal.global.storage.sql;

import com.zaxxer.hikari.HikariDataSource;

import me.ruasus.lrcore.common.external.model.manager.CountManager;

public final class PoolEntry extends CountManager {
  private final HikariDataSource dataSource;

  public PoolEntry(final HikariDataSource dataSource) {
    this.dataSource = dataSource;
  }

  public HikariDataSource getDataSource() {
    return dataSource;
  }
}
