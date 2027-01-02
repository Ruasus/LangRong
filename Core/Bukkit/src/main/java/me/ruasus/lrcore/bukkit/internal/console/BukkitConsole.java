package me.ruasus.lrcore.bukkit.internal.console;

import net.kyori.adventure.text.Component;
import org.bukkit.command.ConsoleCommandSender;

import me.ruasus.lrcore.api.model.LRConsole;

public final class BukkitConsole implements LRConsole {
  private final ConsoleCommandSender console;

  public BukkitConsole(final ConsoleCommandSender console) {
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
