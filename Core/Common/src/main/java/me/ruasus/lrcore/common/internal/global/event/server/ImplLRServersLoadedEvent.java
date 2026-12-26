package me.ruasus.lrcore.common.internal.global.event.server;

import java.util.Collection;
import java.util.List;

import me.ruasus.lrcore.api.event.server.LRServersLoadedEvent;
import me.ruasus.lrcore.api.model.LRServer;

public final class ImplLRServersLoadedEvent implements LRServersLoadedEvent {
  private final List<LRServer> servers;

  public ImplLRServersLoadedEvent(final Collection<LRServer> servers) {
    this.servers = List.copyOf(servers);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<LRServer> getServers() {
    return servers;
  }
}