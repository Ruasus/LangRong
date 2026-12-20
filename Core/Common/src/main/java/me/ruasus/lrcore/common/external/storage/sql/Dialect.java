package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;

public abstract class Dialect {
  public Dialect() {
    try {
      DriverManager.registerDriver(provideDriver());
    } catch (SQLException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  public abstract Driver provideDriver() throws SQLException;
  
  public abstract String autoIncrement();

  public abstract String quote(String identifier);

  public abstract String scheme();

  public String url(String host, int port, String database, String params) {
    return "jdbc:" + scheme() + "://" + host + ":" + port + "/" + database + "?" + params;
  }
}