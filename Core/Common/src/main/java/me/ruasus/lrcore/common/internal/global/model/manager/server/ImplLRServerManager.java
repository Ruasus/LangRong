package me.ruasus.lrcore.common.internal.global.model.manager.server;

import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.api.model.manager.server.LRServerManager;
import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.storage.Repository;
import me.ruasus.lrcore.common.external.utils.Strings;
import me.ruasus.lrcore.common.internal.global.model.PureServer;
import me.ruasus.lrcore.common.internal.global.storage.CoreServerRecord;
import me.ruasus.lrcore.common.internal.proxy.model.AbsServer;

public final class ImplLRServerManager extends MapManager<String, LRServer> implements LRServerManager {
  /**
   * {@inheritDoc}
   */
  @Override
  public LRServer getServer(String id) {
    return get(Strings.lower(id));
  }

  public void load(final Repository<String, CoreServerRecord> repository) {
    for (CoreServerRecord record : repository.findAll().values()) {
      if (!(getServer(record.id()) instanceof PureServer server))
        continue;
      server.setDisplay(record.display());
      if (server instanceof AbsServer proxy)
        proxy.setMaxPlayers(record.maxPlayers());
    }
  }

  /**
   * Saves the backend's maximum player count while preserving its stored display name.
   */
  public void save(final Repository<String, CoreServerRecord> repository, final LRServer server) {
    String display = repository.find(server.getId()).map(CoreServerRecord::display).orElse(null);
    repository.save(server.getId(), new CoreServerRecord(server.getId(), display, server.getMaxPlayers()));
  }

  public void putServer(String id, LRServer server) {
    put(id, server);
  }
}