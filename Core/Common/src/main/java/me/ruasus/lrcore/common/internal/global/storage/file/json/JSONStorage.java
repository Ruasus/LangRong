package me.ruasus.lrcore.common.internal.global.storage.file.json;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public final class JSONStorage {
  private final Map<LRPlugin, JSONFile> files = new ConcurrentHashMap<>();

  JSONFile getFile(final LRPlugin plugin) {
    return files.computeIfAbsent(plugin, JSONFile::new);
  }

  void unregister(final LRPlugin plugin) {
    files.remove(plugin);
  }
}
