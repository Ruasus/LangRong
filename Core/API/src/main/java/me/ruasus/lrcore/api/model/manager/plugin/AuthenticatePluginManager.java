package me.ruasus.lrcore.api.model.manager.plugin;

/**
 * Manages the number of plugins allowed to authenticate.
 */
public interface AuthenticatePluginManager {
  /**
   * Registers a plugin as allowed to authenticate.
   *
   * @param name the plugin name
   */
  void register(String name);

  /**
   * Removes a plugin from the authentication count.
   *
   * @param name the plugin name
   */
  void unregister(String name);
}