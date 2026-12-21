package me.ruasus.lrcore.common.external.storage.sql.embedded;

import me.ruasus.lrcore.common.external.storage.sql.Dialect;

public final class H2 implements Dialect {
  /**
   * {@inheritDoc}
   */
  @Override
  public String quote(String identifier) {
    return "\"" + identifier.replace("\"", "\"\"") + "\"";
  }
}
