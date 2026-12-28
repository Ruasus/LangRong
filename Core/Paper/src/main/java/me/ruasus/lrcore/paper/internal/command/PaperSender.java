package me.ruasus.lrcore.paper.internal.command;

import org.bukkit.command.CommandSender;

import net.kyori.adventure.text.Component;

import me.ruasus.lrcore.bukkit.internal.command.BukkitSender;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public final class PaperSender extends BukkitSender {
  public PaperSender(final CommandSender sender, final LRPlugin plugin) {
    super(sender, plugin);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final void sendMessage(final Component message) {
    sender.sendMessage(message);
  }
}
