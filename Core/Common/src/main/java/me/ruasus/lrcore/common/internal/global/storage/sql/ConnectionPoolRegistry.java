package me.ruasus.lrcore.common.internal.global.storage.sql;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import me.ruasus.lrcore.common.external.model.manager.MapManager;

public final class ConnectionPoolRegistry extends MapManager<String, PoolEntry> {
  public synchronized HikariDataSource acquire(final String key, final HikariConfig config) {
    PoolEntry entry = get(key);
    if (entry == null) {
      entry = new PoolEntry(new HikariDataSource(config));
      put(key, entry);
    }
    entry.getReferences().increment();
    return entry.getDataSource();
  }

  public synchronized void release(final String key) {
    final PoolEntry entry = get(key);
    if (entry.getReferences().decrement()) {
      remove(key);
      entry.getDataSource().close();
    }
  }

  public synchronized void close() {
    getAll().forEach((key, entry) -> {
      entry.getDataSource().close();
      remove(key);
    });
  }
}
