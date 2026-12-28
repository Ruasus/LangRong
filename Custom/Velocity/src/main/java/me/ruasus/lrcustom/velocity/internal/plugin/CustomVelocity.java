package me.ruasus.lrcustom.velocity.internal.plugin;

import java.util.ArrayList;

import me.ruasus.lrcustom.common.internal.proxy.plugin.AbsCustom;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;
import me.ruasus.lrcore.common.external.format.StringFormat;

public final class CustomVelocity extends AbsCustom<VelocityBootstrap> {
  public CustomVelocity(final VelocityBootstrap bootstrap) {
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
