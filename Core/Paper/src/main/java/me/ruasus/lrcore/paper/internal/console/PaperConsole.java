package me.ruasus.lrcore.paper.internal.console;

import net.kyori.adventure.text.Component;
import org.bukkit.command.ConsoleCommandSender;

import me.ruasus.lrcore.bukkit.internal.console.BukkitConsole;

public final class PaperConsole extends BukkitConsole {
  public PaperConsole(final ConsoleCommandSender console) {
    super(console);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void sendMessage(final Component message) {
    getSession().sendMessage(message);
  }
}
