package me.ruasus.lrcore.common.external.storage.sql.relational;

import me.ruasus.lrcore.common.external.storage.sql.Dialect;

public final class PostgreSQL implements Dialect {
  /**
   * {@inheritDoc}
   */
  @Override
  public String quote(String identifier) {
    return "\"" + identifier.replace("\"", "\"\"") + "\"";
  }
}
