package me.ruasus.lrcore.api.model.manager.plugin;

/**
 * Manages registered consumer plugin names.
 */
public interface ConsumerManager {
  /**
   * Registers a consumer plugin name.
   *
   * @param name the plugin name to register
   */
  void register(String name);

  /**
   * Removes a consumer plugin name.
   *
   * @param name the plugin name to unregister
   */
  void unregister(String name);

  /**
   * Checks whether the manager is empty.
   *
   * @return true if no plugin names are registered
   */
  boolean isEmpty();
}