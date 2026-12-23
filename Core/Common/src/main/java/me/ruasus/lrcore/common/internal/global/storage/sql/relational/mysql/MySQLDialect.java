package me.ruasus.lrcore.common.internal.global.storage.sql.relational.mysql;

import me.ruasus.lrcore.common.internal.global.storage.sql.PureDialect;

public final class MySQLDialect extends PureDialect {
  public MySQLDialect() {
    super('`');
  }
}
