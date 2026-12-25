package me.ruasus.lrcore.common.internal.global.storage.file.yaml;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public final class YAMLStorage {
  private final Map<LRPlugin, YAMLFile> files = new ConcurrentHashMap<>();

  YAMLFile getFile(final LRPlugin plugin) {
    return files.computeIfAbsent(plugin, YAMLFile::new);
  }

  void unregister(final LRPlugin plugin) {
    files.remove(plugin);
  }
}
