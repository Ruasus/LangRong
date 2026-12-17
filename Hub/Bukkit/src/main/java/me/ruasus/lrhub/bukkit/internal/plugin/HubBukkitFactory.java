package me.ruasus.lrhub.bukkit.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;
import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;

@AutoService(LRPluginFactory.class)
public final class HubBukkitFactory implements LRPluginFactory<BukkitBootstrap> {
  @Override
  public HubBukkit create(BukkitBootstrap bootstrap) {
    return new HubBukkit(bootstrap);
  }
}