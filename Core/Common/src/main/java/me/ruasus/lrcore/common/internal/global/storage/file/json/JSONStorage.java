package me.ruasus.lrcore.common.internal.global.storage.file.json;

import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public final class JSONStorage extends MapManager<LRPlugin, JSONFile> {
  JSONFile getFile(final LRPlugin plugin) {
    return getOrMake(plugin, JSONFile::new);
  }

  void unregister(final LRPlugin plugin) {
    remove(plugin);
  }
}
