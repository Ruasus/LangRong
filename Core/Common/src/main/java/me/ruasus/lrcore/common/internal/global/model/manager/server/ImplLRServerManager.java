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
   * Creates a server record if one does not already exist.
   *
   * @param repository the server repository
   * @param id the server identifier
   * @return {@code true} if the record was created
   */
  public boolean create(final Repository<String, CoreServerRecord> repository, String id) {
    id = Strings.lower(id);
    LRServer server = getServer(id);
    int maxPlayers = server != null ? server.getMaxPlayers() : 0;
    return repository.saveIfAbsent(id, new CoreServerRecord(id, null, maxPlayers));
  }

  /**
   * Deletes a server record and resets its live display and proxy player limit.
   *
   * @param repository the server repository
   * @param id the server identifier
   * @return {@code true} if a record was deleted
   */
  public boolean delete(final Repository<String, CoreServerRecord> repository, String id) {
    id = Strings.lower(id);
    if (!repository.delete(id))
      return false;
    if (getServer(id) instanceof PureServer server) {
      server.setDisplay(null);
      if (server instanceof AbsServer proxy)
        proxy.setMaxPlayers(0);
    }
    return true;
  }

  /**
   * Saves a server's display name and updates its live representation.
   *
   * @param repository the server repository
   * @param id the server identifier
   * @param display the display name
   * @return {@code true} if the record exists and was updated
   */
  public boolean setDisplay(final Repository<String, CoreServerRecord> repository, String id, final String display) {
    id = Strings.lower(id);
    CoreServerRecord record = repository.find(id).orElse(null);
    if (record == null)
      return false;
    repository.save(id, new CoreServerRecord(record.id(), display, record.maxPlayers()));
    if (getServer(id) instanceof PureServer server)
      server.setDisplay(display);
    return true;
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