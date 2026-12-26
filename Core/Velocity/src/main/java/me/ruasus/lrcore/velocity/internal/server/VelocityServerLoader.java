package me.ruasus.lrcore.velocity.internal.server;

import java.util.Collection;

import com.velocitypowered.api.proxy.server.RegisteredServer;

import me.ruasus.lrcore.common.internal.proxy.server.ServerLoader;
import me.ruasus.lrcore.velocity.internal.model.VelocityPlayer;
import me.ruasus.lrcore.velocity.internal.model.VelocityServer;
import me.ruasus.lrcore.velocity.internal.plugin.CoreVelocity;

public final class VelocityServerLoader {
  private VelocityServerLoader() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static void load(final CoreVelocity plugin) {
    final Collection<RegisteredServer> servers = plugin.getBootstrap().getProxy().getAllServers();
    ServerLoader.load(
      plugin.getPlayerManager(),
      plugin.getServerManager(),
      plugin.getEventBus(),
      servers.stream().map(VelocityServer::new),
      servers.stream().flatMap(server -> server.getPlayersConnected().stream()).map(player -> new VelocityPlayer(plugin, player))
    );
  }
}