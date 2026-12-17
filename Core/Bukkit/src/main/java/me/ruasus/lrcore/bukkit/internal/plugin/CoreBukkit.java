package me.ruasus.lrcore.bukkit.internal.plugin;

import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;
import me.ruasus.lrcore.bukkit.internal.event.BukkitEventBus;
import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.internal.backend.plugin.AbsCore;

public final class CoreBukkit extends AbsCore<BukkitBootstrap> {
  public CoreBukkit(final BukkitBootstrap bootstrap) {
    super(bootstrap);
  }

  @Override
  protected PureEventBus<?, BukkitBootstrap> provideEventBus() {
    return new BukkitEventBus(this);
  }
}