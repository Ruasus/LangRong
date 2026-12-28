package me.ruasus.lrcore.common.internal.global.storage;

import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.ConfigDispatcher;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;
import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.StorageManager;
import me.ruasus.lrcore.common.external.storage.Storage;
import me.ruasus.lrcore.common.external.storage.StorageFactory;
import me.ruasus.lrcore.common.internal.global.storage.file.FileStorageProviders;
import me.ruasus.lrcore.common.internal.global.storage.sql.ConnectionPoolRegistry;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLStorageProviders;

public final class PureStorageManager implements StorageManager {
  private final StorageFactory factory = new ImplStorageFactory();
  private final ConnectionPoolRegistry pools = new ConnectionPoolRegistry();
  private ConfigDispatcher coreDispatcher;

  public void registerProviders(final ConfigDispatcher dispatcher, final Consumer<StorageFactory> registrar) {
    coreDispatcher = dispatcher;
    SQLStorageProviders.register(factory, pools, dispatcher.getManager(YAMLConfigManager.class));
    FileStorageProviders.register(factory);
    registrar.accept(factory);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Optional<Storage> create(final LRPlugin plugin) {
    synchronized (plugin) {
      return createBackend(plugin).map(storage -> new StorageHandle(plugin, plugin.getConfigDispatcher(), coreDispatcher, this, storage));
    }
  }

  Optional<Storage> createBackend(final LRPlugin plugin) {
    final YAMLConfigManager config = plugin.getConfigDispatcher().getManager(YAMLConfigManager.class);
    final String name = config == null ? null : config.getString("config", "storage.method", null);
    if (name == null || name.isBlank())
      return Optional.empty();
    final Method method;
    try {
      method = Method.valueOf(name.trim().toUpperCase(Locale.ROOT));
    } catch (final IllegalArgumentException exception) {
      throw new IllegalStateException("Unknown storage method: " + name, exception);
    }
    if (!factory.supports(method))
      return Optional.empty();
    return Optional.of(factory.create(method, plugin, config));
  }

  public void close() {
    pools.close();
  }
}
