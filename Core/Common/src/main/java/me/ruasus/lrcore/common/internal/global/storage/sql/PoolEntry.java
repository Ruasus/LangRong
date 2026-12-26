package me.ruasus.lrcore.common.internal.global.storage.sql;

import com.zaxxer.hikari.HikariDataSource;

public final class PoolEntry {
  private final HikariDataSource dataSource;
  private int references;

  public PoolEntry(final HikariDataSource dataSource) {
    this.dataSource = dataSource;
  }

  public HikariDataSource getDataSource() {
    return dataSource;
  }

  public void increment() {
    references++;
  }

  public boolean decrement() {
    return --references == 0;
  }
}
