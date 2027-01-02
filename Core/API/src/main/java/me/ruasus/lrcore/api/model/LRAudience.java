package me.ruasus.lrcore.api.model;

import net.kyori.adventure.text.Component;

/**
 * Represents an object that can receive messages and be checked for permissions.
 */
public interface LRAudience {
  /**
   * Sends a component to this audience.
   *
   * @param message the component
   */
  void sendMessage(Component message);

  /**
   * Checks whether this audience has the specified permission.
   *
   * @param permission the permission
   * @return {@code true} if this audience has the permission
   */
  boolean hasPermission(String permission);
}
