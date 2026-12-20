package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;

public abstract class PureSQL {
  public PureSQL() {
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

  public String url(String host, int port, String params) {
    return "jdbc:" + scheme() + "://" + host + ":" + port + "/?" + params;
  }
}