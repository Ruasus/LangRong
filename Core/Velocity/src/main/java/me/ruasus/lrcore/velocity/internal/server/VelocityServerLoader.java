package me.ruasus.lrcore.velocity.internal.server;

import me.ruasus.lrcore.common.internal.proxy.server.ServerLoader;
import me.ruasus.lrcore.velocity.internal.model.VelocityServer;
import me.ruasus.lrcore.velocity.internal.plugin.CoreVelocity;

public final class VelocityServerLoader {
  public static void load(final CoreVelocity plugin) {
    ServerLoader.load(
      plugin.getServerManager(),
      plugin.getEventBus(),
      plugin.getBootstrap().getProxy().getAllServers().stream().map(VelocityServer::new)
    );
  }

  private VelocityServerLoader() {}
}