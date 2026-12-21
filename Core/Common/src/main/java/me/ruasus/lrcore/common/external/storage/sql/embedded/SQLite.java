package me.ruasus.lrcore.common.external.storage.sql.embedded;

import java.sql.Driver;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.sql.Dialect;

public final class SQLite extends Dialect {
  /**
   * {@inheritDoc}
   */
  @Override
  public Method.Type getType() {
    return Method.Type.SQLITE;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Driver provideDriver() throws SQLException {
    return new org.sqlite.JDBC();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String quote(String identifier) {
    return "\"" + identifier.replace("\"", "\"\"") + "\"";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String columnType(final Schema.Type type) {
    return switch (type) {
      case BOOLEAN, INT, LONG, UUID -> "INTEGER";
      case STRING -> "TEXT";
    };
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String insertIfAbsent(final String table, final List<String> keys, final List<String> values) {
    return "INSERT INTO " + quote(table) + " (" + join(keys) + (values.isEmpty() ? "" : ", " + join(values)) + ") VALUES (" + placeholders(keys.size() + values.size()) + ") ON CONFLICT (" + join(keys) + ") DO NOTHING";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String upsert(final String table, final List<String> keys, final List<String> values) {
    String updates = values.stream()
      .map(this::quote)
      .map(column -> column + " = excluded." + column)
      .collect(Collectors.joining(", "));
    return "INSERT INTO " + quote(table) + " (" + join(keys) + ", " + join(values) + ") VALUES (" + placeholders(keys.size() + values.size()) + ") ON CONFLICT (" + join(keys) + ") DO UPDATE SET " + updates;
  }
}
