package me.ruasus.lrcore.velocity.internal.command;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;

import net.kyori.adventure.text.Component;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.api.model.LRPlayer;
import me.ruasus.lrcore.common.external.command.Sender;

public final class VelocitySender implements Sender {
  private final CommandSource sender;

  public VelocitySender(final CommandSource sender) {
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
