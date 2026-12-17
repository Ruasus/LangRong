package me.ruasus.lrcore.common.internal.global.api;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public final class ImplPlatform implements Platform {
  private final LRPlugin plugin;

  public ImplPlatform(final LRPlugin plugin) {
    this.plugin = plugin;
  }

  @Override
  public Platform.Type getType() {
    return plugin.getBootstrap().getType();
  }
}