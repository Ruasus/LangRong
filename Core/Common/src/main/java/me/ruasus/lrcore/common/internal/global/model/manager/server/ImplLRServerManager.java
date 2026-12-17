package me.ruasus.lrcore.common.internal.global.model.manager.server;

import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.api.model.manager.server.LRServerManager;
import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.utils.Strings;

public final class ImplLRServerManager extends MapManager<String, LRServer> implements LRServerManager {
  /**
   * {@inheritDoc}
   */
  @Override
  public final LRServer getServer(String id) {
    return get(Strings.lower(id));
  }

  public final void putServer(String id, LRServer server) {
    put(id, server);
  }
}
