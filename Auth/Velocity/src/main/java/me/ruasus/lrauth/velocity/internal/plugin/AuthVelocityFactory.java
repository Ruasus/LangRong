package me.ruasus.lrauth.velocity.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;

@AutoService(LRPluginFactory.class)
public final class AuthVelocityFactory implements LRPluginFactory<VelocityBootstrap> {
  @Override
  public AuthVelocity create(VelocityBootstrap bootstrap) {
    return new AuthVelocity(bootstrap);
  }
}
