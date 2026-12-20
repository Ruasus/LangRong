package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.utils.Strings;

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

  public abstract Method.Type getType();

  public abstract Driver provideDriver() throws SQLException;

  public abstract String quote(String identifier);

  public String url(String host, int port, String database, String params) {
    return "jdbc:" + Strings.lower(getType().name()) + "://" + host + ":" + port + "/" + database + (params.isBlank() ? "" : "?" + params);
  }
}
