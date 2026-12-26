package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.sql.Connection;
import java.sql.SQLException;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public abstract class SQLStorage {
  private final ConnectionPoolRegistry pools;
  private final String key;
  private final HikariDataSource dataSource;
  private volatile Dialect dialect;

  protected SQLStorage(final ConnectionPoolRegistry pools, final String key, final HikariConfig config, final Dialect dialect) {
    this.pools = pools;
    this.key = key;
    this.dataSource = pools.acquire(key, config);
    this.dialect = dialect;
  }

  protected final Connection getConnection() throws SQLException {
    return dataSource.getConnection();
  }

  protected final Dialect getDialect() {
    return dialect;
  }

  protected final void replaceDialect(final Dialect dialect) {
    this.dialect = dialect;
  }

  public final void close() {
    pools.release(key);
  }
}
