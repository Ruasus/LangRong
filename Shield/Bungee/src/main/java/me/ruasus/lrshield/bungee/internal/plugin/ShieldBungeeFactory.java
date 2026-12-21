package me.ruasus.lrshield.bungee.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.bungee.external.plugin.bootstrap.BungeeBootstrap;

@AutoService(LRPluginFactory.class)
public final class ShieldBungeeFactory implements LRPluginFactory<BungeeBootstrap> {
  @Override
  public ShieldBungee create(BungeeBootstrap bootstrap) {
    return new ShieldBungee(bootstrap);
  }
}
