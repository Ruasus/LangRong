package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.util.UUID;

public enum SQLType {
  STRING,
  UUID,
  INTEGER,
  LONG,
  BOOLEAN;

  public static SQLType from(final Class<?> type) {
    if (type == String.class)
      return STRING;
    if (type == UUID.class)
      return UUID;
    if (type == Integer.class)
      return INTEGER;
    if (type == Long.class)
      return LONG;
    if (type == Boolean.class)
      return BOOLEAN;
    throw new IllegalArgumentException("Unsupported SQL type: " + type);
  }
}
