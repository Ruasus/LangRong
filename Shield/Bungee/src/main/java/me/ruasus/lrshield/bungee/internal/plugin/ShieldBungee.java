package me.ruasus.lrshield.bungee.internal.plugin;

import java.util.ArrayList;

import me.ruasus.lrshield.common.internal.proxy.plugin.AbsShield;
import me.ruasus.lrcore.bungee.external.plugin.bootstrap.BungeeBootstrap;
import me.ruasus.lrcore.common.external.format.StringFormat;

public final class ShieldBungee extends AbsShield<BungeeBootstrap> {
  public ShieldBungee(final BungeeBootstrap bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public ArrayList<String> provideResources() {
    return StringFormat.concat(super.provideResources(), "groups.yml");
  }
}
