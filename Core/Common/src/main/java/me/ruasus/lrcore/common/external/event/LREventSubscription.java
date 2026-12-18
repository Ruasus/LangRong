package me.ruasus.lrcore.common.external.event;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

import me.ruasus.lrcore.api.event.EventSubscription;
import me.ruasus.lrcore.api.event.LREvent;

public final class LREventSubscription<T extends LREvent> implements EventSubscription<T> {
  private final LREventSubscriptionOwner owner;
  private final Class<T> eventClass;
  private final Consumer<? super T> handler;
  private final Object plugin;
  private final AtomicBoolean active = new AtomicBoolean(true);

  LREventSubscription(final LREventSubscriptionOwner owner, final Class<T> eventClass, final Consumer<? super T> handler, final Object plugin) {
    this.owner = owner;
    this.eventClass = eventClass;
    this.handler = handler;
    this.plugin = plugin;
  }

  public void invoke(final LREvent event) {
    if (!active.get())
      return;
    try {
      handler.accept(eventClass.cast(event));
    } catch (RuntimeException e) {
      owner.handleException(eventClass, e);
    }
  }

  @Override
  public void close() {
    if (!active.getAndSet(false))
      return;
    owner.unregisterHandler(this);
  }

  @Override
  public boolean isActive() {
    return active.get();
  }

  @Override
  public Class<T> getEventClass() {
    return eventClass;
  }

  @Override
  public Consumer<? super T> getHandler() {
    return handler;
  }

  public Object getPlugin() {
    return plugin;
  }
}
interface LREventSubscriptionOwner {
  void unregisterHandler(LREventSubscription<?> subscription);
  void handleException(Class<? extends LREvent> eventClass, RuntimeException exception);
}
