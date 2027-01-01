package me.ruasus.lrcore.common.internal.proxy.model;

import me.ruasus.lrcore.common.internal.global.model.PurePlayer;

public abstract class AbsPlayer<S> extends PurePlayer<S> {
  private volatile String world;

  public AbsPlayer(S session) {
    super(session);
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
