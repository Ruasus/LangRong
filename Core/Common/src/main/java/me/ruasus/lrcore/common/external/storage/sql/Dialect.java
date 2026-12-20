package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import me.ruasus.lrcore.common.external.storage.Method;

public abstract class Dialect implements Method {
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

  public abstract String quote(String identifier);

  public abstract String scheme();

  public String url(String host, int port, String database, String params) {
    return "jdbc:" + scheme() + "://" + host + ":" + port + "/" + database + (params.isBlank() ? "" : "?" + params);
  }
}
