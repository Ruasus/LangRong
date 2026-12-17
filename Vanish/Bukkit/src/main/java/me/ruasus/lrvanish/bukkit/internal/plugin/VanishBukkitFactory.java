package me.ruasus.lrvanish.bukkit.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;

@AutoService(LRPluginFactory.class)
public final class VanishBukkitFactory implements LRPluginFactory<BukkitBootstrap> {
  @Override
  public VanishBukkit create(BukkitBootstrap bootstrap) {
    return new VanishBukkit(bootstrap);
  }
}
