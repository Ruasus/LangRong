package me.ruasus.lrcore.common.internal.global.storage.sql.relational.postgresql;

import me.ruasus.lrcore.common.internal.global.storage.sql.PureDialect;

public final class PostgreSQLDialect extends PureDialect {
  public PostgreSQLDialect() {
    super('"');
  }
}
