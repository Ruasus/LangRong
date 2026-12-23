package me.ruasus.lrcore.common.internal.global.storage.sql.embedded.sqlite;

import me.ruasus.lrcore.common.internal.global.storage.sql.PureDialect;

public final class SQLiteDialect extends PureDialect {
  public SQLiteDialect() {
    super('"');
  }
}
