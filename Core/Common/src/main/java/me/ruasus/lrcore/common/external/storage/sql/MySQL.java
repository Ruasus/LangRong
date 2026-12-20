package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.SQLException;
import java.util.Set;

import com.mysql.cj.jdbc.Driver;

public class MySQL extends PureSQL {
  @Override
  public java.sql.Driver provideDriver() throws SQLException {
    return new Driver();
  }

  @Override
  public final String autoIncrement() {
    return "BIGINT AUTO_INCREMENT";
  }

  @Override
  public final String quote(String identifier) {
    return "`" + identifier.replace("`", "``") + "`";
  }

  @Override
  public Set<String> provideSSLModes() {
    return Set.of("disabled", "preferred", "required", "verify_ca", "verify_identity");
  }
}
