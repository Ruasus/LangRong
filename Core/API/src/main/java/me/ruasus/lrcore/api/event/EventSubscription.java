package me.ruasus.lrcore.api.event;

import java.util.function.Consumer;

/**
 * Represents a registered event handler and provides control over its subscription.
 *
 * @param <T> the event type handled by this subscription
 */
public interface EventSubscription<T extends LREvent> extends AutoCloseable {
  /**
   * Unregisters this subscription.
   * Calling this method more than once has no additional effect.
   */
  @Override
  void close();

  /**
   * Checks whether this subscription is still active.
   *
   * @return {@code true} if the handler is registered and active
   */
  boolean isActive();

  /**
   * Gets the event type handled by this subscription.
   *
   * @return the event class
   */
  Class<T> getEventClass();

  /**
   * Gets the handler registered by this subscription.
   *
   * @return the event handler
   */
  Consumer<? super T> getHandler();
}
