package me.ruasus.lrcore.velocity.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;

@AutoService(LRPluginFactory.class)
public final class CoreVelocityFactory implements LRPluginFactory<VelocityBootstrap> {
  @Override
  public CoreVelocity create(VelocityBootstrap bootstrap) {
    return new CoreVelocity(bootstrap);
  }
}