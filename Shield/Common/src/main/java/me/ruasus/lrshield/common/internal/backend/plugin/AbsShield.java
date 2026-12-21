package me.ruasus.lrshield.common.internal.backend.plugin;

import me.ruasus.lrshield.common.internal.global.plugin.PureShield;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class AbsShield<B extends LRPluginBootstrap> extends PureShield<B> {
  protected AbsShield(final B bootstrap) {
    super(bootstrap);
  }
}
