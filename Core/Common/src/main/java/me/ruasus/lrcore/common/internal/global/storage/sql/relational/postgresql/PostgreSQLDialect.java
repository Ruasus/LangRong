package me.ruasus.lrcore.common.internal.global.storage.sql.relational.postgresql;

import me.ruasus.lrcore.common.internal.global.storage.sql.Dialect;
import me.ruasus.lrcore.common.internal.global.storage.sql.PureDialect;

public final class PostgreSQLDialect extends PureDialect {
  public PostgreSQLDialect() {
    super('"');
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getType(final Dialect.Type type) {
    return switch (type) {
      case STRING -> "VARCHAR(255)";
      case UUID -> "VARCHAR(36)";
      case INTEGER -> "INTEGER";
      case LONG -> "BIGINT";
      case BOOLEAN -> "BOOLEAN";
    };
  }
}
