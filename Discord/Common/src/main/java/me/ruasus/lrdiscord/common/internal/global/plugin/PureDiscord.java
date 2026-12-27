package me.ruasus.lrdiscord.common.internal.global.plugin;

import me.ruasus.lrcore.common.external.plugin.PureStoragePlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class PureDiscord<B extends LRPluginBootstrap> extends PureStoragePlugin<B> {
  protected PureDiscord(final B bootstrap) {
    super(bootstrap);
  }

  @Override
  public final String getPluginName() {
    return "LRDiscord";
  }
}
