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
    switch (type.getSimpleName()) {
      case "String":
      case "UUID":
        return "TEXT";
      case "Integer":
      case "Long":
      case "Boolean":
        return "INTEGER";
      default:
        throw new IllegalArgumentException("Unsupported SQL type: " + type);
    }
  }
}
