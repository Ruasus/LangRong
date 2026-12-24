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
    return switch (type.getSimpleName()) {
      case "String", "UUID" -> "TEXT";
      case "Integer", "Long", "Boolean" -> "INTEGER";
      default -> throw new IllegalArgumentException("Unsupported SQL type: " + type);
    };
  }
}
