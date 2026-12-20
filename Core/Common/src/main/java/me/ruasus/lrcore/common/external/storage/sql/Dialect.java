package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public abstract class Dialect {
  private static final Set<Class<? extends Dialect>> REGISTERED = ConcurrentHashMap.newKeySet();

  public Dialect() {
    if (!REGISTERED.add(getClass()))
      return;
    try {
      DriverManager.registerDriver(provideDriver());
    } catch (SQLException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  public abstract Driver provideDriver() throws SQLException;

  public abstract String autoIncrement();

  public abstract String createDatabase(String name);

  public abstract String dropPrimaryKey(String table);

  public abstract String quote(String identifier);

  public abstract String scheme();

  public abstract String tableOptions();

  public String url(String host, int port, String database, String params) {
    return "jdbc:" + scheme() + "://" + host + ":" + port + "/" + database + "?" + params;
  }
}
