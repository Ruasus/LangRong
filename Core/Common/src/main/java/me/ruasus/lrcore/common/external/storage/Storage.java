package me.ruasus.lrcore.common.external.storage;

/**
 * Manages storage schemas and repositories owned by a plugin.
 *
 * <p>Storage operations are synchronous and may perform blocking I/O. Callers must execute them off the platform main thread.</p>
 */
public interface Storage {
  <K, V> Repository<K, V> register(Schema<K, V> schema);

  void close();
}
