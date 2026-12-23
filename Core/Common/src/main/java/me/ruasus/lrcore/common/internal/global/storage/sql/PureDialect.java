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
  public final String quote(final String identifier) {
    final String s = String.valueOf(quote);
    return quote + identifier.replace(s, s + quote) + quote;
  }
}
