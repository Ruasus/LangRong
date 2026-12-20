package me.ruasus.lrcore.common.external.storage.sql;

import java.util.Set;

public interface Dialect {
  String autoIncrement();

  String quote(String identifier);

  Set<String> provideSSLModes();
}