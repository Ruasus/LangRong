package me.ruasus.lrcore.api;

import me.ruasus.lrcore.api.model.manager.plugin.AuthenticatePluginManager;

/**
 * Provides backend-only core services.
 */
public interface LRBackendCore extends LRCore {
  /**
   * Gets the manager responsible for authenticated plugins.
   *
   * @return the authenticated plugin manager
   */
  AuthenticatePluginManager getAuthenticatePluginManager();
}
