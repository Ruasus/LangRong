package me.ruasus.lrcore.common.internal.global.listener;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public abstract class PureListener {
  private final LRPlugin lrPlugin;

  protected PureListener(LRPlugin plugin) {
    this.lrPlugin = plugin;
  }
}
