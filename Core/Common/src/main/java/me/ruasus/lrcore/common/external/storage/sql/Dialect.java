package me.ruasus.lrcore.common.external.storage.sql;

import java.nio.file.Path;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.Settings;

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

  public abstract String columnType(final Schema.Type type);

  public abstract String insertIfAbsent(final String table, final List<String> keys, final List<String> values);

  public abstract String upsert(final String table, final List<String> keys, final List<String> values);

  public abstract String url(final Settings.Embedded settings, final Path directory);

  protected final String join(final List<String> identifiers) {
    return identifiers.stream().map(this::quote).collect(Collectors.joining(", "));
  }

  protected static String placeholders(final int count) {
    return String.join(", ", Collections.nCopies(count, "?"));
  }
}
