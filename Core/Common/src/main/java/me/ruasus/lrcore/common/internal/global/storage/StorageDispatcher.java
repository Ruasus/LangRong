package me.ruasus.lrcore.common.internal.global.storage;

import java.util.Optional;
import java.util.function.Consumer;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;
import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.PluginStorageManager;
import me.ruasus.lrcore.common.external.storage.Storage;
import me.ruasus.lrcore.common.external.storage.StorageFactory;
import me.ruasus.lrcore.common.internal.global.storage.file.FileStorageProviders;
import me.ruasus.lrcore.common.internal.global.storage.sql.ConnectionPoolRegistry;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLStorageProviders;

public final class StorageDispatcher implements PluginStorageManager {
  private final StorageFactory factory = new ImplStorageFactory();
  private final ConnectionPoolRegistry pools = new ConnectionPoolRegistry();
  private final StorageManager manager = new StorageManager(factory, pools);

  public void registerProviders(final ConfigReader config, final Consumer<StorageFactory> registrar) {
    SQLStorageProviders.register(factory, pools, config);
    FileStorageProviders.register(factory);
    registrar.accept(factory);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Optional<Storage> open(final LRPlugin plugin, final Method.Type method, final ConfigReader config) {
    return manager.open(plugin, method, config);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Optional<Storage> reconcile(final LRPlugin plugin, final Method.Type method, final ConfigReader config) {
    return manager.reconcile(plugin, method, config);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void release(final LRPlugin plugin) {
    manager.release(plugin);
  }

  public void close() {
    manager.close();
  }
}
