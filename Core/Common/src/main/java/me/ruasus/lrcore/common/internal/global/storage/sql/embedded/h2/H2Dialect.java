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
