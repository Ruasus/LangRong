package me.ruasus.lrvanish.common.internal.global.plugin;

import me.ruasus.lrcore.common.external.plugin.PureStoragePlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class PureVanish<B extends LRPluginBootstrap> extends PureStoragePlugin<B> {
  protected PureVanish(final B bootstrap) {
    super(bootstrap);
  }

  @Override
  public final String getPluginName() {
    return "LRVanish";
  }
}
