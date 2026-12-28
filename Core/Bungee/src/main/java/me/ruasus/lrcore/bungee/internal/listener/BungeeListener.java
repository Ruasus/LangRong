package me.ruasus.lrcore.bungee.internal.listener;

import net.md_5.bungee.api.event.PlayerDisconnectEvent;
import net.md_5.bungee.api.event.PostLoginEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

import me.ruasus.lrcore.bungee.internal.model.BungeePlayer;
import me.ruasus.lrcore.bungee.internal.plugin.CoreBungee;

public class BungeeListener implements Listener {
  private final CoreBungee plugin;

  public BungeeListener(CoreBungee plugin) {
    this.plugin = plugin;
  }

  @EventHandler
  public void onPostLogin(PostLoginEvent event) {
    plugin.getPlayerManager().putPlayer(event.getPlayer().getUniqueId(), new BungeePlayer(plugin, event.getPlayer()));
  }

  @EventHandler
  public void onPlayerDisconnect(PlayerDisconnectEvent event) {
    plugin.getPlayerManager().remove(event.getPlayer().getUniqueId());
  }
}
