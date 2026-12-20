package me.ruasus.lrcore.common.external.storage;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.Method.Type;
import me.ruasus.lrcore.common.external.storage.sql.Dialect;
import me.ruasus.lrcore.common.external.storage.sql.SQLManager;
import me.ruasus.lrcore.common.external.storage.sql.embedded.H2;
import me.ruasus.lrcore.common.external.storage.sql.embedded.SQLite;
import me.ruasus.lrcore.common.external.storage.sql.relational.MariaDB;
import me.ruasus.lrcore.common.external.storage.sql.relational.MySQL;
import me.ruasus.lrcore.common.external.storage.sql.relational.PostgreSQL;
import me.ruasus.lrcore.common.external.utils.Strings;

public final class StorageDispatcher {
  private StorageDispatcher() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static Object create(final LRPlugin plugin, String method, final SQLManager.Config sqlConfig) {
    method = Strings.upper(method);
    try {
      final Method.Type type = Method.Type.valueOf(method);
      return switch (type.getCategory()) {
        case DOCUMENT -> throw new UnsupportedOperationException("Undeveloped operation.");
        case EMBEDDED -> new SQLManager(plugin, provideDialect(type), sqlConfig);
        case FILE -> throw new UnsupportedOperationException("Undeveloped operation.");
        case RELATIONAL -> new SQLManager(plugin, provideDialect(type), sqlConfig);
      };
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Unknown storage_method: " + method, e);
    }
  }

  private static Dialect provideDialect(final Type type) {
    return switch (type) {
      case H2 -> new H2();
      case SQLITE -> new SQLite();
      case MARIADB -> new MariaDB();
      case MYSQL -> new MySQL();
      case POSTGRESQL -> new PostgreSQL();
      default -> throw new IllegalArgumentException(type + " is not a SQL storage type.");
    };
  }
}
