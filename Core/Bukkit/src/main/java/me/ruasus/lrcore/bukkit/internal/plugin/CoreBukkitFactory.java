package me.ruasus.lrcore.bukkit.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;
import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;

@AutoService(LRPluginFactory.class)
public final class CoreBukkitFactory implements LRPluginFactory<BukkitBootstrap> {
  @Override
  public CoreBukkit create(BukkitBootstrap bootstrap) {
    return new CoreBukkit(bootstrap);
  }
}