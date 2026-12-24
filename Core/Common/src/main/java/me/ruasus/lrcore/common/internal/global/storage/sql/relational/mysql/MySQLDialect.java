package me.ruasus.lrcore.common.internal.global.storage.sql.relational.mysql;

import me.ruasus.lrcore.common.internal.global.storage.sql.Dialect;
import me.ruasus.lrcore.common.internal.global.storage.sql.PureDialect;


public class MySQLDialect extends PureDialect {
  public MySQLDialect() {
    super('`');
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
