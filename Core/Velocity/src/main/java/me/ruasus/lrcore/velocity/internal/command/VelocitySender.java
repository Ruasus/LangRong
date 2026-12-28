package me.ruasus.lrcore.velocity.internal.command;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;

import net.kyori.adventure.text.Component;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.api.model.LRPlayer;
import me.ruasus.lrcore.common.external.command.Sender;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public final class VelocitySender implements Sender {
  private final CommandSource sender;
  private final LRPlugin plugin;

  public VelocitySender(final CommandSource sender, final LRPlugin plugin) {
    this.sender = sender;
    this.plugin = plugin;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final LRPlugin getPlugin() {
    return plugin;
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
