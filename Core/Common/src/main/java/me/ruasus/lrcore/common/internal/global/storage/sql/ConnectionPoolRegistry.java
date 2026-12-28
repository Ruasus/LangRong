package me.ruasus.lrcore.common.internal.global.storage.sql;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import me.ruasus.lrcore.common.external.model.manager.MapManager;

public final class ConnectionPoolRegistry extends MapManager<ConnectionKey, PoolEntry> {
  private boolean closed;

  public synchronized HikariDataSource acquire(final ConnectionKey key, final HikariConfig config) {
    if (closed)
      throw new IllegalStateException("Connection pool registry is closed.");
    final PoolEntry entry = getOrMake(key, ignored -> new PoolEntry(new HikariDataSource(config)));
    entry.increment();
    return entry.getDataSource();
  }

  public synchronized void release(final ConnectionKey key) {
    if (closed)
      return;
    final PoolEntry entry = get(key);
    if (entry == null)
      throw new IllegalStateException("No connection pool is registered for the supplied key.");
    if (entry.decrement()) {
      remove(key);
      entry.getDataSource().close();
    }
  }

  public synchronized void close() {
    if (closed)
      return;
    closed = true;
    RuntimeException failure = null;
    for (final PoolEntry entry : getAll().values()) {
      try {
        entry.getDataSource().close();
      } catch (final RuntimeException exception) {
        if (failure == null)
          failure = new IllegalStateException("Failed to close one or more SQL connection pools.");
        failure.addSuppressed(exception);
      }
    }
    removeIf(key -> true);
    if (failure != null)
      throw failure;
  }
}
