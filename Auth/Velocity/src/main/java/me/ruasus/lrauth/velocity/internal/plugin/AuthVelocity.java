package me.ruasus.lrauth.velocity.internal.plugin;

import me.ruasus.lrauth.common.internal.proxy.plugin.AbsAuth;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;

public final class AuthVelocity extends AbsAuth<VelocityBootstrap> {
  public AuthVelocity(final VelocityBootstrap bootstrap) {
    super(bootstrap);
  }
}
