package me.ruasus.lrcore.common.internal.global.storage.sql;

public interface Dialect {
  String quote(String identifier);

  String getType(Class<?> type);
}
