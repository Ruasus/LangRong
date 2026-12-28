package me.ruasus.lrcore.api.model;

import java.util.UUID;

/**
 * Represents a player known to the current platform.
 */
public interface LRPlayer extends LRAudience {
  /**
   * Gets the player's unique identifier.
   *
   * @return the player's UUID
   */
  UUID getUUID();

  /**
   * Gets the player's name.
   *
   * @return the player name
   */
  String getName();

  /**
   * Gets the player's avatar URL.
   *
   * @return the avatar URL
   */
  String getAvatar();

  /**
   * Gets the server the player is currently connected to.
   *
   * @return the current server, or {@code null} if no current server is available
   */
  LRServer getCurrentServer();

  /**
   * Gets the server the player was previously connected to.
   *
   * @return the previous server, or {@code null} if no previous server is available
   */
  LRServer getPreviousServer();

  /**
   * Gets the player's prefix after the corresponding event has been dispatched.
   *
   * @return the resulting prefix
   */
  String getPrefix();

  /**
   * Gets the player's suffix after the corresponding event has been dispatched.
   *
   * @return the resulting suffix
   */
  String getSuffix();

  /**
   * Gets the name of the world the player is currently in.
   *
   * @return the world name
   */
  String getWorld();

  /**
   * Gets the player's current network latency.
   *
   * @return the player's ping in milliseconds
   */
  long getPing();
}
