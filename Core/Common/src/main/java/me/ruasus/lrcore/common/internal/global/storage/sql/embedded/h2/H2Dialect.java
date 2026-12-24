package me.ruasus.lrcore.common.internal.global.storage.sql.embedded.h2;

import me.ruasus.lrcore.common.internal.global.storage.sql.Dialect;
import me.ruasus.lrcore.common.internal.global.storage.sql.PureDialect;

public final class H2Dialect extends PureDialect {
  public H2Dialect() {
    super('"');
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
