package me.ruasus.lrcore.common.internal.global.storage.sql.relational.mysql;

import me.ruasus.lrcore.common.internal.global.storage.sql.Dialect;
import me.ruasus.lrcore.common.internal.global.storage.sql.PureDialect;

public class MySQLDialect extends PureDialect {
  public MySQLDialect() {
    super('`');
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getType(final Dialect.Type type) {
    return switch (type) {
      case STRING -> "VARCHAR(255)";
      case UUID -> "VARCHAR(36)";
      case INTEGER -> "INTEGER";
      case LONG -> "BIGINT";
      case BOOLEAN -> "BOOLEAN";
    };
  }
}
