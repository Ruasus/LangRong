package me.ruasus.lrcustom.common.internal.backend.plugin;

import me.ruasus.lrcustom.common.internal.global.plugin.PureCustom;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class AbsCustom<B extends LRPluginBootstrap> extends PureCustom<B> {
  protected AbsCustom(final B bootstrap) {
    super(bootstrap);
  }
}
