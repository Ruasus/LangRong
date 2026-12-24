package me.ruasus.lrcore.common.internal.global.storage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.ConfigSource;
import me.ruasus.lrcore.common.external.plugin.config.PureConfigManager;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;
import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.Storage;
import me.ruasus.lrcore.common.external.storage.StorageFactory;

public final class ImplStorageFactory implements StorageFactory {
  private final LRPlugin plugin;
  private final Map<Method.Type, Function<ConfigSource, Storage>> providers = new ConcurrentHashMap<>();

  public ImplStorageFactory(final LRPlugin plugin) {
    this.plugin = plugin;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void register(final Method.Type method, final Function<ConfigSource, Storage> provider) {
    if (providers.putIfAbsent(method, provider) != null)
      throw new IllegalStateException("Storage method already registered: " + method);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Storage create() {
    final PureConfigManager<?> config = plugin.getFileDispatcher().getManager(YAMLConfigManager.class);
    final Method.Type method = Method.Type.valueOf(config.get("config", "storage.method", String.class, "MARIADB"));
    final Function<ConfigSource, Storage> provider = providers.get(method);
    if (provider == null)
      throw new IllegalStateException("No storage provider registered for method: " + method);
    return provider.apply(new ConfigSource() {
      /**
       * {@inheritDoc}
       */
      @Override
      public <V> V get(final String path, final Class<V> type, final V fallback) {
        return config.get("config", "storage.data." + path, type, fallback);
      }
    });
  }
}
