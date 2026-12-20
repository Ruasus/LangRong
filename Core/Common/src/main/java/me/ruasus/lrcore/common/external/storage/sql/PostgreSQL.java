package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.SQLException;

import org.postgresql.Driver;

public final class PostgreSQL extends Dialect {
  @Override
  public java.sql.Driver provideDriver() throws SQLException {
    return new Driver();
  }

  @Override
  public String autoIncrement() {
    return "BIGSERIAL";
  }

  @Override
  public String createDatabase(String name) {
    return "CREATE DATABASE " + quote(name) + " ENCODING 'UTF8'";
  }

  @Override
  public String dropPrimaryKey(String table) {
    return "DROP CONSTRAINT " + quote(table + "_pkey");
  }

  @Override
  public String quote(String identifier) {
    return "\"" + identifier.replace("\"", "\"\"") + "\"";
  }

  @Override
  public String scheme() {
    return "postgresql";
  }

  @Override
  public String tableOptions() {
    return "";
  }
}
