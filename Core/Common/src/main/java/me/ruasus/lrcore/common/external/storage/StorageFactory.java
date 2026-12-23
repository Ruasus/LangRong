package me.ruasus.lrcore.common.external.storage;

import java.util.function.Function;

import me.ruasus.lrcore.common.external.plugin.config.ConfigSource;

/**
 * Registers providers for storage methods and creates storage instances.
 */
public interface StorageFactory {
  void register(Method.Type method, Function<ConfigSource, Storage> provider);

  Storage create(Method.Type method, ConfigSource config);
}
