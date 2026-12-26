package me.ruasus.lrcore.velocity.internal.plugin;

import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.internal.proxy.plugin.AbsCore;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;
import me.ruasus.lrcore.velocity.internal.event.VelocityEventBus;
import me.ruasus.lrcore.velocity.internal.model.VelocityPlayer;
import me.ruasus.lrcore.velocity.internal.model.VelocityServer;

public final class CoreVelocity extends AbsCore<VelocityBootstrap> {
  public CoreVelocity(final VelocityBootstrap bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected void setupManagers() {
    getBootstrap().getProxy().getAllServers().forEach(server -> {
      getServerManager().putServer(server.getServerInfo().getName(), new VelocityServer(server));
      server.getPlayersConnected().forEach(player -> {
        final VelocityPlayer velocityPlayer = new VelocityPlayer(this, player);
        getPlayerManager().putPlayer(velocityPlayer.getUUID(), velocityPlayer);
      });
    });
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected PureEventBus<?> provideEventBus() {
    return new VelocityEventBus(this);
  }
}