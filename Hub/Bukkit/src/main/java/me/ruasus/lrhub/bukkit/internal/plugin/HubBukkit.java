package me.ruasus.lrhub.bukkit.internal.plugin.HubBukkit;

import java.util.List;

import me.ruasus.lrhub.common.internal.backend.plugin.AbsHub;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;
import me.ruasus.lrcore.common.external.format.StringFormat;

public final class HubBukkit extends AbsHub<BukkitBootstrap> {
  public HubBukkit(final BukkitBootstrap bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<String> provideResources() {
    return StringFormat.concat(super.provideResources(), "config.yml");
  }
}
