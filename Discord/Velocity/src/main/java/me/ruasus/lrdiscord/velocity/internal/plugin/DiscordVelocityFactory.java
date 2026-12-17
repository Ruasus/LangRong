package me.ruasus.lrdiscord.velocity.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;

@AutoService(LRPluginFactory.class)
public final class DiscordVelocityFactory implements LRPluginFactory<VelocityBootstrap> {
  @Override
  public DiscordVelocity create(VelocityBootstrap bootstrap) {
    return new DiscordVelocity(bootstrap);
  }
}
