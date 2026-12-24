package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.util.UUID;

public abstract class PureDialect implements Dialect {
  private final char quote;

  protected PureDialect(final char quote) {
    this.quote = quote;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String quote(final String identifier) {
    final String s = String.valueOf(quote);
    return quote + identifier.replace(s, s + quote) + quote;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getType(final Class<?> type) {
    if (type == String.class || type == UUID.class)
      return type == UUID.class ? "VARCHAR(36)" : "VARCHAR(255)";
    if (type == Integer.class)
      return "INTEGER";
    if (type == Long.class)
      return "BIGINT";
    if (type == Boolean.class)
      return "BOOLEAN";
    throw new IllegalArgumentException("Unsupported SQL type: " + type.getName());
  }
}
