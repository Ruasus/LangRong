package me.ruasus.lrcore.common.external.storage;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.Method.Type;
import me.ruasus.lrcore.common.external.storage.sql.Dialect;
import me.ruasus.lrcore.common.external.storage.sql.SQLManager;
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
        case DOCUMENT -> throw new UnsupportedOperationException(type + " storage is not implemented.");
        case EMBEDDED -> throw new UnsupportedOperationException(type + " storage is not implemented.");
        case FILE -> throw new UnsupportedOperationException(type + " as a data store is not implemented; FileManager/FileDispatcher only cover bundled config/message resources, not record storage.");
        case RELATIONAL -> new SQLManager(plugin, provideDialect(type), sqlConfig);
      };
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Unknown storage_method: " + method, e);
    }
  }

  private static Dialect provideDialect(final Type type) {
    return switch (type) {
      case MARIADB -> new MariaDB();
      case MYSQL -> new MySQL();
      case POSTGRESQL -> new PostgreSQL();
      default -> throw new IllegalArgumentException(type + " is not a relational storage type.");
    };
  }
}
