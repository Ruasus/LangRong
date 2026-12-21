package me.ruasus.lrcore.common.external.storage;

public sealed interface Settings {
  Method.Type type();

  record Document(Method.Type type, String address, String username, String password, String database, String prefix, String params) implements Settings {
  }

  record Embedded(Method.Type type, String prefix, String params) implements Settings {
  }

  record Local(Method.Type type) implements Settings {
  }

  record Relational(Method.Type type, String address, String username, String password, String database, String prefix, String params, int maximumPoolSize, int minimumIdle, long connectionTimeout, long idleTimeout, long maxLifetime) implements Settings {
  }
}
