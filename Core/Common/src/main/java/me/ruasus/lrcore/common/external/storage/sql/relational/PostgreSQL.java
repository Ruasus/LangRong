package me.ruasus.lrcore.common.external.storage.sql.relational;

import java.sql.Driver;
import java.sql.SQLException;

import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.sql.Dialect;

public final class PostgreSQL extends Dialect {
  /**
   * {@inheritDoc}
   */
  @Override
  public Method.Type getType() {
    return Method.Type.POSTGRESQL;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Driver provideDriver() throws SQLException {
    return new org.postgresql.Driver();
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
    return "postgresql";
  }
}
