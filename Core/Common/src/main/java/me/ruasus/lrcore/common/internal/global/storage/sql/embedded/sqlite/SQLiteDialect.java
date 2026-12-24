package me.ruasus.lrcore.common.internal.global.storage.sql.embedded.sqlite;

import java.util.UUID;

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
    if (type == String.class || type == UUID.class)
      return "TEXT";
    if (type == Integer.class || type == Long.class || type == Boolean.class)
      return "INTEGER";
    throw new IllegalArgumentException("Unsupported SQL type: " + type.getName());
  }
}
