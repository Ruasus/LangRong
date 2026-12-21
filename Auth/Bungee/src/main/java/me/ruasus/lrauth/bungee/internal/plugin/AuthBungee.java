package me.ruasus.lrauth.bungee.internal.plugin;

import me.ruasus.lrauth.common.internal.proxy.plugin.AbsAuth;
import me.ruasus.lrcore.bungee.external.plugin.bootstrap.BungeeBootstrap;

public final class AuthBungee extends AbsAuth<BungeeBootstrap> {
  public AuthBungee(final BungeeBootstrap bootstrap) {
    super(bootstrap);
  }
}
