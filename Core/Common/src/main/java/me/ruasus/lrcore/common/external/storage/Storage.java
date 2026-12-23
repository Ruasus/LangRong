package me.ruasus.lrcore.common.external.storage;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;

/**
 * Manages plugin-owned storage schemas and repositories.
 */
public interface Storage {
  <K, V> Repository<K, V> register(LRPlugin plugin, Schema<K, V> schema);

  void unregister(LRPlugin plugin);
}
