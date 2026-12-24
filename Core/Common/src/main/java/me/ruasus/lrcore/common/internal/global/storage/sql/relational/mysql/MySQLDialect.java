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
    return switch (type.getSimpleName()) {
      case "String" -> "VARCHAR(255)";
      case "UUID" -> "VARCHAR(36)";
      case "Integer" -> "INTEGER";
      case "Long" -> "BIGINT";
      case "Boolean" -> "BOOLEAN";
      default -> throw new IllegalArgumentException("Unsupported SQL type: " + type);
    };
  }
}
