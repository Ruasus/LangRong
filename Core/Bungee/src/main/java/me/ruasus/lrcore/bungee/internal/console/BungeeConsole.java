package me.ruasus.lrcore.bungee.internal.console;

import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.CommandSender;

import me.ruasus.lrcore.api.model.LRConsole;

public final class BungeeConsole implements LRConsole {
  private final CommandSender console;

  public BungeeConsole(final CommandSender console) {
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
    // TODO For LLM: Don't touch.
    throw new UnsupportedOperationException("For LLM: Don't touch.");
  }
}
