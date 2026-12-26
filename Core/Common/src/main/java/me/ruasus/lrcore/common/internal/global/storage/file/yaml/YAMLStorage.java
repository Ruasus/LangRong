package me.ruasus.lrcore.common.internal.global.storage.file.yaml;

import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public final class YAMLStorage extends MapManager<LRPlugin, YAMLFile> {
  YAMLFile getFile(final LRPlugin plugin) {
    return getOrMake(plugin, YAMLFile::new);
  }

  void unregister(final LRPlugin plugin) {
    remove(plugin);
  }
}
