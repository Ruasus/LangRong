package me.ruasus.lrcore.paper.internal.command;

import org.bukkit.command.CommandSender;

import net.kyori.adventure.text.Component;

import me.ruasus.lrcore.bukkit.internal.command.BukkitSender;

public final class PaperSender extends BukkitSender {
  public PaperSender(final CommandSender sender) {
    super(sender);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final void sendMessage(final Component message) {
    sender.sendMessage(message);
  }
}
