package me.ruasus.lrcore.common.internal.global.listener;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public abstract class PureListener {
  private final LRPlugin plugin;

  protected PureListener(LRPlugin plugin) {
    this.plugin = plugin;
  }

  public LRPlugin getPlugin() {
    return plugin;
  }
}
