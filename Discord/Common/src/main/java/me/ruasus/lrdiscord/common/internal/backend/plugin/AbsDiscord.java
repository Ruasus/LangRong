package me.ruasus.lrdiscord.common.internal.backend.plugin;

import me.ruasus.lrdiscord.common.internal.global.plugin.PureDiscord;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class AbsDiscord<B extends LRPluginBootstrap> extends PureDiscord<B> {
  protected AbsDiscord(final B bootstrap) {
    super(bootstrap);
  }
}
