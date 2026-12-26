package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.sql.Connection;
import java.sql.SQLException;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public abstract class SQLStorage {
  private final ConnectionPoolRegistry pools;
  private final ConnectionKey key;
  private final HikariDataSource dataSource;
  private final Dialect dialect;

  protected SQLStorage(final ConnectionPoolRegistry pools, final HikariConfig config, final Dialect dialect) {
    this.pools = pools;
    this.key = new ConnectionKey(config);
    this.dataSource = pools.acquire(key, config);
    this.dialect = dialect;
  }

  protected final Connection getConnection() throws SQLException {
    return dataSource.getConnection();
  }

  protected final Dialect getDialect() {
    return dialect;
  }

  public final void close() {
    pools.release(key);
  }
}
