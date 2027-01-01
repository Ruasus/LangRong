package me.ruasus.lrcore.common.external.api;

import me.ruasus.lrcore.common.external.event.EventPublisher;
import me.ruasus.lrcore.common.external.storage.StorageManager;

/**
 * Exposes Core services required by INTER plugins.
 */
public interface LRCore extends me.ruasus.lrcore.api.LRCore {
  @Override
  EventPublisher getEventBus();

  StorageManager getStorageManager();
}
