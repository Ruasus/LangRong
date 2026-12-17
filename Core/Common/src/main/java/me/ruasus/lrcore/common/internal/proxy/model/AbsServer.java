package me.ruasus.lrcore.common.internal.proxy.model;

import me.ruasus.lrcore.common.internal.global.model.PureServer;

public abstract class AbsServer extends PureServer {
  private volatile int maxPlayers;

  public AbsServer(String id) {
    super(id);
  }

  @Override
  public final int getMaxPlayers() {
    return maxPlayers;
  }

  public final void setMaxPlayers(int maxPlayers) {
    this.maxPlayers = maxPlayers;
  }
}
