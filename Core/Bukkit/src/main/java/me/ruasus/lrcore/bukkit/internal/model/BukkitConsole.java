package me.ruasus.lrcore.bukkit.internal.model;

import org.bukkit.Bukkit;

import net.kyori.adventure.text.Component;

import me.ruasus.lrcore.api.model.LRAudience;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;

/**
 * Represents the Bukkit console.
 */
public final class BukkitConsole implements LRAudience {
  private final BukkitBootstrap bootstrap;

  /**
   * Creates a console wrapper for the specified bootstrap.
   *
   * @param bootstrap the platform bootstrap
   */
  public BukkitConsole(final BukkitBootstrap bootstrap) {
    this.bootstrap = bootstrap;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final boolean hasPermission(final String permission) {
    return Bukkit.getConsoleSender().hasPermission(permission);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final void sendMessage(final Component message) {
    bootstrap.sendMessage(Bukkit.getConsoleSender(), message);
  }
}
