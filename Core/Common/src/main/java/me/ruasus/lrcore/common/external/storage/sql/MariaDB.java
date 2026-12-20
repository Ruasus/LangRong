package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.SQLException;
import org.mariadb.jdbc.Driver;

public final class MariaDB extends MySQL {
  @Override
  public java.sql.Driver provideDriver() throws SQLException {
    return new Driver();
  }

  @Override
  public String scheme() {
    return "mariadb";
  }
}
