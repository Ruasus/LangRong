package me.ruasus.lrdiscord.bukkit.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;

@AutoService(LRPluginFactory.class)
public final class DiscordBukkitFactory implements LRPluginFactory<BukkitBootstrap> {
  @Override
  public DiscordBukkit create(BukkitBootstrap bootstrap) {
    return new DiscordBukkit(bootstrap);
  }
}
