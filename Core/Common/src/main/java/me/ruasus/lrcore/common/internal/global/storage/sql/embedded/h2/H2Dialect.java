package me.ruasus.lrcore.common.internal.global.storage.sql.embedded.h2;

import me.ruasus.langrong.common.internal.global.storage.sql.Dialect;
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
    for (final Dialect.Type sqlType : Dialect.Type.values()) {
      if (sqlType.getType() == type) {
        switch (sqlType) {
          case STRING:
            return "VARCHAR(255)";
          case UUID:
            return "VARCHAR(36)";
          case INTEGER:
            return "INTEGER";
          case LONG:
            return "BIGINT";
          case BOOLEAN:
            return "BOOLEAN";
          default:
            throw new IllegalArgumentException("Unsupported SQL type: " + type);
        }
      }
    }
    throw new IllegalArgumentException("Unsupported SQL type: " + type);
  }
}
