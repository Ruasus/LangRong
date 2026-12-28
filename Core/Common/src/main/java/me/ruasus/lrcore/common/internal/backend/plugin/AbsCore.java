package me.ruasus.lrcore.common.internal.backend.plugin;

import me.ruasus.lrcore.api.LRBackendCore;
import me.ruasus.lrcore.api.model.manager.plugin.AuthenticatePluginManager;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.internal.backend.model.manager.plugin.ImplAuthenticatePluginManager;
import me.ruasus.lrcore.common.internal.global.plugin.PureCore;

public abstract class AbsCore<B extends LRPluginBootstrap> extends PureCore<B> implements LRBackendCore {
  private final AuthenticatePluginManager authenticatePluginManager = new ImplAuthenticatePluginManager();

  protected AbsCore(final B bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final AuthenticatePluginManager getAuthenticatePluginManager() {
    return authenticatePluginManager;
  }
}
