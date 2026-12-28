package me.ruasus.lrvanish.bungee.internal.plugin;

import java.util.ArrayList;

import me.ruasus.lrvanish.common.internal.proxy.plugin.AbsVanish;
import me.ruasus.lrcore.bungee.external.plugin.bootstrap.BungeeBootstrap;
import me.ruasus.lrcore.common.external.format.StringFormat;

public final class VanishBungee extends AbsVanish<BungeeBootstrap> {
  public VanishBungee(final BungeeBootstrap bootstrap) {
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
