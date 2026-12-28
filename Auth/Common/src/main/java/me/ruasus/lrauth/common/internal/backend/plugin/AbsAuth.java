package me.ruasus.lrauth.common.internal.backend.plugin;

import me.ruasus.lrauth.common.internal.global.plugin.PureAuth;
import me.ruasus.lrcore.api.LRBackendCore;
import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class AbsAuth<B extends LRPluginBootstrap> extends PureAuth<B> {
  protected AbsAuth(final B bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onPreEnable() {
    ((LRBackendCore) LRProvider.get()).getAuthenticatePluginManager().register(getPluginName());
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onPreDisable() {
    ((LRBackendCore) LRProvider.get()).getAuthenticatePluginManager().unregister(getPluginName());
  }
}