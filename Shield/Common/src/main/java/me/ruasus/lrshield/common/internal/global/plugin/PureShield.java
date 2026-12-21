package me.ruasus.lrshield.common.internal.global.plugin;

import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class PureShield<B extends LRPluginBootstrap> extends PureLRPlugin<B> {
  protected PureShield(final B bootstrap) {
    super(bootstrap);
  }

  @Override
  public final String getPluginName() {
    return "LRShield";
  }
}
