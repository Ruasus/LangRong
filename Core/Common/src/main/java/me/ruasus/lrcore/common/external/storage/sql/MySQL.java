package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.SQLException;

import com.mysql.cj.jdbc.Driver;

public class MySQL extends Dialect {
  @Override
  public java.sql.Driver provideDriver() throws SQLException {
    return new Driver();
  }

  @Override
  public final String autoIncrement() {
    return "BIGINT AUTO_INCREMENT";
  }

  @Override
  public final String createDatabase(String name) {
    return "CREATE DATABASE IF NOT EXISTS " + quote(name) + " CHARACTER SET utf8mb4 COLLATE utf8mb4_bin";
  }

  @Override
  public final String dropPrimaryKey(String table) {
    return "DROP PRIMARY KEY";
  }

  @Override
  public final String quote(String identifier) {
    return "`" + identifier.replace("`", "``") + "`";
  }

  @Override
  public String scheme() {
    return "mysql";
  }

  @Override
  public final String tableOptions() {
    return "ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin";
  }
}
