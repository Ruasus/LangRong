package me.ruasus.lrauth.bukkit.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;
import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;

@AutoService(LRPluginFactory.class)
public final class AuthBukkitFactory implements LRPluginFactory<BukkitBootstrap> {
  @Override
  public AuthBukkit create(BukkitBootstrap bootstrap) {
    return new AuthBukkit(bootstrap);
  }
}