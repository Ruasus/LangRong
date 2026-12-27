package me.ruasus.lrcore.paper.internal.command;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;

import me.ruasus.lrcore.api.model.LRPlayer;
import me.ruasus.lrcore.api.model.manager.player.LRPlayerManager;
import me.ruasus.lrcore.common.external.command.Sender;

public final class PaperSender implements Sender {
  private final LRPlayerManager playerManager;
  private final CommandSender sender;

  public PaperSender(final LRPlayerManager playerManager, final CommandSender sender) {
    this.playerManager = playerManager;
    this.sender = sender;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final LRPlayer getLRPlayer() {
    return sender instanceof Player player ? playerManager.getPlayer(player.getUniqueId()) : null;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final boolean hasPermission(final String permission) {
    return sender.hasPermission(permission);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final void sendMessage(final Component message) {
    sender.sendMessage(message);
  }
}
