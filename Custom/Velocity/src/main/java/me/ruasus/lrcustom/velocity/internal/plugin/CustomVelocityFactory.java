package me.ruasus.lrcustom.velocity.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;

@AutoService(LRPluginFactory.class)
public final class CustomVelocityFactory implements LRPluginFactory<VelocityBootstrap> {
  @Override
  public CustomVelocity create(VelocityBootstrap bootstrap) {
    return new CustomVelocity(bootstrap);
  }
}
