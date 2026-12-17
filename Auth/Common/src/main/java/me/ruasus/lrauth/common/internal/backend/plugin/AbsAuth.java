package me.ruasus.lrauth.common.internal.backend.plugin;

import me.ruasus.lrauth.common.internal.global.plugin.PureAuth;
import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class AbsAuth<B extends LRPluginBootstrap> extends PureAuth<B> {
  protected AbsAuth(final B bootstrap) {
    super(bootstrap);
  }

  @Override
  public void onPreEnable() {
    LRProvider.get().getAuthenticatePluginManager().register(getPluginName());
  }

  @Override
  public void onPreDisable() {
    LRProvider.get().getAuthenticatePluginManager().unregister(getPluginName());
  }
}