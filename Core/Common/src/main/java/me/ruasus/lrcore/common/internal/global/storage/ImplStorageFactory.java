package me.ruasus.lrcore.common.internal.global.storage;

import java.util.function.BiFunction;

import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;
import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.Storage;
import me.ruasus.lrcore.common.external.storage.StorageFactory;

public final class ImplStorageFactory extends MapManager<Method.Type, BiFunction<LRPlugin, ConfigReader, Storage>> implements StorageFactory {
  /**
   * {@inheritDoc}
   */
  @Override
  public void register(final Method.Type method, final BiFunction<LRPlugin, ConfigReader, Storage> provider) {
    put(method, provider);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean supports(final Method.Type method) {
    return contains(method);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Storage create(final Method.Type method, final LRPlugin plugin, final ConfigReader config) {
    final BiFunction<LRPlugin, ConfigReader, Storage> provider = get(method);
    if (provider != null)
      return provider.apply(plugin, config);
    throw new IllegalStateException("No storage provider registered for method: " + method);
  }
}
