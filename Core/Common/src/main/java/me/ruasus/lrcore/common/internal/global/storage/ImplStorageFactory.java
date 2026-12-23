package me.ruasus.lrcore.common.internal.global.storage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import me.ruasus.lrcore.common.external.plugin.config.ConfigSource;
import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.Storage;
import me.ruasus.lrcore.common.external.storage.StorageFactory;

public final class ImplStorageFactory implements StorageFactory {
  private final Map<Method.Type, Function<ConfigSource, Storage>> providers = new ConcurrentHashMap<>();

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
  public Storage create(final Method.Type method, final ConfigSource config) {
    final Function<ConfigSource, Storage> provider = providers.get(method);
    if (provider == null)
      throw new IllegalStateException("No storage provider registered for method: " + method);
    return provider.apply(config);
  }
}
