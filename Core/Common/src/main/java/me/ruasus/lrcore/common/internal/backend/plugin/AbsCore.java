package me.ruasus.lrcore.common.internal.backend.plugin;

import me.ruasus.lrcore.api.model.manager.plugin.AuthenticatePluginManager;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.internal.backend.api.ImplAPIProvider;
import me.ruasus.lrcore.common.internal.backend.model.manager.plugin.ImplAuthenticatePluginManager;
import me.ruasus.lrcore.common.internal.global.plugin.PureCore;

public abstract class AbsCore<B extends LRPluginBootstrap> extends PureCore<B> {
  private final AuthenticatePluginManager authenticatePluginManager = new ImplAuthenticatePluginManager();

  protected AbsCore(final B bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected final ImplAPIProvider provideApiProvider() {
    return new ImplAPIProvider(this);
  }

  public final AuthenticatePluginManager getAuthenticatePluginManager() {
    return authenticatePluginManager;
  }
}