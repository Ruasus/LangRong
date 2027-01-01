package me.ruasus.lrcore.common.external.api;

import me.ruasus.lrcore.common.external.event.EventPublisher;
import me.ruasus.lrcore.common.external.plugin.config.ConfigDispatcher;
import me.ruasus.lrcore.common.external.storage.StorageManager;

/**
 * Exposes Core services required by INTER plugins.
 */
public interface LRCore extends me.ruasus.lrcore.api.LRCore {
  @Override
  EventPublisher getEventBus();

  ConfigDispatcher getConfigDispatcher();

  StorageManager getStorageManager();
}
