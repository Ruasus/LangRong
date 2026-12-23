package me.ruasus.lrcore.common.internal.global.storage.sql.embedded.h2;

import me.ruasus.lrcore.common.internal.global.storage.sql.PureDialect;

public final class H2Dialect extends PureDialect {
  public H2Dialect() {
    super('"');
  }
}
