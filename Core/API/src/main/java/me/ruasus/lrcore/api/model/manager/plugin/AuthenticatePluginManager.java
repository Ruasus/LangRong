package me.ruasus.lrcore.api.model.manager.plugin;

/**
 * Manages the names of plugins that are allowed to authenticate.
 */
public interface AuthenticatePluginManager {
  /**
   * Registers a plugin name as allowed to authenticate.
   *
   * @param name the plugin name to register
   */
  void register(String name);

  /**
   * Removes a plugin name from the authentication allowlist.
   *
   * @param name the plugin name to unregister
   */
  void unregister(String name);

  /**
   * Checks whether the authentication allowlist is empty.
   *
   * @return true if no plugin names are registered
   */
  boolean isEmpty();
}