package me.ruasus.lrvanish.velocity.internal.plugin.VanishVelocity;

import java.util.List;

import me.ruasus.lrvanish.common.internal.proxy.plugin.AbsVanish;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;
import me.ruasus.lrcore.common.external.format.StringFormat;

public final class VanishVelocity extends AbsVanish<VelocityBootstrap> {
  public VanishVelocity(final VelocityBootstrap bootstrap) {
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
