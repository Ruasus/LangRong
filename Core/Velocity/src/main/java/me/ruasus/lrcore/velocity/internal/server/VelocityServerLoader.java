package me.ruasus.lrcore.velocity.internal.server;

import me.ruasus.lrcore.common.internal.proxy.server.ServerLoader;
import me.ruasus.lrcore.velocity.internal.model.VelocityServer;
import me.ruasus.lrcore.velocity.internal.plugin.CoreVelocity;

public final class VelocityServerLoader {
  private VelocityServerLoader() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static void load(final CoreVelocity plugin) {
    ServerLoader.load(
      plugin.getServerManager(),
      plugin.getEventBus(),
      plugin.getBootstrap().getProxy().getAllServers().stream().map(VelocityServer::new)
    );
  }
}