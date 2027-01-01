package me.ruasus.lrcore.bungee.internal.command;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.ProxiedPlayer;

import net.kyori.adventure.text.Component;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.api.model.LRPlayer;
import me.ruasus.lrcore.common.external.command.Sender;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public final class BungeeSender implements Sender {
  private final CommandSender sender;
  private final LRPlugin plugin;

  public BungeeSender(final CommandSender sender, final LRPlugin plugin) {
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
    return sender instanceof ProxiedPlayer player ? LRProvider.get().getPlayerManager().getPlayer(player.getUniqueId()) : null;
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
    // TODO Adventure Component messages are not supported on this platform yet.
    throw new UnsupportedOperationException("Adventure Component messages are not supported on this platform yet.");
  }
}
