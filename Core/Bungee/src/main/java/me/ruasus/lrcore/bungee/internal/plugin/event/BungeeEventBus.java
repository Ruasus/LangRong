package me.ruasus.lrcore.bungee.internal.plugin.event;

import net.md_5.bungee.api.plugin.Plugin;

import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public final class BungeeEventBus extends PureEventBus<Plugin> {
  public BungeeEventBus(final LRPlugin plugin) {
    super(plugin);
  }

  @Override
  protected Plugin checkPlugin(final Object owner) {
    if (owner instanceof Plugin plugin)
      return plugin;
    throw new IllegalArgumentException("Object " + owner + " is not a Plugin.");
  }
}