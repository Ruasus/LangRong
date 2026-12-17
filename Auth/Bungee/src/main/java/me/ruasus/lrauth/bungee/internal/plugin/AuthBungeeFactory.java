package me.ruasus.lrauth.bungee.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.bungee.external.plugin.bootstrap.BungeeBootstrap;

@AutoService(LRPluginFactory.class)
public final class AuthBungeeFactory implements LRPluginFactory<BungeeBootstrap> {
  @Override
  public AuthBungee create(BungeeBootstrap bootstrap) {
    return new AuthBungee(bootstrap);
  }
}
