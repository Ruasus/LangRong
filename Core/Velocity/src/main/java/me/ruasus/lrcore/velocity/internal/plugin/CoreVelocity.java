package me.ruasus.lrcore.velocity.internal.plugin;

import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.internal.proxy.plugin.AbsCore;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;
import me.ruasus.lrcore.velocity.internal.event.VelocityEventBus;

public final class CoreVelocity extends AbsCore<VelocityBootstrap> {
  public CoreVelocity(final VelocityBootstrap bootstrap) {
    super(bootstrap);
  }

  @Override
  protected PureEventBus<?, VelocityBootstrap> provideEventBus() {
    return new VelocityEventBus(this);
  }
}