package me.ruasus.lrcore.common.external.storage;

/**
 * Manages storage schemas and repositories owned by a plugin.
 */
public interface Storage {
  <K, V> Repository<K, V> register(Schema<K, V> schema);

  void close();
}
