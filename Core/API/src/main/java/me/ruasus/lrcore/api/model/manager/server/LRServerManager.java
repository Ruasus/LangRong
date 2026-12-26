package me.ruasus.lrcore.api.model.manager.server;

import java.util.Collection;

import me.ruasus.lrcore.api.model.LRServer;

/**
 * Manages the servers known to the current platform.
 */
public interface LRServerManager {
  /**
   * Gets a server by its identifier.
   *
   * @param id the server identifier
   * @return the matching server, or {@code null} if no server is registered with that identifier
   */
  LRServer getServer(String id);

  /**
   * Gets all servers known to the current platform.
   *
   * @return the known servers
   */
  Collection<LRServer> getServers();
}
