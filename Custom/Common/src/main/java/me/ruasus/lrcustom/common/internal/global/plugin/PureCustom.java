package me.ruasus.lrcustom.common.internal.global.plugin;

import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class PureCustom<B extends LRPluginBootstrap> extends PureLRPlugin<B> {
  protected PureCustom(final B bootstrap) {
    super(bootstrap);
  }

  @Override
  public final String getPluginName() {
    return "LRCustom";
  }
}
