package me.ruasus.lrcore.common.internal.global.storage.sql;

public abstract class PureDialect implements Dialect {
  /**
   * {@inheritDoc}
   */
  @Override
  public String quote(final String identifier) {
    return "\"" + identifier.replace("\"", "\"\"") + "\"";
  }
}
