package me.ruasus.lrcore.common.internal.global.model.manager.server;

import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.api.model.manager.server.LRServerManager;
import me.ruasus.lrcore.common.external.format.StringFormat;
import me.ruasus.lrcore.common.external.model.manager.MapManager;

public final class ImplLRServerManager extends MapManager<String, LRServer> implements LRServerManager {
  /**
   * {@inheritDoc}
   */
  @Override
  public LRServer getServer(String id) {
    return get(StringFormat.lower(id));
  }

  public void putServer(String id, LRServer server) {
    put(id, server);
  }
}