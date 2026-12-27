package me.ruasus.lrcore.paper.internal.command;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.api.model.LRPlayer;
import me.ruasus.lrcore.common.external.command.Sender;

public final class PaperSender implements Sender {
  private final CommandSender sender;

  public PaperSender(final CommandSender sender) {
    this.sender = sender;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final LRPlayer getLRPlayer() {
    return sender instanceof Player player ? LRProvider.get().getLRPlayerManager().getPlayer(player.getUniqueId()) : null;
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
