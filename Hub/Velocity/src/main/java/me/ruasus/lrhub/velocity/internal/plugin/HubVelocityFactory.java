package me.ruasus.lrhub.velocity.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;

@AutoService(LRPluginFactory.class)
public final class HubVelocityFactory implements LRPluginFactory<VelocityBootstrap> {
  @Override
  public HubVelocity create(VelocityBootstrap bootstrap) {
    return new HubVelocity(bootstrap);
  }
}
