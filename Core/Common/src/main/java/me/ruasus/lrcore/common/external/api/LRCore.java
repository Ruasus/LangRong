package me.ruasus.lrcore.common.external.api;

import me.ruasus.lrcore.common.external.storage.PluginStorageManager;

/**
 * Exposes Core services required by INTER plugins.
 */
public interface LRCore extends me.ruasus.lrcore.api.LRCore {
  PluginStorageManager getStorageManager();
}
