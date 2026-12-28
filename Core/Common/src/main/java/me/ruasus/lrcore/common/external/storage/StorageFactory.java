package me.ruasus.lrcore.common.external.storage;

import java.util.function.BiFunction;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;

/**
 * Registers providers for storage methods and creates storage instances.
 */
public interface StorageFactory {
  void register(Method method, BiFunction<LRPlugin, ConfigReader, Storage> provider);

  boolean supports(Method method);

  Storage create(Method method, LRPlugin plugin, ConfigReader config);
}
