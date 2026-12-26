package me.ruasus.lrcore.velocity.internal.plugin;

import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.internal.proxy.plugin.AbsCore;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;
import me.ruasus.lrcore.velocity.internal.event.VelocityEventBus;
import me.ruasus.lrcore.velocity.internal.server.VelocityServerLoader;

public final class CoreVelocity extends AbsCore<VelocityBootstrap> {
  private final VelocityServerLoader serverLoader;

  public CoreVelocity(final VelocityBootstrap bootstrap) {
    super(bootstrap);
    serverLoader = new VelocityServerLoader(this);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onPostEnable() {
    super.onPostEnable();
    serverLoader.load();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected PureEventBus<?> provideEventBus() {
    return new VelocityEventBus(this);
  }
}