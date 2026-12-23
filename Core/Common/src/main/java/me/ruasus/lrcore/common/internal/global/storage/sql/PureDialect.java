package me.ruasus.lrcore.common.internal.global.storage.sql;

public abstract class PureDialect implements Dialect {
  private final char quote;

  protected PureDialect(final char quote) {
    this.quote = quote;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String quote(final String identifier) {
    return quote + identifier.replace(String.valueOf(quote), String.valueOf(quote) + quote) + quote;
  }
}
