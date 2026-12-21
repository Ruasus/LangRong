package me.ruasus.lrdiscord.common.internal.global.plugin;

import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class PureDiscord<B extends LRPluginBootstrap> extends PureLRPlugin<B> {
  protected PureDiscord(final B bootstrap) {
    super(bootstrap);
  }

  @Override
  public final String getPluginName() {
    return "LRDiscord";
  }
}
