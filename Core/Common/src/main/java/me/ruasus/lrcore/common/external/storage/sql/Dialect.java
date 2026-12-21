package me.ruasus.lrcore.common.external.storage.sql;

public interface Dialect {
  public abstract String quote(String identifier);
}
