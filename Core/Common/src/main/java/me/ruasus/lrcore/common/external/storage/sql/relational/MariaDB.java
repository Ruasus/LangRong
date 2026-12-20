package me.ruasus.lrcore.common.external.storage.sql.relational;

import java.sql.Driver;
import java.sql.SQLException;

import me.ruasus.lrcore.common.external.storage.Method;

public final class MariaDB extends MySQL {
  /**
   * {@inheritDoc}
   */
  @Override
  public Method.Type getType() {
    return Method.Type.MARIADB;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Driver provideDriver() throws SQLException {
    return new org.mariadb.jdbc.Driver();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String scheme() {
    return "mariadb";
  }
}
