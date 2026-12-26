package me.ruasus.lrcore.common.internal.global.storage.sql;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import me.ruasus.lrcore.common.external.model.manager.MapManager;

public final class ConnectionPoolRegistry {
  private final MapManager<String, PoolEntry> pools = new MapManager<>();

  public synchronized HikariDataSource acquire(final String key, final HikariConfig config) {
    PoolEntry entry = pools.get(key);
    if (entry == null) {
      entry = new PoolEntry(new HikariDataSource(config));
      pools.put(key, entry);
    }
    entry.increment();
    return entry.getDataSource();
  }

  public synchronized void release(final String key) {
    final PoolEntry entry = pools.get(key);
    if (entry.decrement()) {
      pools.remove(key);
      entry.getDataSource().close();
    }
  }

  public synchronized void close() {
    pools.getAll().values().forEach(entry -> entry.getDataSource().close());
    pools.getAll().keySet().forEach(pools::remove);
  }
}
