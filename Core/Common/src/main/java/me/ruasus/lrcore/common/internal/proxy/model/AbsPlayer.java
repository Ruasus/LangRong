package me.ruasus.lrcore.common.internal.proxy.model;

import me.ruasus.lrcore.common.internal.global.model.PurePlayer;
import me.ruasus.lrcore.common.internal.global.plugin.PureCore;

public abstract class AbsPlayer<P extends PureCore<?>, S> extends PurePlayer<P, S> {
  private volatile String world;

  public AbsPlayer(P plugin, S session) {
    super(plugin, session);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String getWorld() {
    return world;
  }

  public final void setWorld(String world) {
    this.world = world;
  }
}
