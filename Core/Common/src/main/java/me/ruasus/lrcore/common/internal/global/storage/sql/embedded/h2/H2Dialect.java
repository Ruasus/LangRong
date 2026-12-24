package me.ruasus.lrcore.common.internal.global.storage.sql.embedded.h2;

import me.ruasus.langrong.common.internal.global.storage.sql.PureDialect;

public final class H2Dialect extends PureDialect {
  public H2Dialect() {
    super('"');
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getType(final Class<?> type) {
    switch (type.getName()) {
      case "java.lang.String":
        return "VARCHAR(255)";
      case "java.util.UUID":
        return "VARCHAR(36)";
      case "java.lang.Integer":
        return "INTEGER";
      case "java.lang.Long":
        return "BIGINT";
      case "java.lang.Boolean":
        return "BOOLEAN";
      default:
        throw new IllegalArgumentException("Unsupported SQL type: " + type.getName());
    }
  }
}
