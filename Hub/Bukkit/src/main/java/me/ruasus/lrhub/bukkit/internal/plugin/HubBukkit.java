package me.ruasus.lrhub.bukkit.internal.plugin;

import java.util.ArrayList;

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
  public ArrayList<String> provideResources() {
    return StringFormat.concat(super.provideResources(), "config.yml");
  }
}
