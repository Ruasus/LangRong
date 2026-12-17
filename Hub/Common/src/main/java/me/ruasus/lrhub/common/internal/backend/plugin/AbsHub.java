package me.ruasus.lrhub.common.internal.backend.plugin;

import me.ruasus.lrhub.common.internal.global.plugin.PureHub;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class AbsHub<B extends LRPluginBootstrap> extends PureHub<B> {
  protected AbsHub(final B bootstrap) {
    super(bootstrap);
  }
}
