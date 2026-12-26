package me.ruasus.lrcore.velocity.internal.server;

import java.util.ArrayList;
import java.util.List;

import com.velocitypowered.api.proxy.server.RegisteredServer;

import me.ruasus.lrcore.api.event.server.LRServersLoadedEvent;
import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.internal.global.event.server.ImplLRServersLoadedEvent;
import me.ruasus.lrcore.velocity.internal.model.VelocityServer;
import me.ruasus.lrcore.velocity.internal.plugin.CoreVelocity;

public final class VelocityServerLoader {
  private final CoreVelocity plugin;

  public VelocityServerLoader(final CoreVelocity plugin) {
    this.plugin = plugin;
  }

  public void load() {
    final List<LRServer> servers = new ArrayList<>();
    for (RegisteredServer registered : plugin.getBootstrap().getProxy().getAllServers()) {
      final VelocityServer server = new VelocityServer(registered);
      servers.add(server);
      plugin.getServerManager().putServer(server.getId(), server);
    }
    if (plugin.getEventBus().shouldPost(LRServersLoadedEvent.class))
      plugin.getEventBus().post(new ImplLRServersLoadedEvent(servers));
  }
}