package me.ruasus.lrcore.common.external.event;

import me.ruasus.lrcore.api.event.EventBus;
import me.ruasus.lrcore.api.event.LREvent;

/**
 * Publishes events to subscribers registered with the event bus.
 */
public interface EventPublisher extends EventBus {
  /**
   * Checks whether the event bus has subscribers for the specified event type.
   *
   * <p>This check includes subscribers registered for parent event interfaces.
   * The result may become outdated if subscriptions change concurrently.</p>
   *
   * @param type the event type to check
   * @return {@code true} if at least one matching subscriber exists, otherwise {@code false}
   */
  boolean shouldPost(Class<? extends LREvent> type);

  /**
   * Posts an event to its subscribers.
   *
   * @param event the event to publish
   */
  void post(LREvent event);
}