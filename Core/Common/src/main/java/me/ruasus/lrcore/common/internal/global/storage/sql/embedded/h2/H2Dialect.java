package me.ruasus.lrcore.common.internal.global.storage.sql.embedded.h2;

import me.ruasus.lrcore.common.internal.global.storage.sql.PureDialect;


public final class H2Dialect extends PureDialect {
  public H2Dialect() {
    super('"');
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
