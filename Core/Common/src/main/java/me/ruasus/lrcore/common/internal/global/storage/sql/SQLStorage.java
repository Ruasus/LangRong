package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.sql.Connection;
import java.sql.SQLException;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public abstract class SQLStorage implements AutoCloseable {
  private volatile SQLRuntime runtime;

  protected SQLStorage(final HikariConfig config, final Dialect dialect) {
    this.runtime = new SQLRuntime(config, dialect);
  }

  protected final Connection getConnection() throws SQLException {
    return runtime.dataSource.getConnection();
  }

  protected final Dialect getDialect() {
    return runtime.dialect;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void close() {
    runtime.dataSource.close();
  }

  private static final class SQLRuntime {
    private final HikariDataSource dataSource;
    private final Dialect dialect;

    private SQLRuntime(final HikariConfig config, final Dialect dialect) {
      this.dataSource = new HikariDataSource(config);
      this.dialect = dialect;
    }
  }
}
