package me.ruasus.lrcore.common.external.storage.sql.relational;

import java.sql.Driver;
import java.sql.SQLException;

public final class MariaDB extends MySQL {
  @Override
  public Driver provideDriver() throws SQLException {
    return new org.mariadb.jdbc.Driver();
  }

  @Override
  public String scheme() {
    return "mariadb";
  }
}
