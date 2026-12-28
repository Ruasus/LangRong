package me.ruasus.lrcore.velocity.internal.model;

import com.velocitypowered.api.proxy.ProxyServer;

import net.kyori.adventure.text.Component;

import me.ruasus.lrcore.api.model.LRAudience;

/**
 * Represents the Velocity console.
 */
public final class VelocityConsole implements LRAudience {
  private final ProxyServer proxy;

  /**
   * Creates a console wrapper for the specified proxy.
   *
   * @param proxy the Velocity proxy
   */
  public VelocityConsole(final ProxyServer proxy) {
    this.proxy = proxy;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final boolean hasPermission(final String permission) {
    return proxy.getConsoleCommandSource().hasPermission(permission);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final void sendMessage(final Component message) {
    proxy.getConsoleCommandSource().sendMessage(message);
  }
}
