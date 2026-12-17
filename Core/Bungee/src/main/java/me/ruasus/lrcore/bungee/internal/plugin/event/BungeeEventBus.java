package me.ruasus.lrcore.bungee.internal.plugin.event;

import net.md_5.bungee.api.plugin.Plugin;

import me.ruasus.lrcore.bungee.external.plugin.bootstrap.BungeeBootstrap;
import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;

public final class BungeeEventBus extends PureEventBus<Plugin, BungeeBootstrap> {
  public BungeeEventBus(final PureLRPlugin<BungeeBootstrap> plugin) {
    super(plugin);
  }

  @Override
  protected Plugin checkPlugin(final Object owner) {
    if (owner instanceof Plugin plugin)
      return plugin;
    throw new IllegalArgumentException("Object " + owner + " is not a Plugin.");
  }
}