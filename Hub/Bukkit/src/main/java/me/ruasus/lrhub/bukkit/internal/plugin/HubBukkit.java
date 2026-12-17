package me.ruasus.lrhub.bukkit.internal.plugin;

import me.ruasus.lrhub.common.internal.backend.plugin.AbsHub;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;

public final class HubBukkit extends AbsHub<BukkitBootstrap> {
  public HubBukkit(final BukkitBootstrap bootstrap) {
    super(bootstrap);
  }
}
