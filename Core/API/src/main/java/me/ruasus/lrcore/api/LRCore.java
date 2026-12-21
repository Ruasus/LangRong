package me.ruasus.lrcore.api;

import me.ruasus.lrcore.api.event.EventBus;
import me.ruasus.lrcore.api.model.manager.player.LRPlayerManager;
import me.ruasus.lrcore.api.model.manager.plugin.AuthenticatePluginManager;
import me.ruasus.lrcore.api.model.manager.server.LRServerManager;
import me.ruasus.lrcore.api.platform.Platform;

/**
 * Provides access to the core services exposed by the current platform.
 */
public interface LRCore {
  /**
   * Gets the event bus used to subscribe to and publish core events.
   *
   * @return the core event bus
   */
  EventBus getEventBus();

  /**
   * Gets the platform on which the core is running.
   *
   * @return the current platform
   */
  Platform getPlatform();

  /**
   * Gets the manager responsible for accessing and managing players.
   *
   * @return the player manager
   */
  LRPlayerManager getLRPlayerManager();

  /**
   * Gets the manager responsible for accessing and managing servers.
   *
   * @return the server manager
   */
  LRServerManager getLRServerManager();

  /**
   * Gets the manager responsible for authenticated plugins.
   * This operation is only supported on backend platforms.
   *
   * @return the authenticated plugin manager
   * @throws UnsupportedOperationException if the current platform is not a backend
   */
  default AuthenticatePluginManager getAuthenticatePluginManager() {
    throw new UnsupportedOperationException("This method is only supported on backend platforms.");
  }
}