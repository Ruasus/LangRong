package me.ruasus.lrcore.api.event;

import java.util.function.Consumer;

/**
 * Provides registration for handlers that receive LangRong events.
 */
public interface EventBus {
  /**
   * Registers a handler for the specified event type.
   *
   * @param plugin the plugin that owns the subscription
   * @param eventClass the event interface to subscribe to
   * @param handler the handler to invoke when a matching event is posted
   * @param <T> the event type
   * @return the subscription, which can be closed to unregister the handler
   * @throws IllegalArgumentException if {@code eventClass} is not an interface
   */
  <T extends LREvent> EventSubscription<T> subscribe(Object plugin, Class<T> eventClass, Consumer<? super T> handler);
}
