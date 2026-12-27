package me.ruasus.lrcore.common.external.api;

import me.ruasus.lrcore.common.external.storage.PluginStorageManager;

public interface LRCore extends me.ruasus.lrcore.api.LRCore {
  PluginStorageManager getStorageManager();
}
