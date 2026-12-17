package me.ruasus.lrvanish.velocity.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;

@AutoService(LRPluginFactory.class)
public final class VanishVelocityFactory implements LRPluginFactory<VelocityBootstrap> {
  @Override
  public VanishVelocity create(VelocityBootstrap bootstrap) {
    return new VanishVelocity(bootstrap);
  }
}
