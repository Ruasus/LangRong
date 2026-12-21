package me.ruasus.lrvanish.common.internal.backend.plugin;

import me.ruasus.lrvanish.common.internal.global.plugin.PureVanish;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class AbsVanish<B extends LRPluginBootstrap> extends PureVanish<B> {
  protected AbsVanish(final B bootstrap) {
    super(bootstrap);
  }
}
