package me.ruasus.lrcore.common.external.storage.sql.embedded;

import java.sql.Driver;
import java.sql.SQLException;

import me.ruasus.lrcore.common.external.storage.sql.Dialect;

public final class SQLite extends Dialect {
  @Override
  public Driver provideDriver() throws SQLException {
    return new org.sqlite.JDBC();
  }

  @Override
  public String quote(String identifier) {
    return "\"" + identifier.replace("\"", "\"\"") + "\"";
  }

  @Override
  public String scheme() {
    return "sqlite";
  }

  @Override
  public String url(String host, int port, String database, String params) {
    return "jdbc:" + scheme() + ":" + database + (params.isBlank() ? "" : "?" + params);
  }
}