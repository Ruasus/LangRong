package me.ruasus.lrcore.common.internal.global.storage;

import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.ConfigDispatcher;
import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;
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
  private boolean closed;

  public void registerProviders(final ConfigReader config, final Consumer<StorageFactory> registrar) {
    SQLStorageProviders.register(factory, pools, config);
    FileStorageProviders.register(factory);
    registrar.accept(factory);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Optional<Storage> create(final LRPlugin plugin) {
    synchronized (plugin) {
      final Optional<Storage> storage = createBackend(plugin);
      if (storage.isEmpty())
        return Optional.empty();
      final ConfigDispatcher dispatcher = plugin.getConfigDispatcher();
      return Optional.of(new StorageHandle(plugin, dispatcher, () -> createBackend(plugin), storage.get()));
    }
  }

  private synchronized Optional<Storage> createBackend(final LRPlugin plugin) {
    if (closed || !plugin.getBootstrap().isPluginEnabled(plugin.getPluginName()))
      return Optional.empty();
    final ConfigDispatcher dispatcher = plugin.getConfigDispatcher();
    final YAMLConfigManager config = dispatcher == null ? null : dispatcher.getManager(YAMLConfigManager.class);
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

  public synchronized void close() {
    if (closed)
      return;
    closed = true;
    pools.close();
  }
}
