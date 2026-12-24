package me.ruasus.lrcore.common.internal.global.storage.sql.embedded.sqlite;

import me.ruasus.lrcore.common.internal.global.storage.sql.PureDialect;

public final class SQLiteDialect extends PureDialect {
  public SQLiteDialect() {
    super('"');
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getType(final Class<?> type) {
    switch (type.getName()) {
      case "java.lang.String":
      case "java.util.UUID":
        return "TEXT";
      case "java.lang.Integer":
      case "java.lang.Long":
      case "java.lang.Boolean":
        return "INTEGER";
      default:
        throw new IllegalArgumentException("Unsupported SQL type: " + type.getName());
    }
  }
}
