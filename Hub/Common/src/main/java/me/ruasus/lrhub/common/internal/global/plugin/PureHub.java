package me.ruasus.lrhub.common.internal.global.plugin;

import me.ruasus.lrcore.common.external.plugin.PureStoragePlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class PureHub<B extends LRPluginBootstrap> extends PureStoragePlugin<B> {
  protected PureHub(final B bootstrap) {
    super(bootstrap);
  }

  @Override
  public final String getPluginName() {
    return "LRHub";
  }
}
