package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.SQLException;

import org.postgresql.Driver;

public final class PostgreSQL extends PureSQL {
  @Override
  public java.sql.Driver provideDriver() throws SQLException {
    return new Driver();
  }

  @Override
  public String autoIncrement() {
    return "BIGSERIAL";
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
