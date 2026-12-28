package me.ruasus.lrcore.paper.external.plugin.bootstrap;

import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;

/**
 * Provides the Paper platform bootstrap.
 */
public class PaperBootstrap extends BukkitBootstrap {
  /**
   * {@inheritDoc}
   */
  @Override
  public Platform.Type getType() {
    return Platform.Type.PAPER;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void sendMessage(final CommandSender sender, final Component message) {
    sender.sendMessage(message);
  }
}
