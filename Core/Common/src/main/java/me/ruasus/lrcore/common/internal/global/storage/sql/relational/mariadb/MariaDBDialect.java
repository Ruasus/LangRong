package me.ruasus.lrcore.common.internal.global.storage.sql.relational.mariadb;

import me.ruasus.lrcore.common.internal.global.storage.sql.PureDialect;

public final class MariaDBDialect extends PureDialect {
  public MariaDBDialect() {
    super('`');
  }
}
