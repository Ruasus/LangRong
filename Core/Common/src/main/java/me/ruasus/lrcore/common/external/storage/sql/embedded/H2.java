package me.ruasus.lrcore.common.external.storage.sql.embedded;

import java.nio.file.Path;
import java.sql.Driver;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

  @Override
  public String columnType(final Schema.Type type) {
    return switch (type) {
      case BOOLEAN -> "BOOLEAN";
      case INT -> "INT";
      case LONG, UUID -> "BIGINT";
      case STRING -> "VARCHAR";
    };
  }

  @Override
  public String insertIfAbsent(final String table, final List<String> keys, final List<String> values) {
    final List<String> columns = Stream.concat(keys.stream(), values.stream()).toList();
    final String source = quote("source");
    final String condition = keys.stream().map(key -> quote(table) + "." + quote(key) + " = " + source + "." + quote(key)).collect(Collectors.joining(" AND "));
    final String sourceColumns = columns.stream().map(column -> source + "." + quote(column)).collect(Collectors.joining(", "));
    return "MERGE INTO " + quote(table) + " USING (VALUES (" + placeholders(columns.size()) + ")) AS " + source + " (" + join(columns) + ") ON " + condition + " WHEN NOT MATCHED THEN INSERT (" + join(columns) + ") VALUES (" + sourceColumns + ")";
  }

  @Override
  public String upsert(final String table, final List<String> keys, final List<String> values) {
    final List<String> columns = Stream.concat(keys.stream(), values.stream()).toList();
    return "MERGE INTO " + quote(table) + " (" + join(columns) + ") KEY (" + join(keys) + ") VALUES (" + placeholders(columns.size()) + ")";
  }

  @Override
  public String url(final Settings.Embedded settings, final Path directory) {
    return "jdbc:h2:file:" + directory.resolve("storage").toAbsolutePath() + (settings.params().isEmpty() ? "" : ";" + settings.params());
  }
}
