package me.ruasus.lrauth.common.internal.proxy.plugin;

import me.ruasus.lrauth.common.internal.global.plugin.PureAuth;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class AbsAuth<B extends LRPluginBootstrap> extends PureAuth<B> {
  protected AbsAuth(final B bootstrap) {
    super(bootstrap);
  }
}