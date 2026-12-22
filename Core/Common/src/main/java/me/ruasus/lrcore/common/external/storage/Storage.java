package me.ruasus.lrcore.common.external.storage;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;

/**
 * Provides shared storage registration for plugins.
 */
public interface Storage {
  /**
   * Registers a plugin schema and returns its repository.
   *
   * @param plugin the owning plugin
   * @param schema the schema to register
   * @param <K> the repository key type
   * @param <V> the repository value type
   * @return the registered repository
   */
  <K, V> Repository<K, V> register(LRPlugin plugin, Schema<K, V> schema);

  /**
   * Unregisters all schemas registered by a plugin.
   *
   * @param plugin the plugin to unregister
   */
  void unregister(LRPlugin plugin);
}
