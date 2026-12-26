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
    storage.replace(factory.create(method, config));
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
