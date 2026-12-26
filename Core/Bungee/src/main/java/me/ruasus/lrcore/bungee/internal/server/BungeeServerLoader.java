package me.ruasus.lrcore.bungee.internal.server;

import me.ruasus.lrcore.bungee.internal.model.BungeeServer;
import me.ruasus.lrcore.bungee.internal.plugin.CoreBungee;
import me.ruasus.lrcore.common.internal.proxy.server.ServerLoader;

public final class BungeeServerLoader {
  private BungeeServerLoader() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static void load(final CoreBungee plugin) {
    ServerLoader.load(
      plugin.getServerManager(),
      plugin.getEventBus(),
      plugin.getBootstrap().getProxy().getServers().values().stream().map(BungeeServer::new)
    );
  }
}