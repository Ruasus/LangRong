package me.ruasus.lrauth.bukkit.internal.plugin.AuthBukkit;

import java.util.List;

import me.ruasus.lrauth.common.internal.backend.plugin.AbsAuth;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;
import me.ruasus.lrcore.common.external.format.StringFormat;

public final class AuthBukkit extends AbsAuth<BukkitBootstrap> {
  public AuthBukkit(final BukkitBootstrap bootstrap) {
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
