package me.ruasus.lrcore.velocity.internal.plugin;

import com.velocitypowered.api.proxy.server.RegisteredServer;

import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.internal.proxy.plugin.AbsCore;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;
import me.ruasus.lrcore.velocity.internal.event.VelocityEventBus;
import me.ruasus.lrcore.velocity.internal.model.VelocityServer;

public final class CoreVelocity extends AbsCore<VelocityBootstrap> {
  public CoreVelocity(final VelocityBootstrap bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onPostEnable() {
    super.onPostEnable();
    for (RegisteredServer registered : getBootstrap().getProxy().getAllServers()) {
      LRServer server = new VelocityServer(registered);
      getServerManager().putServer(server.getId(), server);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected PureEventBus<?> provideEventBus() {
    return new VelocityEventBus(this);
  }
}