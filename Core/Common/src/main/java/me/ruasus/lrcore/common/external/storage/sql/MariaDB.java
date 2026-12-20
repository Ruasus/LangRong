package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.SQLException;
import java.util.Set;

import org.mariadb.jdbc.Driver;

public final class MariaDB extends MySQL {
  @Override
  public java.sql.Driver provideDriver() throws SQLException {
    return new Driver();
  }

  @Override
  public Set<String> provideSSLModes() {
    return Set.of("disable", "trust", "verify-ca", "verify-full");
  }
}
