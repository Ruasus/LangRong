package me.ruasus.lrauth.common.internal.global.plugin;

import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class PureAuth<B extends LRPluginBootstrap> extends PureLRPlugin<B> {
  protected PureAuth(final B bootstrap) {
    super(bootstrap);
  }

  @Override
  public final String getPluginName() {
    return "LRAuth";
  }
}