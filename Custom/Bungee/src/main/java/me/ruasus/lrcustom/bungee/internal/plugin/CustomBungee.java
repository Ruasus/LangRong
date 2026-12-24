package me.ruasus.lrcustom.bungee.internal.plugin.CustomBungee;

import java.util.List;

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
  public List<String> provideResources() {
    return StringFormat.concat(super.provideResources(), "config.yml");
  }
}
