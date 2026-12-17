package me.ruasus.lrcustom.bungee.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.bungee.external.plugin.bootstrap.BungeeBootstrap;

@AutoService(LRPluginFactory.class)
public final class CustomBungeeFactory implements LRPluginFactory<BungeeBootstrap> {
  @Override
  public CustomBungee create(BungeeBootstrap bootstrap) {
    return new CustomBungee(bootstrap);
  }
}
