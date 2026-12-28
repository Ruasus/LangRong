package me.ruasus.lrshield.velocity.internal.plugin;

import java.util.ArrayList;

import me.ruasus.lrshield.common.internal.proxy.plugin.AbsShield;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;
import me.ruasus.lrcore.common.external.format.StringFormat;

public final class ShieldVelocity extends AbsShield<VelocityBootstrap> {
  public ShieldVelocity(final VelocityBootstrap bootstrap) {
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
