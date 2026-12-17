package me.ruasus.lrcore.velocity.internal.event;

import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;

public final class VelocityEventBus extends PureEventBus<VelocityBootstrap, VelocityBootstrap> {
  public VelocityEventBus(final PureLRPlugin<VelocityBootstrap> plugin) {
    super(plugin);
  }

  @Override
  protected VelocityBootstrap checkPlugin(final Object owner) {
    if (owner instanceof VelocityBootstrap bootstrap)
      return bootstrap;
    throw new IllegalArgumentException("Object " + owner + " is not a VelocityBootstrap.");
  }
}