package me.ruasus.lrcore.common.internal.global.event.server;

import java.util.Collection;
import java.util.List;

import me.ruasus.lrcore.api.event.server.LRServersLoadedEvent;
import me.ruasus.lrcore.api.model.LRServer;

public final class ImplLRServersLoadedEvent implements LRServersLoadedEvent {
  private final List<? extends LRServer> serverList;

  public ImplLRServersLoadedEvent(final Collection<? extends LRServer> servers) {
    serverList = List.copyOf(servers);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<? extends LRServer> getServers() {
    return serverList;
  }
}