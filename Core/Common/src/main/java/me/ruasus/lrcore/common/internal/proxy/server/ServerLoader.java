package me.ruasus.lrcore.common.internal.proxy.server;

import java.util.stream.Stream;

import me.ruasus.lrcore.api.event.server.LRServersLoadedEvent;
import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.external.event.EventPublisher;
import me.ruasus.lrcore.common.internal.global.event.server.ImplLRServersLoadedEvent;
import me.ruasus.lrcore.common.internal.global.model.manager.server.ImplLRServerManager;

public final class ServerLoader {
  private ServerLoader() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static void load(final ImplLRServerManager manager, final EventPublisher eventBus, final Stream<LRServer> servers) {
    servers.forEach(server -> manager.putServer(server.getId(), server));
    if (eventBus.shouldPost(LRServersLoadedEvent.class))
      eventBus.post(new ImplLRServersLoadedEvent(manager.getServers()));
  }
}