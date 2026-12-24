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
  public String getType(final Class<?> type) {
    switch (Dialect.Type.from(type)) {
      case STRING:
        return "VARCHAR(255)";
      case UUID:
        return "VARCHAR(36)";
      case INTEGER:
        return "INTEGER";
      case LONG:
        return "BIGINT";
      case BOOLEAN:
        return "BOOLEAN";
      default:
        throw new IllegalArgumentException("Unsupported SQL type: " + type);
    }
  }
}
