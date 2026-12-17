package me.ruasus.lrcore.api.model.manager.player;

import java.util.UUID;

import me.ruasus.lrcore.api.model.LRPlayer;

/**
 * Manages the players known to the current platform.
 */
public interface LRPlayerManager {
  /**
   * Gets a player by their unique identifier.
   *
   * @param uuid the player's UUID
   * @return the matching player, or {@code null} if no player is registered with that UUID
   */
  LRPlayer getPlayer(UUID uuid);
}
