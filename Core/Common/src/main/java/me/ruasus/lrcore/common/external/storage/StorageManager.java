package me.ruasus.lrcore.common.external.storage;

import java.util.Optional;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public interface StorageManager {
  Optional<Storage> create(LRPlugin plugin);
}
