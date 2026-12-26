package me.ruasus.lrcore.common.external.event;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import me.ruasus.lrcore.api.event.EventSubscription;
import me.ruasus.lrcore.api.event.LREvent;
import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public abstract class PureEventBus<P> extends MapManager<Class<?>, List<LREventSubscription<?>>> implements EventPublisher, AutoCloseable {
  private final LRPlugin plugin;
  private final ClassValue<List<Class<?>>> hierarchies = new ClassValue<>() {
    /**
     * {@inheritDoc}
     */
    @Override
    protected List<Class<?>> computeValue(final Class<?> type) {
      Set<Class<?>> hierarchy = new LinkedHashSet<>();
      collect(type, hierarchy);
      return List.copyOf(hierarchy);
    }
  };

  protected PureEventBus(final LRPlugin plugin) {
    this.plugin = plugin;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public synchronized <T extends LREvent> EventSubscription<T> subscribe(final Object owner, final Class<T> eventClass, final Consumer<? super T> handler) {
    if (!eventClass.isInterface())
      throw new IllegalArgumentException("Class " + eventClass.getName() + " is not an interface.");
    LREventSubscription<T> subscription = new LREventSubscription<T>(this, eventClass, handler, checkPlugin(owner));
    getOrMake(eventClass, key -> new CopyOnWriteArrayList<>()).add(subscription);
    return subscription;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean shouldPost(final Class<? extends LREvent> type) {
    for (Class<?> parent : hierarchies.get(type)) {
      final List<LREventSubscription<?>> subscriptions = get(parent);
      if (subscriptions != null && !subscriptions.isEmpty())
        return true;
    }
    return false;
  }

  public void post(final LREvent event) {
    for (Class<?> type : hierarchies.get(event.getClass())) {
      final List<LREventSubscription<?>> subscriptions = get(type);
      if (subscriptions != null)
        for (LREventSubscription<?> subscription : subscriptions)
          subscription.invoke(event);
    }
  }

  public synchronized void unregisterHandler(final LREventSubscription<?> subscription) {
    final Class<?> eventClass = subscription.getEventClass();
    final List<LREventSubscription<?>> subscriptions = get(eventClass);
    if (subscriptions == null)
      return;
    subscriptions.remove(subscription);
    if (subscriptions.isEmpty())
      remove(eventClass);
  }

  public void unsubscribeAll(final Object owner) {
    unregisterHandlers(checkPlugin(owner));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void close() {
    for (List<LREventSubscription<?>> subscriptions : getAll().values())
      for (LREventSubscription<?> subscription : subscriptions)
        subscription.close();
  }

  public LRPlugin getPlugin() {
    return plugin;
  }

  protected abstract P checkPlugin(Object owner);

  protected void unregisterHandlers(final P owner) {
    for (List<LREventSubscription<?>> subscriptions : getAll().values())
      for (LREventSubscription<?> subscription : subscriptions)
        if (subscription.getPlugin() == owner)
          subscription.close();
  }

  private void collect(final Class<?> type, final Set<Class<?>> hierarchy) {
    if (type == null || !LREvent.class.isAssignableFrom(type) || (type.isInterface() && !hierarchy.add(type)))
      return;
    for (Class<?> parent : type.getInterfaces())
      collect(parent, hierarchy);
    collect(type.getSuperclass(), hierarchy);
  }
}
