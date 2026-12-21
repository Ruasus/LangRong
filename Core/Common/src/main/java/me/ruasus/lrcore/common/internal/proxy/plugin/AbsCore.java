package me.ruasus.lrcore.common.internal.proxy.plugin;

import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.internal.global.api.PureAPIProvider;
import me.ruasus.lrcore.common.internal.global.plugin.PureCore;

public abstract class AbsCore<B extends LRPluginBootstrap> extends PureCore<B> {
  protected AbsCore(final B bootstrap) {
    super(bootstrap);
  }

  @Override
  protected final PureAPIProvider<?> provideApiProvider() {
    return new ImplAPIProvider(this);
  }
}