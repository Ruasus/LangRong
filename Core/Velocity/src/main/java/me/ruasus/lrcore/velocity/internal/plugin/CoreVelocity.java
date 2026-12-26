package me.ruasus.lrcore.velocity.internal.plugin;

import java.util.List;

import com.velocitypowered.api.proxy.server.RegisteredServer;

import me.ruasus.lrcore.api.event.server.LRServersLoadedEvent;
import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.internal.global.event.server.ImplLRServersLoadedEvent;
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
    loadServers();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected PureEventBus<?> provideEventBus() {
    return new VelocityEventBus(this);
  }

  private void loadServers() {
    for (RegisteredServer registered : getBootstrap().getProxy().getAllServers()) {
      LRServer server = new VelocityServer(registered);
      getServerManager().putServer(server.getId(), server);
    }
    if (getEventBus().shouldPost(LRServersLoadedEvent.class))
      getEventBus().post(new ImplLRServersLoadedEvent(List.copyOf(getServerManager().getServers())));
  }
}