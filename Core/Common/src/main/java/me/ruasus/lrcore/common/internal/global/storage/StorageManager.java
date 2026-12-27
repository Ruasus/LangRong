package me.ruasus.lrcore.common.internal.global.storage;

import java.util.Optional;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;
import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.StorageFactory;
import me.ruasus.lrcore.common.internal.global.storage.sql.ConnectionPoolRegistry;

public final class StorageManager {
  private final StorageFactory factory;
  private final ConnectionPoolRegistry pools;
  private final StorageRegistry storages = new StorageRegistry();
  private boolean closed;

  public StorageManager(final StorageFactory factory, final ConnectionPoolRegistry pools) {
    this.factory = factory;
    this.pools = pools;
  }

  public synchronized Optional<StorageHandle> open(final LRPlugin plugin, final Method.Type method, final ConfigReader config) {
    ensureOpen();
    if (factory.supports(method))
      return Optional.of(storages.getOrMake(plugin, ignored -> new StorageHandle(factory.create(method, plugin, config))));
    return Optional.empty();
  }

  public synchronized void replace(final LRPlugin plugin, final Method.Type method, final ConfigReader config) {
    ensureOpen();
    final StorageHandle storage = storages.get(plugin);
    if (storage == null)
      throw new IllegalStateException("Storage is not open for this plugin.");
    if (!factory.supports(method))
      throw new IllegalStateException("No storage provider registered for method: " + method);
    storage.replace(factory.create(method, plugin, config));
  }

  public synchronized Optional<StorageHandle> reconcile(final LRPlugin plugin, final Method.Type method, final ConfigReader config) {
    if (closed)
      return Optional.empty();
    if (!factory.supports(method)) {
      release(plugin);
      return Optional.empty();
    }
    final StorageHandle storage = storages.get(plugin);
    if (storage != null) {
      storage.replace(factory.create(method, plugin, config));
      return Optional.of(storage);
    }
    return open(plugin, method, config);
  }

  public synchronized void release(final LRPlugin plugin) {
    if (closed)
      return;
    final StorageHandle storage = storages.remove(plugin);
    if (storage != null)
      storage.close();
  }

  public synchronized void close() {
    if (closed)
      return;
    closed = true;
    RuntimeException failure = null;
    for (final StorageHandle storage : storages.getAll().values()) {
      try {
        storage.close();
      } catch (final RuntimeException exception) {
        if (failure == null)
          failure = new IllegalStateException("Failed to close one or more plugin storages.");
        failure.addSuppressed(exception);
      }
    }
    storages.removeIf(plugin -> true);
    try {
      pools.close();
    } catch (final RuntimeException exception) {
      if (failure == null)
        failure = new IllegalStateException("Failed to close storage resources.");
      failure.addSuppressed(exception);
    }
    if (failure != null)
      throw failure;
  }

  private void ensureOpen() {
    if (closed)
      throw new IllegalStateException("Storage manager is closed.");
  }
}