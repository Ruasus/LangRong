package me.ruasus.lrauth.common.internal.global.plugin;

import me.ruasus.lrcore.common.external.plugin.PureStoragePlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class PureAuth<B extends LRPluginBootstrap> extends PureStoragePlugin<B> {
  protected PureAuth(final B bootstrap) {
    super(bootstrap);
  }

  @Override
  public final String getPluginName() {
    return "LRAuth";
  }
}