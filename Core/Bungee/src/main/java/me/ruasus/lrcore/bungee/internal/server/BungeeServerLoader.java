package me.ruasus.lrcore.bungee.internal.server;

import java.util.Collection;

import net.md_5.bungee.api.config.ServerInfo;

import me.ruasus.lrcore.bungee.internal.model.BungeePlayer;
import me.ruasus.lrcore.bungee.internal.model.BungeeServer;
import me.ruasus.lrcore.bungee.internal.plugin.CoreBungee;
import me.ruasus.lrcore.common.internal.proxy.server.ServerLoader;

public final class BungeeServerLoader {
  private BungeeServerLoader() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static void load(final CoreBungee plugin) {
    final Collection<ServerInfo> servers = plugin.getBootstrap().getProxy().getServers().values();
    ServerLoader.load(
      plugin.getPlayerManager(),
      plugin.getServerManager(),
      plugin.getEventBus(),
      servers.stream().map(BungeeServer::new),
      servers.stream().flatMap(server -> server.getPlayers().stream()).map(player -> new BungeePlayer(plugin, player))
    );
  }
}