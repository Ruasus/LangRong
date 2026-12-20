package me.ruasus.lrcore.common.external.storage.sql.relational;

import java.sql.Driver;
import java.sql.SQLException;

import me.ruasus.lrcore.common.external.storage.sql.Dialect;

public final class PostgreSQL extends Dialect {
  @Override
  public Driver provideDriver() throws SQLException {
    return new org.postgresql.Driver();
  }

  @Override
  public String quote(String identifier) {
    return "\"" + identifier.replace("\"", "\"\"") + "\"";
  }

  @Override
  public String scheme() {
    return "postgresql";
  }
}
