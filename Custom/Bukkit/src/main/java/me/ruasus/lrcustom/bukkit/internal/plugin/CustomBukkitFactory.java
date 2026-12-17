package me.ruasus.lrcustom.bukkit.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;

@AutoService(LRPluginFactory.class)
public final class CustomBukkitFactory implements LRPluginFactory<BukkitBootstrap> {
  @Override
  public CustomBukkit create(BukkitBootstrap bootstrap) {
    return new CustomBukkit(bootstrap);
  }
}
