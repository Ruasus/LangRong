package me.ruasus.lrcore.common.external.storage.sql.embedded;

import java.nio.file.Path;
import java.sql.Driver;
import java.sql.SQLException;
import java.util.List;

import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.Settings;
import me.ruasus.lrcore.common.external.storage.sql.Dialect;

public final class H2 extends Dialect {
  /**
   * {@inheritDoc}
   */
  @Override
  public Method.Type getType() {
    return Method.Type.H2;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Driver provideDriver() throws SQLException {
    return org.h2.Driver.load();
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
      case BOOLEAN -> "BOOLEAN";
      case INT -> "INTEGER";
      case LONG -> "BIGINT";
      case UUID -> "CHAR(36)";
      case STRING -> "VARCHAR(255)";
    };
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String insertIfAbsent(final String table, final List<String> keys, final List<String> values) {
    return "INSERT IGNORE INTO " + quote(table) + " (" + join(keys) + (values.isEmpty() ? "" : ", " + join(values)) + ") VALUES (" + placeholders(keys.size() + values.size()) + ")";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String upsert(final String table, final List<String> keys, final List<String> values) {
    return "MERGE INTO " + quote(table) + " (" + join(keys) + ", " + join(values) + ") KEY (" + join(keys) + ") VALUES (" + placeholders(keys.size() + values.size()) + ")";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String url(final Settings.Embedded settings, final Path directory) {
    String url = "jdbc:h2:" + directory.resolve("storage").toAbsolutePath() + ";MODE=MySQL";
    return settings.params().isEmpty() ? url : url + ";" + settings.params();
  }
}
