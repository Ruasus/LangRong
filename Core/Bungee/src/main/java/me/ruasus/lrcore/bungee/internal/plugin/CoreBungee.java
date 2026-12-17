package me.ruasus.lrcore.bungee.internal.plugin;

import me.ruasus.lrcore.bungee.external.plugin.bootstrap.BungeeBootstrap;
import me.ruasus.lrcore.bungee.internal.plugin.event.BungeeEventBus;
import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.internal.proxy.plugin.AbsCore;

public final class CoreBungee extends AbsCore<BungeeBootstrap> {
  public CoreBungee(final BungeeBootstrap bootstrap) {
    super(bootstrap);
  }

  @Override
  protected PureEventBus<?, BungeeBootstrap> provideEventBus() {
    return new BungeeEventBus(this);
  }
}