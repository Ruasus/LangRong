package me.ruasus.lrauth.bukkit.internal.plugin;

import me.ruasus.lrauth.common.internal.backend.plugin.AbsAuth;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;

public final class AuthBukkit extends AbsAuth<BukkitBootstrap> {
  public AuthBukkit(final BukkitBootstrap bootstrap) {
    super(bootstrap);
  }
}