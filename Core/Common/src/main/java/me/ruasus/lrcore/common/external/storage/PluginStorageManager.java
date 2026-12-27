package me.ruasus.lrcore.common.external.storage;

import java.util.Optional;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public interface PluginStorageManager {
  Optional<Storage> reconcile(LRPlugin plugin);

  void release(LRPlugin plugin);
}
