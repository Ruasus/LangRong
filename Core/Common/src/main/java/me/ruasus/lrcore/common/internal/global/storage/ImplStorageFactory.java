package me.ruasus.lrcore.common.internal.global.storage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;
import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.Storage;
import me.ruasus.lrcore.common.external.storage.StorageFactory;

public final class ImplStorageFactory implements StorageFactory {
  private final LRPlugin plugin;
  private final Map<Method.Type, Function<ConfigReader, Storage>> providers = new ConcurrentHashMap<>();

  public ImplStorageFactory(final LRPlugin plugin) {
    this.plugin = plugin;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void register(final Method.Type method, final Function<ConfigReader, Storage> provider) {
    if (providers.putIfAbsent(method, provider) != null)
      throw new IllegalStateException("Storage method already registered: " + method);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Storage create() {
    final ConfigReader config = plugin.getFileDispatcher().getManager(YAMLConfigManager.class);
    final Method.Type method = Method.Type.valueOf(config.getString("config", "storage.method", "MARIADB"));
    final Function<ConfigReader, Storage> provider = providers.get(method);
    if (provider == null)
      throw new IllegalStateException("No storage provider registered for method: " + method);
    return provider.apply(config);
  }
}
