package me.ruasus.lrcore.common.internal.global.model;

import me.ruasus.lrcore.api.model.LRPlayer;
import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.internal.global.plugin.PureCore;

public abstract class PurePlayer<P extends PureCore<?>, S> implements LRPlayer {
  private final P plugin;
  private final S session;
  private volatile String previousServerId;

  public PurePlayer(P plugin, S session) {
    this.plugin = plugin;
    this.session = session;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final LRServer getPreviousServer() {
    String id = previousServerId;
    return id != null ? plugin.getServerManager().getServer(id) : null;
  }

  public final P getPlugin() {
    return plugin;
  }

  public final S getSession() {
    return session;
  }

  public final void setPreviousServerId(String value) {
    this.previousServerId = value;
  }
}