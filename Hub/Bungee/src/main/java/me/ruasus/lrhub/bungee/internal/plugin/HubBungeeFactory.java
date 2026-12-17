package me.ruasus.lrhub.bungee.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.bungee.external.plugin.bootstrap.BungeeBootstrap;

@AutoService(LRPluginFactory.class)
public final class HubBungeeFactory implements LRPluginFactory<BungeeBootstrap> {
  @Override
  public HubBungee create(BungeeBootstrap bootstrap) {
    return new HubBungee(bootstrap);
  }
}
