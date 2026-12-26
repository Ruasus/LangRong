package me.ruasus.lrcore.common.internal.global.storage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;
import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.Storage;
import me.ruasus.lrcore.common.external.storage.StorageFactory;

public final class ImplStorageFactory implements StorageFactory {
  private final Map<Method.Type, Function<ConfigReader, Storage>> providers = new ConcurrentHashMap<>();

  /**
   * {@inheritDoc}
   */
  @Override
  public void register(final Method.Type method, final Function<ConfigReader, Storage> provider) {
    providers.putIfAbsent(method, provider);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Storage create(final Method.Type method, final ConfigReader config) {
    return providers.get(method).apply(config);
  }
}
