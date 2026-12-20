package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Set;

import org.postgresql.Driver;

public final class PostgreSQL implements Dialect {
  static {
    try {
      DriverManager.registerDriver(new Driver());
    } catch (SQLException e) {
      throw new ExceptionInInitializerError(e);
    }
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
  public Set<String> provideSSLModes() {
    return Set.of("disable", "allow", "prefer", "require", "verify-ca", "verify-full");
  }
}
