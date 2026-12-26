package me.ruasus.lrcore.common.internal.global.storage;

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

  public StorageHandle open(final LRPlugin plugin, final Method.Type method, final ConfigReader config) {
    final StorageHandle storage = new StorageHandle(factory.create(method, config));
    storages.put(plugin, storage);
    return storage;
  }

  public void replace(final LRPlugin plugin, final Method.Type method, final ConfigReader config) {
    storages.get(plugin).replace(factory.create(method, config));
  }

  public void release(final LRPlugin plugin) {
    storages.remove(plugin).close();
  }

  public void close() {
    storages.forEach((plugin, storage) -> {
      storage.close();
      storages.remove(plugin);
    });
    pools.close();
  }
}
