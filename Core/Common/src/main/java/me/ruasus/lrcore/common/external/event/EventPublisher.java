package me.ruasus.lrcore.common.external.event;

import me.ruasus.lrcore.api.event.EventBus;
import me.ruasus.lrcore.api.event.LREvent;

/**
 * Publishes events to subscribers registered with the event bus.
 */
public interface EventPublisher extends EventBus {
  /**
   * Posts an event to its subscribers.
   *
   * @param event the event to publish
   */
  void post(LREvent event);
}