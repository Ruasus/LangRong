package me.ruasus.lrvanish.bungee.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.bungee.external.plugin.bootstrap.BungeeBootstrap;

@AutoService(LRPluginFactory.class)
public final class VanishBungeeFactory implements LRPluginFactory<BungeeBootstrap> {
  @Override
  public VanishBungee create(BungeeBootstrap bootstrap) {
    return new VanishBungee(bootstrap);
  }
}
