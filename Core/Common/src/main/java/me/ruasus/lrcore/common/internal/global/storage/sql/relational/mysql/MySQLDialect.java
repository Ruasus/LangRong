package me.ruasus.lrcore.common.internal.global.storage.sql.relational.mysql;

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
    switch (type.getSimpleName()) {
      case "String":
        return "VARCHAR(255)";
      case "UUID":
        return "VARCHAR(36)";
      case "Integer":
        return "INTEGER";
      case "Long":
        return "BIGINT";
      case "Boolean":
        return "BOOLEAN";
      default:
        throw new IllegalArgumentException("Unsupported SQL type: " + type);
    }
  }
}
