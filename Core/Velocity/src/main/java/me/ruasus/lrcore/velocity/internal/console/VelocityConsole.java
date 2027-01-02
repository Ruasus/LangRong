package me.ruasus.lrcore.velocity.internal.console;

import com.velocitypowered.api.command.CommandSource;

import net.kyori.adventure.text.Component;

import me.ruasus.lrcore.api.model.LRConsole;

public final class VelocityConsole implements LRConsole {
  private final CommandSource console;

  public VelocityConsole(final CommandSource console) {
    this.console = console;
  }

  /**

   * {@inheritDoc}

   */
  @Override
  public final boolean hasPermission(final String permission) {
    return console.hasPermission(permission);
  }

  /**

   * {@inheritDoc}

   */
  @Override
  public final void sendMessage(final Component message) {
    console.sendMessage(message);
  }
}
