package me.ruasus.lrcore.common.external.storage.sql.relational;

import me.ruasus.lrcore.common.external.storage.sql.Dialect;

public class MySQL implements Dialect {
  /**
   * {@inheritDoc}
   */
  @Override
  public final String quote(String identifier) {
    return "`" + identifier.replace("`", "``") + "`";
  }
}
