package me.ruasus.lrcustom.bungee.internal.plugin;

import java.util.ArrayList;

import me.ruasus.lrcustom.common.internal.proxy.plugin.AbsCustom;
import me.ruasus.lrcore.bungee.external.plugin.bootstrap.BungeeBootstrap;
import me.ruasus.lrcore.common.external.format.StringFormat;

public final class CustomBungee extends AbsCustom<BungeeBootstrap> {
  public CustomBungee(final BungeeBootstrap bootstrap) {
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
