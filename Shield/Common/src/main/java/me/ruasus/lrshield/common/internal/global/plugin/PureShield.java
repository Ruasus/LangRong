package me.ruasus.lrshield.common.internal.global.plugin;

import me.ruasus.lrcore.common.external.plugin.PureStoragePlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class PureShield<B extends LRPluginBootstrap> extends PureStoragePlugin<B> {
  protected PureShield(final B bootstrap) {
    super(bootstrap);
  }

  @Override
  public final String getPluginName() {
    return "LRShield";
  }
}
