package me.ruasus.lrcore.bungee.internal.plugin;

import me.ruasus.lrcore.bungee.external.plugin.bootstrap.BungeeBootstrap;
import me.ruasus.lrcore.bungee.internal.model.BungeePlayer;
import me.ruasus.lrcore.bungee.internal.model.BungeeServer;
import me.ruasus.lrcore.bungee.internal.plugin.event.BungeeEventBus;
import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.internal.proxy.plugin.AbsCore;

public final class CoreBungee extends AbsCore<BungeeBootstrap> {
  public CoreBungee(final BungeeBootstrap bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected void setupManagers() {
    getBootstrap().getProxy().getServers().values().forEach(server -> {
      getServerManager().putServer(server.getName(), new BungeeServer(server));
      server.getPlayers().forEach(player -> {
        final BungeePlayer bungeePlayer = new BungeePlayer(this, player);
        getPlayerManager().putPlayer(bungeePlayer.getUUID(), bungeePlayer);
      });
    });
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected PureEventBus<?> provideEventBus() {
    return new BungeeEventBus(this);
  }
}