package me.ruasus.lrcore.common.external.storage.sql.embedded;

import java.sql.Driver;
import java.sql.SQLException;

import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.sql.Dialect;

public final class SQLite extends Dialect {
  /**
   * {@inheritDoc}
   */
  @Override
  public Method.Type getType() {
    return Method.Type.SQLITE;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Driver provideDriver() throws SQLException {
    return new org.sqlite.JDBC();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String quote(String identifier) {
    return "\"" + identifier.replace("\"", "\"\"") + "\"";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String scheme() {
    return "sqlite";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String url(String host, int port, String database, String params) {
    return "jdbc:" + scheme() + ":" + database + (params.isBlank() ? "" : "?" + params);
  }
}
