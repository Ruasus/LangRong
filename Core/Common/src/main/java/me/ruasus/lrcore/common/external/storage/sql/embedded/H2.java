package me.ruasus.lrcore.common.external.storage.sql.embedded;

import java.sql.Driver;
import java.sql.SQLException;

import me.ruasus.lrcore.common.external.storage.sql.Dialect;

public final class H2 extends Dialect {
  @Override
  public Driver provideDriver() throws SQLException {
    return org.h2.Driver.load();
  }

  @Override
  public String quote(String identifier) {
    return "\"" + identifier.replace("\"", "\"\"") + "\"";
  }

  @Override
  public String scheme() {
    return "h2";
  }

  @Override
  public String url(String host, int port, String database, String params) {
    return "jdbc:" + scheme() + ":" + (params.isBlank() ? "" : ";" + params);
  }
}