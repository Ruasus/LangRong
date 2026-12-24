package me.ruasus.lrcore.common.internal.global.storage.sql.embedded.h2;

import java.util.UUID;

import me.ruasus.lrcore.common.internal.global.storage.sql.PureDialect;

public final class H2Dialect extends PureDialect {
  public H2Dialect() {
    super('"');
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getType(final Class<?> type) {
    if (type == String.class)
      return "VARCHAR(255)";
    if (type == UUID.class)
      return "VARCHAR(36)";
    if (type == Integer.class)
      return "INTEGER";
    if (type == Long.class)
      return "BIGINT";
    if (type == Boolean.class)
      return "BOOLEAN";
    throw new IllegalArgumentException("Unsupported SQL type: " + type.getName());
  }
}
