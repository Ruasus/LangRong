package me.ruasus.lrcore.bukkit.internal.event;

import org.bukkit.plugin.Plugin;

import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;
import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;

public final class BukkitEventBus extends PureEventBus<Plugin, BukkitBootstrap> {
  public BukkitEventBus(final PureLRPlugin<BukkitBootstrap> plugin) {
    super(plugin);
  }

  @Override
  protected Plugin checkPlugin(final Object owner) {
    if (owner instanceof Plugin plugin)
      return plugin;
    throw new IllegalArgumentException("Object " + owner + " is not a Plugin.");
  }
}