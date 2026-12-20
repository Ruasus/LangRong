package me.ruasus.lrcore.common.external.storage.sql.relational;

import java.sql.Driver;
import java.sql.SQLException;

import me.ruasus.lrcore.common.external.storage.sql.Dialect;

public class MySQL extends Dialect {
  @Override
  public Driver provideDriver() throws SQLException {
    return new com.mysql.cj.jdbc.Driver();
  }

  @Override
  public final String quote(String identifier) {
    return "`" + identifier.replace("`", "``") + "`";
  }

  @Override
  public String scheme() {
    return "mysql";
  }
}
