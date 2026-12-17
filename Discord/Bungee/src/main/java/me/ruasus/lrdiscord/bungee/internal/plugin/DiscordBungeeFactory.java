package me.ruasus.lrdiscord.bungee.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.bungee.external.plugin.bootstrap.BungeeBootstrap;

@AutoService(LRPluginFactory.class)
public final class DiscordBungeeFactory implements LRPluginFactory<BungeeBootstrap> {
  @Override
  public DiscordBungee create(BungeeBootstrap bootstrap) {
    return new DiscordBungee(bootstrap);
  }
}
