package me.ruasus.lrcore.bungee.internal.plugin;

import net.md_5.bungee.api.config.ServerInfo;

import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.bungee.external.plugin.bootstrap.BungeeBootstrap;
import me.ruasus.lrcore.bungee.internal.model.BungeeServer;
import me.ruasus.lrcore.bungee.internal.plugin.event.BungeeEventBus;
import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.internal.proxy.plugin.AbsCore;

public final class CoreBungee extends AbsCore<BungeeBootstrap> {
  public CoreBungee(final BungeeBootstrap bootstrap) {
    super(bootstrap);
  }

  /**
   * Registers the proxy's configured servers in the server manager.
   * {@inheritDoc}
   */
  @Override
  public void onPostEnable() {
    super.onPostEnable();
    for (ServerInfo info : getBootstrap().getProxy().getServers().values()) {
      LRServer server = new BungeeServer(info);
      getServerManager().putServer(server.getId(), server);
    }
  }

  /**
   * Creates the Bungee event bus for Core.
   * {@inheritDoc}
   */
  @Override
  protected PureEventBus<?> provideEventBus() {
    return new BungeeEventBus(this);
  }
}