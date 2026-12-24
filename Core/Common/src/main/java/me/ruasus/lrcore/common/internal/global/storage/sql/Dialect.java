package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.util.UUID;

public interface Dialect {
  String quote(String identifier);

  String getType(Class<?> type);

  /**
   * Identifies supported Java types for SQL columns.
   */
  enum Type {
    STRING(String.class),
    UUID(UUID.class),
    INTEGER(Integer.class),
    LONG(Long.class),
    BOOLEAN(Boolean.class);

    private final Class<?> type;

    Type(final Class<?> type) {
      this.type = type;
    }

    public Class<?> getType() {
      return type;
    }
  }
}
