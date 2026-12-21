package me.ruasus.lrcore.common.external.storage.sql.relational;

import java.sql.Driver;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.sql.Dialect;

public class MySQL extends Dialect {
  /**
   * {@inheritDoc}
   */
  @Override
  public Method.Type getType() {
    return Method.Type.MYSQL;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Driver provideDriver() throws SQLException {
    return new com.mysql.cj.jdbc.Driver();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String quote(String identifier) {
    return "`" + identifier.replace("`", "``") + "`";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String columnType(final Schema.Type type) {
    return switch (type) {
      case BOOLEAN -> "BOOLEAN";
      case INT -> "INT";
      case LONG -> "BIGINT";
      case UUID -> "CHAR(36)";
      case STRING -> "VARCHAR(255)";
    };
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String insertIfAbsent(final String table, final List<String> keys, final List<String> values) {
    return "INSERT IGNORE INTO " + quote(table) + " (" + join(keys) + (values.isEmpty() ? "" : ", " + join(values)) + ") VALUES (" + placeholders(keys.size() + values.size()) + ")";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String upsert(final String table, final List<String> keys, final List<String> values) {
    String updates = values.stream().map(this::quote).map(column -> column + " = VALUES(" + column + ")").collect(Collectors.joining(", "));
    return "INSERT INTO " + quote(table) + " (" + join(keys) + ", " + join(values) + ") VALUES (" + placeholders(keys.size() + values.size()) + ") ON DUPLICATE KEY UPDATE " + updates;
  }
}
