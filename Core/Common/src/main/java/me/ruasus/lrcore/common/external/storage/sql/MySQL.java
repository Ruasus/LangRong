package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Set;

import com.mysql.cj.jdbc.Driver;

public final class MySQL implements Dialect {
  static {
    try {
      DriverManager.registerDriver(new Driver());
    } catch (SQLException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  @Override
  public String autoIncrement() {
    return "BIGINT AUTO_INCREMENT";
  }

  @Override
  public String quote(String identifier) {
    return "`" + identifier.replace("`", "``") + "`";
  }

  @Override
  public Set<String> provideSSLModes() {
    return Set.of("disabled", "preferred", "required", "verify_ca", "verify_identity");
  }
}
