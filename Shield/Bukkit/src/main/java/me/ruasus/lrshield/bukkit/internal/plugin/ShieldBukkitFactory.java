package me.ruasus.lrshield.bukkit.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;

@AutoService(LRPluginFactory.class)
public final class ShieldBukkitFactory implements LRPluginFactory<BukkitBootstrap> {
  @Override
  public ShieldBukkit create(BukkitBootstrap bootstrap) {
    return new ShieldBukkit(bootstrap);
  }
}
