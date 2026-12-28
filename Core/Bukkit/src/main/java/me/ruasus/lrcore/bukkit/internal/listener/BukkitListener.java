package me.ruasus.lrcore.bukkit.internal.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import me.ruasus.lrcore.bukkit.internal.model.BukkitPlayer;
import me.ruasus.lrcore.bukkit.internal.plugin.CoreBukkit;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.internal.global.listener.PureListener;

public class BukkitListener extends PureListener implements Listener {
  public BukkitListener(LRPlugin plugin) {
    super(plugin);
  }

  @EventHandler
  public void onPlayerJoin(PlayerJoinEvent event) {
    final CoreBukkit plugin = (CoreBukkit) getPlugin();
    plugin.getPlayerManager().putPlayer(event.getPlayer().getUniqueId(), new BukkitPlayer(plugin, event.getPlayer()));
  }
}
