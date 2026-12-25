package me.ruasus.lrcore.common.external.storage;

import java.util.function.Function;

import me.ruasus.lrcore.common.external.plugin.config.PureConfigManager;

/**
 * Registers providers for storage methods and creates storage instances.
 */
public interface StorageFactory {
  void register(Method.Type method, Function<PureConfigManager<?>, Storage> provider);

  Storage create();
}
