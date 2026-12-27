package me.ruasus.lrvanish.common.internal.global.plugin;

import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class PureVanish<B extends LRPluginBootstrap> extends PureLRPlugin<B> {
  protected PureVanish(final B bootstrap) {
    super(bootstrap);
  }

  @Override
  public final String getPluginName() {
    return "LRVanish";
  }
}
