package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.sql.Connection;
import java.sql.SQLException;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public abstract class SQLStorage implements AutoCloseable {
  private volatile HikariDataSource dataSource;
  private volatile Dialect dialect;

  protected SQLStorage(final HikariConfig config, final Dialect dialect) {
    this.dataSource = new HikariDataSource(config);
    this.dialect = dialect;
  }

  protected final synchronized Connection getConnection() throws SQLException {
    return dataSource.getConnection();
  }

  protected final Dialect getDialect() {
    return dialect;
  }

  protected final synchronized void replaceDataSource(final HikariConfig config) {
    final HikariDataSource previous = dataSource;
    dataSource = new HikariDataSource(config);
    previous.close();
  }

  protected final void replaceDialect(final Dialect dialect) {
    this.dialect = dialect;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final synchronized void close() {
    dataSource.close();
  }
}
