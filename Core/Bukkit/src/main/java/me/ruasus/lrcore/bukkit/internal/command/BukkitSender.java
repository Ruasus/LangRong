package me.ruasus.lrcore.bukkit.internal.command;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.api.model.LRPlayer;
import me.ruasus.lrcore.common.external.command.Sender;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public class BukkitSender implements Sender {
  protected final CommandSender sender;
  protected final LRPlugin plugin;

  public BukkitSender(final CommandSender sender, final LRPlugin plugin) {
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
    return sender instanceof Player player ? LRProvider.get().getPlayerManager().getPlayer(player.getUniqueId()) : null;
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
  public void sendMessage(final Component message) {
    // TODO Adventure Component messages are not supported on this platform yet.
    throw new UnsupportedOperationException("Adventure Component messages are not supported on this platform yet.");
  }
}
