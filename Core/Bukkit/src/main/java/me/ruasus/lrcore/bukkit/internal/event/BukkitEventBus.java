package me.ruasus.lrcore.bukkit.internal.event;

import org.bukkit.plugin.Plugin;

import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public final class BukkitEventBus extends PureEventBus<Plugin> {
  public BukkitEventBus(final LRPlugin plugin) {
    super(plugin);
  }

  @Override
  protected Plugin checkPlugin(final Object owner) {
    if (owner instanceof Plugin plugin)
      return plugin;
    throw new IllegalArgumentException("Object " + owner + " is not a Plugin.");
  }
}