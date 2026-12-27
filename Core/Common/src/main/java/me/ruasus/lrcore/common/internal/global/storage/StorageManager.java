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

  public StorageManager(final StorageFactory factory, final ConnectionPoolRegistry pools) {
    this.factory = factory;
    this.pools = pools;
  }

  public Optional<StorageHandle> open(final LRPlugin plugin, final Method.Type method, final ConfigReader config) {
    if (factory.supports(method))
      return Optional.of(storages.getOrMake(plugin, ignored -> new StorageHandle(factory.create(method, plugin, config))));
    return Optional.empty();
  }

  public void replace(final LRPlugin plugin, final Method.Type method, final ConfigReader config) {
    final StorageHandle storage = storages.get(plugin);
    if (storage != null) {
      if (!factory.supports(method))
        throw new IllegalStateException("No storage provider registered for method: " + method);
      storage.replace(factory.create(method, plugin, config));
      return;
    }
    throw new IllegalStateException("Storage is not open for this plugin.");
  }

  public Optional<StorageHandle> reconcile(final LRPlugin plugin, final Method.Type method, final ConfigReader config) {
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

  public void release(final LRPlugin plugin) {
    final StorageHandle storage = storages.remove(plugin);
    if (storage != null)
      storage.close();
  }

  public void close() {
    storages.getAll().forEach((plugin, storage) -> {
      storage.close();
      storages.remove(plugin);
    });
    pools.close();
  }
}
