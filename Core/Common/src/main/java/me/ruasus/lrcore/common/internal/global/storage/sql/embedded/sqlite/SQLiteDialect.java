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
  public String getType(final Dialect.Type type) {
    return switch (type) {
      case STRING, UUID -> "TEXT";
      case INTEGER, LONG, BOOLEAN -> "INTEGER";
    };
  }
}
