package me.ruasus.lrcore.common.external.storage.sql.embedded;

import java.nio.file.Path;
import java.sql.Driver;
import java.sql.SQLException;
import java.util.List;

import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.Settings;
import me.ruasus.lrcore.common.external.storage.sql.Dialect;

public final class H2 extends Dialect {
  /**
   * {@inheritDoc}
   */
  @Override
  public Method.Type getType() {
    return Method.Type.H2;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Driver provideDriver() throws SQLException {
    return org.h2.Driver.load();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String quote(String identifier) {
    return "\"" + identifier.replace("\"", "\"\"") + "\"";
  }
}
