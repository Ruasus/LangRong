package me.ruasus.lrcore.common.external.storage;

import java.util.Optional;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;

public interface PluginStorageManager {
  Optional<Storage> open(LRPlugin plugin, Method.Type method, ConfigReader config);

  Optional<Storage> reconcile(LRPlugin plugin, Method.Type method, ConfigReader config);

  void release(LRPlugin plugin);
}
