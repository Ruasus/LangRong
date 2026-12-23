package me.ruasus.lrcore.common.internal.global.storage.sql.relational.mysql;

import me.ruasus.lrcore.common.internal.global.storage.sql.PureDialect;

public class MySQLDialect extends PureDialect {
  public MySQLDialect() {
    super('`');
  }
}
