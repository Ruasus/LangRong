package me.ruasus.lrshield.bukkit.internal.plugin;

import me.ruasus.lrshield.common.internal.backend.plugin.AbsShield;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;

public final class ShieldBukkit extends AbsShield<BukkitBootstrap> {
  public ShieldBukkit(final BukkitBootstrap bootstrap) {
    super(bootstrap);
  }
}
