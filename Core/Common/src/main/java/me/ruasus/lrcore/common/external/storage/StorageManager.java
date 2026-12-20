package me.ruasus.lrcore.common.external.storage;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public final class StorageManager {
  private final LRPlugin plugin;

  public StorageManager(final LRPlugin plugin) {
    this.plugin = plugin;
  }

  // public static Object create(final LRPlugin plugin, String method) {
  //   method = Strings.upper(method);
  //   try {
  //     final Method.Type type = Method.Type.valueOf(method);
  //     return switch (type.getCategory()) {
  //       case DOCUMENT -> throw new UnsupportedOperationException("Undeveloped operation.");
  //       case EMBEDDED -> throw new UnsupportedOperationException("Undeveloped operation.");
  //       case FILE -> throw new UnsupportedOperationException("Undeveloped operation.");
  //       case RELATIONAL -> throw new UnsupportedOperationException("Undeveloped operation.");
  //     };
  //   } catch (IllegalArgumentException e) {
  //     throw new IllegalArgumentException("Unknown storage_method: " + method, e);
  //   }
  // }

  // private static Dialect provideDialect(final Type type) {
  //   return switch (type) {
  //     case H2 -> new H2();
  //     case SQLITE -> new SQLite();
  //     case MARIADB -> new MariaDB();
  //     case MYSQL -> new MySQL();
  //     case POSTGRESQL -> new PostgreSQL();
  //     default -> throw new IllegalArgumentException(type + " is not a SQL storage type.");
  //   };
  // }
}
