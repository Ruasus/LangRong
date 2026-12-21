package me.ruasus.lrcore.api.model;

/**
 * Represents a server known to the current platform.
 */
public interface LRServer {
  /**
   * Gets the server identifier.
   *
   * @return the server identifier
   */
  String getId();

  /**
   * Gets the server's display name.
   *
   * @return the display name
   */
  String getDisplay();

  /**
   * Gets the maximum number of players the server supports.
   *
   * @return the maximum player count
   */
  int getMaxPlayers();
}
