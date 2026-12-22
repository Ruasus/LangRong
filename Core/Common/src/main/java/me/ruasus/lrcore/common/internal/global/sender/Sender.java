package me.ruasus.lrcore.common.internal.global.sender;

import net.kyori.adventure.text.Component;

import me.ruasus.lrcore.api.model.LRPlayer;

/**
 * Represents the source that executes a command.
 */
public interface Sender {
  /**
   * Gets the player represented by this sender.
   *
   * @return the player, or {@code null} if this sender is not a player
   */
  LRPlayer getLRPlayer();

  /**
   * Checks whether this sender has the specified permission.
   *
   * @param permission the permission to check
   * @return {@code true} if this sender has the permission
   */
  boolean hasPermission(String permission);

  /**
   * Sends a message to this sender.
   *
   * @param message the message to send
   */
  void sendMessage(Component message);
}
