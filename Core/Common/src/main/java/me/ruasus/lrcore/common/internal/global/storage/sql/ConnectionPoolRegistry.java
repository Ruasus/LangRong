package me.ruasus.lrcore.common.internal.global.storage.sql;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import me.ruasus.lrcore.common.external.model.manager.MapManager;

public final class ConnectionPoolRegistry extends MapManager<ConnectionKey, PoolEntry> {
  public synchronized HikariDataSource acquire(final ConnectionKey key, final HikariConfig config) {
    final PoolEntry entry = getOrMake(key, ignored -> new PoolEntry(new HikariDataSource(config)));
    entry.increment();
    return entry.getDataSource();
  }

  public synchronized void release(final ConnectionKey key) {
    final PoolEntry entry = get(key);
    if (entry == null)
      throw new IllegalStateException("No connection pool is registered for the supplied key.");
    if (entry.decrement()) {
      remove(key);
      entry.getDataSource().close();
    }
  }

  public synchronized void close() {
    getAll().forEach((key, entry) -> {
      remove(key);
      entry.getDataSource().close();
    });
  }
}
