package me.ruasus.lrcore.common.internal.global.storage;

import java.util.Optional;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;
import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.Storage;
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
    if (!factory.supports(method))
      return Optional.empty();
    return Optional.of(storages.getOrMake(plugin, ignored -> new StorageHandle(factory.create(method, config))));
  }

  public void replace(final LRPlugin plugin, final Method.Type method, final ConfigReader config) {
    final StorageHandle storage = storages.get(plugin);
    if (storage == null)
      throw new IllegalStateException("Storage is not open for this plugin.");
    if (!factory.supports(method))
      throw new IllegalStateException("No storage provider registered for method: " + method);
    storage.replace(factory.create(method, config));
  }

  public Optional<StorageHandle> reconcile(final LRPlugin plugin, final Method.Type method, final ConfigReader config) {
    if (!factory.supports(method)) {
      release(plugin);
      return Optional.empty();
    }
    final StorageHandle storage = storages.get(plugin);
    if (storage == null)
      return open(plugin, method, config);
    storage.replace(factory.create(method, config));
    return Optional.of(storage);
  }

  public void release(final LRPlugin plugin) {
    final StorageHandle storage = storages.remove(plugin);
    if (storage != null)
      storage.close();
  }

  public void close() {
    storages.forEach((plugin, storage) -> {
      storage.close();
      storages.remove(plugin);
    });
    pools.close();
  }
}
