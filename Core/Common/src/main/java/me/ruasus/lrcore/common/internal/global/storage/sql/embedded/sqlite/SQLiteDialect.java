package me.ruasus.lrcore.common.internal.global.storage.sql.embedded.sqlite;

import me.ruasus.lrcore.common.internal.global.storage.sql.Dialect;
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
    switch (Dialect.Type.from(type)) {
      case STRING:
      case UUID:
        return "TEXT";
      case INTEGER:
      case LONG:
      case BOOLEAN:
        return "INTEGER";
      default:
        throw new IllegalArgumentException("Unsupported SQL type: " + type);
    }
  }
}
