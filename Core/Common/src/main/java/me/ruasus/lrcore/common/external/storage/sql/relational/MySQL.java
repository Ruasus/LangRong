package me.ruasus.lrcore.common.external.storage.sql.relational;

import java.sql.Driver;
import java.sql.SQLException;

import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.sql.Dialect;

public class MySQL extends Dialect {
  /**
   * {@inheritDoc}
   */
  @Override
  public Method.Type getType() {
    return Method.Type.MYSQL;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Driver provideDriver() throws SQLException {
    return new com.mysql.cj.jdbc.Driver();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String quote(String identifier) {
    return "`" + identifier.replace("`", "``") + "`";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String scheme() {
    return "mysql";
  }
}
