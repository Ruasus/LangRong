package me.ruasus.lrcore.common.internal.global.event.server;

import java.util.List;

import me.ruasus.lrcore.api.event.server.LRServersLoadedEvent;
import me.ruasus.lrcore.api.model.LRServer;

public final class ImplLRServersLoadedEvent implements LRServersLoadedEvent {
  private final List<? extends LRServer> serverList;

  public ImplLRServersLoadedEvent(final List<? extends LRServer> serverList) {
    this.serverList = serverList;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<? extends LRServer> getServers() {
    return serverList;
  }
}
