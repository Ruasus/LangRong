package me.ruasus.lrcore.api.model;

import net.kyori.adventure.text.Component;

/**
 * Represents an entity that can receive messages and check permissions.
 */
public interface LRAudience {
  /**
   * Checks whether this audience has the specified permission.
   *
   * @param permission the permission
   * @return {@code true} if this audience has the permission
   */
  boolean hasPermission(String permission);

  /**
   * Sends a component to this audience.
   *
   * @param message the component
   */
  void sendMessage(Component message);
}
