package me.ruasus.lrcore.velocity.internal.listener;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.LoginEvent;

import me.ruasus.lrcore.common.internal.global.event.player.ImplLRPlayerJoinEvent;
import me.ruasus.lrcore.common.internal.global.event.player.ImplLRPlayerQuitEvent;
import me.ruasus.lrcore.velocity.internal.model.VelocityPlayer;
import me.ruasus.lrcore.velocity.internal.plugin.CoreVelocity;

public class VelocityListener {
  private final CoreVelocity plugin;

  public VelocityListener(CoreVelocity plugin) {
    this.plugin = plugin;
  }

  @Subscribe
  public void onLogin(LoginEvent event) {
    final VelocityPlayer player = new VelocityPlayer(event.getPlayer());
    plugin.getPlayerManager().putPlayer(player);
    plugin.getEventBus().post(new ImplLRPlayerJoinEvent(player));
  }

  @Subscribe
  public void onDisconnect(DisconnectEvent event) {
    plugin.getEventBus().post(new ImplLRPlayerQuitEvent(plugin.getPlayerManager().remove(event.getPlayer().getUniqueId())));
  }
}
