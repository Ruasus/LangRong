package me.ruasus.lrcore.bungee.internal.listener;

import net.md_5.bungee.api.event.PlayerDisconnectEvent;
import net.md_5.bungee.api.event.PostLoginEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

import me.ruasus.lrcore.bungee.internal.model.BungeePlayer;
import me.ruasus.lrcore.bungee.internal.plugin.CoreBungee;
import me.ruasus.lrcore.common.internal.global.event.player.ImplLRPlayerJoinEvent;
import me.ruasus.lrcore.common.internal.global.event.player.ImplLRPlayerQuitEvent;

public class BungeeListener implements Listener {
  private final CoreBungee plugin;

  public BungeeListener(CoreBungee plugin) {
    this.plugin = plugin;
  }

  @EventHandler
  public void onPostLogin(PostLoginEvent event) {
    final BungeePlayer player = new BungeePlayer(event.getPlayer());
    plugin.getPlayerManager().putPlayer(player);
    plugin.getEventBus().post(new ImplLRPlayerJoinEvent(player));
  }

  @EventHandler
  public void onPlayerDisconnect(PlayerDisconnectEvent event) {
    plugin.getEventBus().post(new ImplLRPlayerQuitEvent(plugin.getPlayerManager().remove(event.getPlayer().getUniqueId())));
  }
}
