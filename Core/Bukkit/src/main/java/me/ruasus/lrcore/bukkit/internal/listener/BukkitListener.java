package me.ruasus.lrcore.bukkit.internal.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import me.ruasus.lrcore.bukkit.internal.model.BukkitPlayer;
import me.ruasus.lrcore.bukkit.internal.plugin.CoreBukkit;
import me.ruasus.lrcore.common.internal.global.event.player.ImplLRPlayerJoinEvent;

public class BukkitListener implements Listener {
  private final CoreBukkit plugin;

  public BukkitListener(CoreBukkit plugin) {
    this.plugin = plugin;
  }

  @EventHandler
  public void onPlayerJoin(PlayerJoinEvent event) {
    final BukkitPlayer player = new BukkitPlayer(plugin, event.getPlayer());
    plugin.getPlayerManager().putPlayer(player);
    plugin.getEventBus().post(new ImplLRPlayerJoinEvent(player));
  }

  @EventHandler
  public void onPlayerQuit(PlayerQuitEvent event) {
    plugin.getPlayerManager().remove(event.getPlayer().getUniqueId());
  }
}
