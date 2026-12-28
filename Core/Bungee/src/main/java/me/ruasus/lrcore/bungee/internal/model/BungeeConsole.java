package me.ruasus.lrcore.bungee.internal.model;

import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.ProxyServer;

import me.ruasus.lrcore.api.model.LRAudience;

/**
 * Represents the Bungee console.
 */
public final class BungeeConsole implements LRAudience {
  /**
   * {@inheritDoc}
   */
  @Override
  public final boolean hasPermission(final String permission) {
    return ProxyServer.getInstance().getConsole().hasPermission(permission);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final void sendMessage(final Component message) {
    // TODO Later
  }
}
