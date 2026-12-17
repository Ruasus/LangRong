package me.ruasus.lrcore.bungee.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.bungee.external.plugin.bootstrap.BungeeBootstrap;
import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;

@AutoService(LRPluginFactory.class)
public final class CoreBungeeFactory implements LRPluginFactory<BungeeBootstrap> {
  @Override
  public CoreBungee create(BungeeBootstrap bootstrap) {
    return new CoreBungee(bootstrap);
  }
}