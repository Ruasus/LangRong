package me.ruasus.lrcore.velocity.internal.listener;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.LoginEvent;

import me.ruasus.lrcore.velocity.internal.model.VelocityPlayer;
import me.ruasus.lrcore.velocity.internal.plugin.CoreVelocity;

public class VelocityListener {
  private final CoreVelocity plugin;

  public VelocityListener(CoreVelocity plugin) {
    this.plugin = plugin;
  }

  @Subscribe
  public void onPlayerJoin(LoginEvent event) {
    plugin.getPlayerManager().putPlayer(event.getPlayer().getUniqueId(), new VelocityPlayer(plugin, event.getPlayer()));
  }

  @Subscribe
  public void onPlayerQuit(DisconnectEvent event) {
    plugin.getPlayerManager().remove(event.getPlayer().getUniqueId());
  }
}
